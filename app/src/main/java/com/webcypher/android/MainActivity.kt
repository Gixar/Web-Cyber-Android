package com.webcypher.android

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.webcypher.android.ui.theme.WebCyberAndroidTheme
import com.webcypher.android.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Set secure flags to prevent screenshots
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        
        setContent {
            WebCyberAndroidTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    WebCypherApp()
                }
            }
        }
    }
}

@Composable
fun WebCypherApp() {
    val viewModel: MainViewModel = viewModel()
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1B1B1B))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Title
        Text(
            text = "WEB CYPHER",
            fontSize = 32.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFD479),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 32.dp)
        )
        
        when (viewModel.currentScreen) {
            MainViewModel.Screen.HOME -> HomeScreen(
                onEncryptClick = { viewModel.navigateToEncrypt() },
                onDecryptClick = { viewModel.navigateToDecrypt() }
            )
            MainViewModel.Screen.ENCRYPT -> EncryptScreen(
                viewModel = viewModel,
                onBackClick = { viewModel.navigateToHome() }
            )
            MainViewModel.Screen.DECRYPT -> DecryptScreen(
                viewModel = viewModel,
                onBackClick = { viewModel.navigateToHome() }
            )
        }
    }
}

@Composable
fun HomeScreen(
    onEncryptClick: () -> Unit,
    onDecryptClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        // Encrypt Button
        VintageButton(
            text = "ENCRYPT",
            color = Color(0xFFFFD479),
            onClick = onEncryptClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(vertical = 16.dp)
        )
        
        // Decrypt Button
        VintageButton(
            text = "DECRYPT",
            color = Color(0xFF90EE90),
            onClick = onDecryptClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(vertical = 16.dp)
        )
    }
}

@Composable
fun EncryptScreen(
    viewModel: MainViewModel,
    onBackClick: () -> Unit
) {
    ProcessingScreen(
        viewModel = viewModel,
        isEncrypt = true,
        onBackClick = onBackClick
    )
}

@Composable
fun DecryptScreen(
    viewModel: MainViewModel,
    onBackClick: () -> Unit
) {
    ProcessingScreen(
        viewModel = viewModel,
        isEncrypt = false,
        onBackClick = onBackClick
    )
}

@Composable
fun ProcessingScreen(
    viewModel: MainViewModel,
    isEncrypt: Boolean,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Back Button
        VintageButton(
            text = "BACK",
            color = Color(0xFFFF6F61),
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(bottom = 16.dp)
        )
        
        // Input Fields
        VintageTextField(
            value = viewModel.inputText,
            onValueChange = { viewModel.updateInputText(it) },
            label = if (isEncrypt) "Enter text to encrypt..." else "Enter text to decrypt...",
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .padding(vertical = 8.dp)
        )
        
        VintageTextField(
            value = viewModel.urlText,
            onValueChange = { viewModel.updateUrlText(it) },
            label = "Enter encryption/decryption URL...",
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(vertical = 8.dp)
        )
        
        // Process Button
        VintageButton(
            text = "PROCESS",
            color = if (isEncrypt) Color(0xFFFFD479) else Color(0xFF90EE90),
            onClick = { 
                if (isEncrypt) {
                    viewModel.encrypt()
                } else {
                    viewModel.decrypt()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .padding(vertical = 16.dp)
        )
        
        // Result Section
        if (viewModel.resultText.isNotEmpty()) {
            ResultSection(
                result = viewModel.resultText,
                onCopy = { viewModel.copyResult(context) },
                onShare = { viewModel.shareResult(context) },
                modifier = Modifier.padding(top = 16.dp)
            )
        }
        
        // Loading State
        if (viewModel.isProcessing) {
            Text(
                text = "Processing...",
                color = Color(0xFFCCCCCC),
                fontSize = 18.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }
        
        // Error State
        viewModel.errorMessage?.let { error ->
            Text(
                text = error,
                color = Color(0xFFFF6F61),
                fontSize = 16.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .fillMaxWidth()
            )
        }
    }
}

@Composable
fun ResultSection(
    result: String,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Result:",
            color = Color(0xFFCCCCCC),
            fontSize = 18.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Result Text Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .background(
                    color = Color(0xFF2A2A2A),
                    shape = MaterialTheme.shapes.medium
                )
                .padding(16.dp)
        ) {
            Text(
                text = result,
                color = Color(0xFFCCCCCC),
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.fillMaxSize()
            )
        }
        
        // Action Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            VintageButton(
                text = "COPY",
                color = Color(0xFF90EE90),
                onClick = onCopy,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
                    .padding(end = 8.dp)
            )
            
            VintageButton(
                text = "SHARE",
                color = Color(0xFFFFD479),
                onClick = onShare,
                modifier = Modifier
                    .weight(1f)
                    .height(60.dp)
                    .padding(start = 8.dp)
            )
        }
    }
}

@Composable
fun VintageButton(
    text: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF2A2A2A),
            contentColor = color
        ),
        shape = MaterialTheme.shapes.medium,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 8.dp,
            pressedElevation = 4.dp
        )
    ) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun VintageTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                color = Color(0xFFCCCCCC),
                fontFamily = FontFamily.Monospace
            )
        },
        modifier = modifier,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF3A3A3A),
            unfocusedBorderColor = Color(0xFF3A3A3A),
            focusedLabelColor = Color(0xFFCCCCCC),
            unfocusedLabelColor = Color(0xFFCCCCCC),
            cursorColor = Color(0xFFFFD479),
            textColor = Color(0xFFCCCCCC),
            focusedTextColor = Color(0xFFCCCCCC),
            unfocusedTextColor = Color(0xFFCCCCCC)
        ),
        textStyle = androidx.compose.ui.text.TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 16.sp
        ),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Done
        )
    )
}
