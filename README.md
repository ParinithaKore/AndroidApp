# Secure Intruder Detection & Evidence Logger

## Overview

Secure Intruder Detection & Evidence Logger is an Android security application designed to detect unauthorized access to your device and automatically collect evidence through photos, screen recordings, and location data. The app uses advanced security features including biometric authentication, face recognition, and encryption to protect your privacy while providing comprehensive monitoring capabilities.

## Features

### 1. Owner Enrollment
- Authenticate with device biometrics (BiometricPrompt)
- Capture 2-3 reference selfies for face recognition
- Store embeddings securely in an encrypted Room DB (SQLCipher)
- Collect secure email for evidence alerts

### 2. Unlock Detection
- Detect device unlock events (ACTION_USER_PRESENT)
- Root-based monitoring for system logs and /data/system changes
- Capture failed unlock attempts count
- Silent intruder photo capture via CameraX
- On-device face recognition against owner profile
- Fallback biometric prompt for verification
- Continuous screen recording during intruder sessions
- GPS location fetching at regular intervals
- Email evidence delivery

### 3. Security Features
- AES encryption for all stored media
- Encrypted Room database with SQLCipher
- SecureSharedPreferences for credentials
- HTTPS SMTP for email delivery
- No cloud upload unless configured by the user

### 4. User Interface
- Jetpack Compose screens:
  - Setup screen (owner registration)
  - Home screen (toggle detection)
  - Logs screen (view attempts with encrypted previews)

## Technical Architecture

### Architecture Pattern
The app follows the MVVM (Model-View-ViewModel) architectural pattern with Jetpack components for a clean separation of concerns.

### Key Components

#### Data Layer
- **Room Database**: Encrypted storage using SQLCipher for face embeddings and intruder logs
- **SecureSharedPreferences**: Secure storage for configuration data
- **Data Sources**: CameraX, MediaProjection API, Location Services, Biometric API

#### Domain Layer
- **Use Cases**: Encapsulated business logic for each feature
- **Models**: Data classes representing core entities

#### Presentation Layer
- **ViewModels**: UI-related state management following Android Architecture Components
- **Jetpack Compose UI**: Modern UI implementation with three main screens

#### Service Layer
- **Unlock Detection Service**: Monitors device unlock events
- **Screen Recording Service**: Handles continuous screen recording during intruder sessions
- **Location Tracking Service**: Fetches GPS location at regular intervals
- **Evidence Collection Service**: Manages evidence collection and delivery

## Implementation Details

### Security Foundation
- **SecurePreferences**: Wrapper around EncryptedSharedPreferences for secure configuration storage
- **AESEncryption**: Utility class for AES-GCM encryption of media files
- **BiometricAuthenticator**: Wrapper around BiometricPrompt for owner authentication

### Face Recognition
- **FaceRecognitionManager**: Uses ML Kit Face Detection API for face detection and recognition
- **Face Embeddings**: Stored securely in encrypted database

### Camera Integration
- **CameraCaptureManager**: Handles silent camera capture for intruder photos
- **Permission Management**: Proper handling of camera permissions

### Screen Recording
- **ScreenRecordingManager**: Uses MediaProjection API for continuous screen recording
- **Video Chunking**: Breaks recordings into 1-2 minute chunks
- **Encryption**: All video files encrypted with AES before storage

### Location Services
- **LocationTracker**: Fetches GPS location at regular intervals using FusedLocationProviderClient
- **Permission Management**: Proper handling of location permissions

### Email Delivery
- **EmailSender**: Handles evidence delivery via email using JavaMail API
- **Security**: HTTPS SMTP with authentication

### Root Detection
- **RootChecker**: Utility class to check if device is rooted
- **RootLogMonitor**: Monitors system logs for unlock events on rooted devices

### Fallback Mechanisms
- **FallbackDetectionManager**: Handles detection for non-rooted devices
- **Camera-based Detection**: Alternative detection methods for non-rooted devices

## Testing

### Unit Tests
- **SecurePreferencesTest**: Tests for secure configuration storage
- **FaceRecognitionManagerTest**: Tests for face recognition functionality
- **ScreenRecordingManagerTest**: Tests for screen recording features

### Integration Tests
- Database operations
- Encryption/decryption workflows
- Service interactions

## Security Checklist

See [security_checklist.md](security_checklist.md) for a comprehensive security checklist that must be completed before production deployment.

## Dependencies

### Core Dependencies
- Kotlin Coroutines
- Android Jetpack (ViewModel, Room, Lifecycle, Navigation)
- Compose UI
- CameraX
- ML Kit Face Detection
- MediaProjection API
- Google Play Services Location
- SQLCipher for Room encryption
- Android Security Library
- JavaMail Android

### Testing Dependencies
- JUnit
- MockK
- Robolectric

## Setup Instructions

1. Clone the repository
2. Open in Android Studio
3. Build and run the application

## Usage

1. **Initial Setup**: 
   - Launch the app and complete owner enrollment
   - Authenticate with biometrics
   - Capture reference selfies
   - Configure email settings

2. **Daily Usage**:
   - Enable detection from the home screen
   - App runs in background monitoring for unauthorized access
   - Evidence is automatically collected and sent via email

3. **Viewing Logs**:
   - Access logs screen to view intruder detection history
   - Encrypted previews of evidence are available

## Privacy Considerations

- All data is stored locally on the device
- No cloud upload unless explicitly configured by the user
- All media is encrypted before storage
- Biometric templates are never stored
- Users have full control over their data

## Limitations

- Root access required for advanced features
- Battery usage may increase with continuous monitoring
- Screen recording quality depends on device capabilities
- Face recognition accuracy may vary with lighting conditions

## Future Enhancements

- Cloud backup options with end-to-end encryption
- Machine learning improvements for face recognition
- Additional biometric authentication methods
- Integration with smart home security systems
- Advanced analytics and reporting features

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a pull request

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- Google ML Kit team for face detection APIs
- SQLCipher team for database encryption
- Android Jetpack team for architecture components
- Open source community for various libraries used