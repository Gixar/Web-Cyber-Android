package com.webcypher.android.clipboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SecureClipboardManager(
    private val context: Context,
    private val autoClearDelayMs: Long = 30000 // 30 seconds default
) {
    
    private val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    private val handler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(Dispatchers.Main)
    
    private var currentClipboardContent: String? = null
    private var clearRunnable: Runnable? = null
    
    fun copyToClipboard(text: String, label: String = "Web Cypher Result") {
        try {
            // Store current content for restoration
            currentClipboardContent = getCurrentClipboardText()
            
            // Copy new content
            val clip = ClipData.newPlainText(label, text)
            clipboardManager.setPrimaryClip(clip)
            
            // Schedule auto-clear
            scheduleAutoClear()
            
            Log.d("SecureClipboard", "Text copied to clipboard, auto-clear scheduled")
        } catch (e: Exception) {
            Log.e("SecureClipboard", "Failed to copy to clipboard", e)
        }
    }
    
    fun shareText(text: String, label: String = "Web Cypher Result") {
        try {
            // Copy to clipboard first
            copyToClipboard(text, label)
            
            // Create share intent
            val shareIntent = android.content.Intent().apply {
                action = android.content.Intent.ACTION_SEND
                type = "text/plain"
                putExtra(android.content.Intent.EXTRA_TEXT, text)
                putExtra(android.content.Intent.EXTRA_SUBJECT, label)
            }
            
            // Launch share dialog
            val chooser = android.content.Intent.createChooser(shareIntent, "Share via")
            chooser.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            
        } catch (e: Exception) {
            Log.e("SecureClipboard", "Failed to share text", e)
        }
    }
    
    private fun scheduleAutoClear() {
        // Cancel any existing clear operation
        clearRunnable?.let { handler.removeCallbacks(it) }
        
        // Create new clear operation
        clearRunnable = Runnable {
            scope.launch {
                clearClipboard()
            }
        }
        
        // Schedule the clear operation
        handler.postDelayed(clearRunnable!!, autoClearDelayMs)
    }
    
    suspend fun clearClipboard() = withContext(Dispatchers.Main) {
        try {
            // Clear the clipboard
            val emptyClip = ClipData.newPlainText("", "")
            clipboardManager.setPrimaryClip(emptyClip)
            
            // Restore previous content if available
            currentClipboardContent?.let { previousContent ->
                if (previousContent.isNotEmpty()) {
                    val restoreClip = ClipData.newPlainText("", previousContent)
                    clipboardManager.setPrimaryClip(restoreClip)
                }
            }
            
            // Clear stored content
            currentClipboardContent = null
            clearRunnable = null
            
            Log.d("SecureClipboard", "Clipboard cleared and restored")
        } catch (e: Exception) {
            Log.e("SecureClipboard", "Failed to clear clipboard", e)
        }
    }
    
    private fun getCurrentClipboardText(): String {
        return try {
            if (clipboardManager.hasPrimaryClip()) {
                val clip = clipboardManager.primaryClip
                if (clip != null && clip.itemCount > 0) {
                    clip.getItemAt(0).text?.toString() ?: ""
                } else ""
            } else ""
        } catch (e: Exception) {
            Log.e("SecureClipboard", "Failed to get clipboard text", e)
            ""
        }
    }
    
    fun clearImmediately() {
        clearRunnable?.let { handler.removeCallbacks(it) }
        scope.launch {
            clearClipboard()
        }
    }
    
    fun updateAutoClearDelay(delayMs: Long) {
        // Update delay and reschedule if there's an active operation
        if (clearRunnable != null) {
            clearRunnable?.let { handler.removeCallbacks(it) }
            scheduleAutoClear()
        }
    }
    
    fun isAutoClearScheduled(): Boolean {
        return clearRunnable != null
    }
    
    fun getRemainingTime(): Long {
        // This is a rough estimate since we don't track exact start time
        return if (clearRunnable != null) autoClearDelayMs else 0
    }
}
