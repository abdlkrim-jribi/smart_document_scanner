# Smart Document Scanner - Flutter Mobile Client

A Flutter mobile application for the Smart Document Scanner microservices backend.

## 📱 Features

- **Camera Capture**: Scan documents using your device camera
- **Gallery Import**: Select images from your photo library
- **OCR Processing**: Extract text from document images
- **Translation**: Automatic text translation (backend-powered)
- **NLP Analysis**: Detect document type and extract structured fields
- **Document Management**: View and manage all scanned documents

## 🏗️ Architecture

This Flutter client communicates with the Java microservices backend:

```
┌─────────────────┐          ┌─────────────────┐
│  Flutter App    │ ──HTTP── │   API Gateway   │
│                 │          │   (port 8080)   │
└─────────────────┘          └────────┬────────┘
                                      │
                                      ▼
                            ┌─────────────────┐
                            │ Image Processing│
                            │   (TCP: 9999)   │
                            └────────┬────────┘
                                     │
                    ┌────────────────┼────────────────┐
                    ▼                ▼                ▼
              ┌─────────┐      ┌──────────┐    ┌─────────┐
              │   OCR   │ ──── │Translator│ ── │   NLP   │
              │(RMI:1099)│      │(RMI:1100)│    │(RMI:1101)│
              └─────────┘      └──────────┘    └────┬────┘
                                                    │
                                                    ▼
                                              ┌─────────┐
                                              │ Storage │
                                              │(RMI:1102)│
                                              └─────────┘
```

## 🚀 Getting Started

### Prerequisites

1. **Flutter SDK** (3.0.0 or later)
   ```bash
   flutter --version
   ```

2. **Backend Services Running**
   - Ensure all Java microservices are started
   - API Gateway should be accessible at `http://localhost:8080`

### Installation

1. **Navigate to the client directory**
   ```bash
   cd client
   ```

2. **Get dependencies**
   ```bash
   flutter pub get
   ```

3. **Run on Android Emulator**
   ```bash
   flutter run
   ```

## 📱 Device Configuration

### Android Emulator (Default)
The app is pre-configured for Android Emulator using `10.0.2.2` as the host address.

### Physical Android Device

To test on a physical device, you need to update the API configuration:

1. **Find your PC's IP address**
   
   **Windows:**
   ```cmd
   ipconfig
   ```
   Look for "IPv4 Address" under your WiFi adapter (e.g., `192.168.1.100`)
   
   **Mac/Linux:**
   ```bash
   ifconfig   # or 'ip addr'
   ```
   Look for `inet` address under your WiFi interface

2. **Update the configuration**
   
   Edit `lib/config/api_config.dart`:
   ```dart
   // Change this line:
   static const String baseHost = '10.0.2.2';
   
   // To your PC's IP:
   static const String baseHost = '192.168.1.100';  // Your actual IP
   ```

3. **Ensure both devices are on the same network**
   - Your phone and PC must be connected to the same WiFi

4. **Check firewall settings**
   - Windows Firewall may block incoming connections
   - Allow Java/port 8080 through the firewall

### iOS Simulator
```dart
static const String baseHost = 'localhost';
```

### iOS Physical Device
Same as Android physical device - use your PC's IP address.

## 📁 Project Structure

```
client/
├── lib/
│   ├── main.dart                    # App entry point
│   ├── config/
│   │   └── api_config.dart          # API endpoints & configuration
│   ├── models/
│   │   ├── document_model.dart      # Document data model
│   │   └── upload_result_model.dart # Upload response model
│   ├── services/
│   │   └── api_service.dart         # HTTP/REST client
│   ├── providers/
│   │   └── document_provider.dart   # State management
│   ├── screens/
│   │   ├── home_screen.dart         # Main landing screen
│   │   ├── camera_screen.dart       # Document capture
│   │   ├── processing_screen.dart   # Upload progress
│   │   ├── result_screen.dart       # OCR results
│   │   ├── documents_list_screen.dart # Document list
│   │   └── document_detail_screen.dart # Document details
│   └── utils/
│       └── error_handler.dart       # Error handling utilities
├── android/                         # Android platform files
├── ios/                             # iOS platform files
└── pubspec.yaml                     # Dependencies
```

## 🔌 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/health` | Health check |
| POST | `/api/upload` | Upload document for processing |
| GET | `/api/documents` | List all documents |
| GET | `/api/documents/{id}` | Get document by ID |

## 📦 Dependencies

| Package | Version | Purpose |
|---------|---------|---------|
| http | ^1.1.0 | HTTP/REST API calls |
| camera | ^0.10.5 | Camera access |
| image_picker | ^1.0.7 | Gallery image selection |
| provider | ^6.1.1 | State management |
| flutter_spinkit | ^5.2.0 | Loading animations |
| permission_handler | ^11.2.0 | Runtime permissions |
| path_provider | ^2.1.2 | File path utilities |

## 🛠️ Development

### Running in Debug Mode
```bash
flutter run -d <device_id>
```

### Building Release APK
```bash
flutter build apk --release
```

### Running Tests
```bash
flutter test
```

### Analyzing Code
```bash
flutter analyze
```

## 🐛 Troubleshooting

### "Connection refused" error
1. Ensure the backend API Gateway is running
2. Check the host address in `api_config.dart`
3. Verify firewall settings
4. For physical devices, ensure same WiFi network

### Camera not working
1. Grant camera permissions in device settings
2. Check that the camera is not being used by another app
3. Try restarting the app

### "No documents found"
1. Make sure the Storage Service is running (RMI:1102)
2. Try uploading a document first
3. Check API Gateway logs for errors

### Build errors
```bash
flutter clean
flutter pub get
flutter run
```

## 🔮 Future Enhancements (Phase 2)

- [ ] UDP real-time edge detection preview
- [ ] TCP direct image processing connection
- [ ] Offline document caching
- [ ] Document search and filtering
- [ ] PDF export functionality
- [ ] Batch scanning mode

## 📄 License

This project is part of the Smart Document Scanner system.

## 👨‍💻 Authors

Built with Flutter & ❤️
