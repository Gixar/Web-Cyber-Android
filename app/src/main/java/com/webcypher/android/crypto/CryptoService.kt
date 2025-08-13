package com.webcypher.android.crypto

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import javax.crypto.spec.IvParameterSpec

class CryptoService {
    
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    
    suspend fun encrypt(text: String, url: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Validate URL
            if (!isValidUrl(url)) {
                return@withContext Result.failure(IllegalArgumentException("Invalid URL"))
            }
            
            // Get encryption key from URL
            val key = getKeyFromUrl(url)
            
            // Encrypt the text
            val encrypted = encryptAES(text, key)
            
            // Clear sensitive data from memory
            key.fill(0)
            
            Result.success(encrypted)
        } catch (e: Exception) {
            Log.e("CryptoService", "Encryption failed", e)
            Result.failure(e)
        }
    }
    
    suspend fun decrypt(text: String, url: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            // Validate URL
            if (!isValidUrl(url)) {
                return@withContext Result.failure(IllegalArgumentException("Invalid URL"))
            }
            
            // Get decryption key from URL
            val key = getKeyFromUrl(url)
            
            // Decrypt the text
            val decrypted = decryptAES(text, key)
            
            // Clear sensitive data from memory
            key.fill(0)
            
            Result.success(decrypted)
        } catch (e: Exception) {
            Log.e("CryptoService", "Decryption failed", e)
            Result.failure(e)
        }
    }
    
    private fun isValidUrl(urlString: String): Boolean {
        return try {
            URL(urlString)
            urlString.startsWith("https://")
        } catch (e: Exception) {
            false
        }
    }
    
    private fun getKeyFromUrl(url: String): ByteArray {
        // Extract key from URL parameters or generate from URL
        val urlObj = URL(url)
        val query = urlObj.query ?: ""
        
        // Look for key parameter
        val keyParam = query.split("&")
            .find { it.startsWith("key=") }
            ?.substringAfter("key=")
        
        return if (keyParam != null) {
            // Use provided key
            keyParam.toByteArray()
        } else {
            // Generate key from URL
            val urlHash = MessageDigest.getInstance("SHA-256")
                .digest(url.toByteArray())
            // Use first 32 bytes for AES-256
            urlHash.take(32).toByteArray()
        }
    }
    
    private fun encryptAES(plaintext: String, key: ByteArray): String {
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        val keySpec = SecretKeySpec(key, "AES")
        
        // Generate random IV
        val iv = ByteArray(16).apply {
            java.security.SecureRandom().nextBytes(this)
        }
        val ivSpec = IvParameterSpec(iv)
        
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec)
        val encrypted = cipher.doFinal(plaintext.toByteArray())
        
        // Combine IV and encrypted data
        val combined = iv + encrypted
        return android.util.Base64.encodeToString(combined, android.util.Base64.DEFAULT)
    }
    
    private fun decryptAES(encryptedText: String, key: ByteArray): String {
        val combined = android.util.Base64.decode(encryptedText, android.util.Base64.DEFAULT)
        
        // Extract IV and encrypted data
        val iv = combined.take(16).toByteArray()
        val encrypted = combined.drop(16).toByteArray()
        
        val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
        val keySpec = SecretKeySpec(key, "AES")
        val ivSpec = IvParameterSpec(iv)
        
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)
        val decrypted = cipher.doFinal(encrypted)
        
        return String(decrypted)
    }
    
    suspend fun processWithRemoteService(text: String, url: String, isEncrypt: Boolean): Result<String> = 
        withContext(Dispatchers.IO) {
        try {
            val requestBody = if (isEncrypt) {
                "text=$text&action=encrypt"
            } else {
                "text=$text&action=decrypt"
            }.toRequestBody("application/x-www-form-urlencoded".toMediaType())
            
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()
            
            httpClient.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val result = response.body?.string()
                    if (result != null) {
                        Result.success(result)
                    } else {
                        Result.failure(Exception("Empty response"))
                    }
                } else {
                    Result.failure(Exception("HTTP ${response.code}: ${response.message}"))
                }
            }
        } catch (e: Exception) {
            Log.e("CryptoService", "Remote processing failed", e)
            Result.failure(e)
        }
    }
    
    fun clearMemory() {
        // Clear any sensitive data from memory
        System.gc()
    }
}
