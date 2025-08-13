# Web Cypher Android App (Vintage Edition)

A secure, privacy-first Android application for encryption and decryption operations with a vintage 80s/90s terminal aesthetic.

## 🎯 Features

- **Encrypt/Decrypt**: Process text using AES-256 encryption with URL-based key derivation
- **Vintage UI**: Retro terminal design inspired by 80s/90s computer aesthetics
- **Security First**: No local storage, in-memory processing only, screenshot protection
- **Auto-clear Clipboard**: Automatic clipboard clearing after 30 seconds (configurable)
- **Session Memory Wipe**: All sensitive data cleared after each operation
- **HTTPS Only**: Secure network communication with TLS 1.2+

## 🎨 Design Theme

### Color Palette
- **Background**: Deep charcoal (`#1B1B1B`)
- **Primary (Encrypt)**: Amber (`#FFD479`)
- **Secondary (Decrypt)**: Pale green (`#90EE90`)
- **Accent**: Vintage red/orange (`#FF6F61`)
- **Borders**: Subtle gray (`#3A3A3A`)
- **Text**: Light gray (`#CCCCCC`)

### Typography
- **Font Family**: Monospace (system default)
- **Style**: Retro terminal aesthetic
- **Layout**: Clean, functional, minimal

## 🏗️ Technical Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM with ViewModel
- **Networking**: OkHttp + Retrofit
- **Cryptography**: Native Android crypto APIs
- **Minimum SDK**: Android 10 (API 29)
- **Target SDK**: Android 14 (API 34)

## 📱 App Flow

1. **Home Screen** → Choose Encrypt or Decrypt
2. **Input Screen** → Enter text and URL
3. **Processing** → Cryptographic operation
4. **Result** → View, copy, or share result
5. **Auto-clear** → Clipboard cleared after timeout

## 🔒 Security Features

- **FLAG_SECURE**: Prevents screenshots and screen recording
- **No Local Storage**: All data processed in-memory only
- **Memory Wiping**: Sensitive variables cleared after use
- **HTTPS Enforcement**: Network requests via TLS only
- **ProGuard Obfuscation**: Code obfuscation for release builds
- **Auto-backup Disabled**: Prevents cloud backup of app data

## 🚀 Building the App

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17 or later
- Android SDK 34

### Build Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/Web-Cyber-Android.git
   cd Web-Cyber-Android
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the cloned directory

3. **Sync and Build**
   - Wait for Gradle sync to complete
   - Build → Make Project (Ctrl+F9 / Cmd+F9)

4. **Run on Device/Emulator**
   - Connect Android device or start emulator
   - Run → Run 'app' (Shift+F10 / Ctrl+R)

### Release Build

1. **Generate Signed APK**
   - Build → Generate Signed Bundle/APK
   - Choose APK
   - Create new keystore or use existing
   - Select release build variant

2. **ProGuard Optimization**
   - Release builds automatically use ProGuard
   - APK size target: <10MB
   - Code obfuscation enabled

## 🎨 Customization

### Changing Theme Colors

Edit `app/src/main/java/com/webcypher/android/ui/theme/Theme.kt`:

```kotlin
private val VintageDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFD479),           // Change this for main color
    secondary = Color(0xFF90EE90),         // Change this for secondary
    tertiary = Color(0xFFFF6F61),          // Change this for accent
    background = Color(0xFF1B1B1B),        // Change this for background
    // ... other colors
)
```

### Modifying Auto-clear Delay

Edit `app/src/main/java/com/webcypher/android/clipboard/SecureClipboardManager.kt`:

```kotlin
class SecureClipboardManager(
    private val context: Context,
    private val autoClearDelayMs: Long = 30000 // Change this value (in milliseconds)
)
```

### Adding New UI Elements

1. **Create new Composable function** in `MainActivity.kt`
2. **Add state management** in `MainViewModel.kt`
3. **Update navigation** if needed

## 📊 Performance Targets

- **Processing Speed**: <1 second for ≤10k characters
- **APK Size**: <10MB
- **Memory Usage**: Minimal, cleared after each operation
- **Startup Time**: <2 seconds

## 🔧 Troubleshooting

### Common Issues

1. **Build Errors**
   - Clean project (Build → Clean Project)
   - Invalidate caches (File → Invalidate Caches)
   - Sync project with Gradle files

2. **Runtime Errors**
   - Check device Android version (minimum API 29)
   - Ensure internet permission granted
   - Verify HTTPS URLs

3. **UI Issues**
   - Check Compose version compatibility
   - Verify theme colors are valid hex codes

### Debug Mode

- Enable logging in `CryptoService.kt`
- Check Logcat for detailed error messages
- Use Android Studio's Layout Inspector for UI debugging

## 📱 Device Compatibility

- **Minimum**: Android 10 (API 29)
- **Recommended**: Android 12+ (API 31+)
- **Architecture**: ARM64, x86_64
- **Screen**: Portrait orientation only
- **Permissions**: Internet, Network State

## 🚨 Security Notes

- **Never log sensitive data** in production
- **Always use HTTPS** for network requests
- **Clear memory** after cryptographic operations
- **Disable screenshots** in production builds
- **Regular security audits** recommended

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## 📞 Support

For issues and questions:
- Create an issue on GitHub
- Check the troubleshooting section
- Review the code comments

## 🔄 Version History

- **v1.0.0**: Initial release with vintage UI and core functionality
- Features: Encryption, decryption, secure clipboard, vintage theme

---

**Built with ❤️ and 🔒 for privacy-conscious users**
