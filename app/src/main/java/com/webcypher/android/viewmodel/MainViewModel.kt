package com.webcypher.android.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.webcypher.android.clipboard.SecureClipboardManager
import com.webcypher.android.crypto.CryptoService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel : ViewModel() {
    
    private val cryptoService = CryptoService()
    private var clipboardManager: SecureClipboardManager? = null
    
    // UI State
    private val _currentScreen = MutableStateFlow(Screen.HOME)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()
    
    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()
    
    private val _urlText = MutableStateFlow("")
    val urlText: StateFlow<String> = _urlText.asStateFlow()
    
    private val _resultText = MutableStateFlow("")
    val resultText: StateFlow<String> = _resultText.asStateFlow()
    
    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()
    
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // Navigation
    fun navigateToHome() {
        _currentScreen.value = Screen.HOME
        clearAllData()
    }
    
    fun navigateToEncrypt() {
        _currentScreen.value = Screen.ENCRYPT
        clearAllData()
    }
    
    fun navigateToDecrypt() {
        _currentScreen.value = Screen.DECRYPT
        clearAllData()
    }
    
    // Input Updates
    fun updateInputText(text: String) {
        _inputText.value = text
        clearError()
    }
    
    fun updateUrlText(text: String) {
        _urlText.value = text
        clearError()
    }
    
    // Operations
    fun encrypt() {
        if (!validateInputs()) return
        
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _errorMessage.value = null
                
                val result = cryptoService.encrypt(_inputText.value, _urlText.value)
                
                result.fold(
                    onSuccess = { encryptedText ->
                        _resultText.value = encryptedText
                        clearInputs()
                    },
                    onFailure = { exception ->
                        _errorMessage.value = exception.message ?: "Encryption failed"
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "An unexpected error occurred"
            } finally {
                _isProcessing.value = false
            }
        }
    }
    
    fun decrypt() {
        if (!validateInputs()) return
        
        viewModelScope.launch {
            try {
                _isProcessing.value = true
                _errorMessage.value = null
                
                val result = cryptoService.decrypt(_inputText.value, _urlText.value)
                
                result.fold(
                    onSuccess = { decryptedText ->
                        _resultText.value = decryptedText
                        clearInputs()
                    },
                    onFailure = { exception ->
                        _errorMessage.value = exception.message ?: "Decryption failed"
                    }
                )
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "An unexpected error occurred"
            } finally {
                _isProcessing.value = false
            }
        }
    }
    
    // Clipboard Operations
    fun copyResult(context: Context) {
        if (_resultText.value.isEmpty()) return
        
        if (clipboardManager == null) {
            clipboardManager = SecureClipboardManager(context)
        }
        
        clipboardManager?.copyToClipboard(_resultText.value, "Web Cypher Result")
        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
    }
    
    fun shareResult(context: Context) {
        if (_resultText.value.isEmpty()) return
        
        if (clipboardManager == null) {
            clipboardManager = SecureClipboardManager(context)
        }
        
        clipboardManager?.shareText(_resultText.value, "Web Cypher Result")
    }
    
    // Validation
    private fun validateInputs(): Boolean {
        if (_inputText.value.isBlank()) {
            _errorMessage.value = "Please enter text to process"
            return false
        }
        
        if (_urlText.value.isBlank()) {
            _errorMessage.value = "Please enter a URL"
            return false
        }
        
        if (!_urlText.value.startsWith("https://")) {
            _errorMessage.value = "URL must start with https://"
            return false
        }
        
        return true
    }
    
    // Utility Functions
    private fun clearInputs() {
        _inputText.value = ""
        _urlText.value = ""
    }
    
    private fun clearError() {
        _errorMessage.value = null
    }
    
    private fun clearAllData() {
        clearInputs()
        _resultText.value = ""
        clearError()
        _isProcessing.value = false
        
        // Clear sensitive data from memory
        cryptoService.clearMemory()
    }
    
    override fun onCleared() {
        super.onCleared()
        // Clear sensitive data when ViewModel is cleared
        cryptoService.clearMemory()
        clipboardManager?.clearImmediately()
    }
    
    enum class Screen {
        HOME,
        ENCRYPT,
        DECRYPT
    }
}
