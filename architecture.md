# Secure Intruder Detection & Evidence Logger - Architecture

## Overview
The app follows MVVM (Model-View-ViewModel) architectural pattern with Jetpack components. The architecture is designed to separate concerns, making the codebase maintainable and testable.

## Architecture Diagram

```mermaid
graph TD
    A[UI Layer - Jetpack Compose] --> B{ViewModel Layer}
    B --> C[Repository Layer]
    C --> D[Data Sources]
    
    subgraph "UI Layer"
        A
    end
    
    subgraph "ViewModel Layer"
        B
    end
    
    subgraph "Repository Layer"
        C
    end
    
    subgraph "Data Sources"
        D1[Room Database - SQLCipher]
        D2[Shared Preferences - Secure]
        D3[CameraX]
        D4[MediaProjection API]
        D5[Location Services]
        D6[Biometric API]
        D7[ML Kit / TFLite]
        D8[Email Service]
        
        D --> D1
        D --> D2
        D --> D3
        D --> D4
        D --> D5
        D --> D6
        D --> D7
        D --> D8
    end
    
    subgraph "Background Services"
        E[Unlock Detection Service]
        F[Screen Recording Service]
        G[Location Tracking Service]
        H[Evidence Collection Service]
        
        E --> C
        F --> C
        G --> C
        H --> C
    end
    
    C --> E
    C --> F
    C --> G
    C --> H
```

## Package Structure

```
com.example.secureintruder
├── data/
│   ├── local/
│   │   ├── dao/
│   │   ├── database/
│   │   └── entity/
│   ├── model/
│   └── repository/
├── domain/
│   ├── usecase/
│   └── model/
├── presentation/
│   ├── ui/
│   │   ├── setup/
│   │   ├── home/
│   │   └── logs/
│   └── viewmodel/
├── service/
│   ├── UnlockDetectionService
│   ├── ScreenRecordingService
│   ├── LocationTrackingService
│   └── EvidenceCollectionService
├── security/
│   ├── encryption/
│   ├── biometric/
│   └── face/
├── utils/
└── di/ (Dependency Injection)
```

## Key Components

### 1. Data Layer
- **Room Database with SQLCipher**: Secure storage for face embeddings and evidence metadata
- **SecureSharedPreferences**: Storage for sensitive configuration data
- **Data Sources**: Wrappers for CameraX, MediaProjection, Location Services, etc.

### 2. Domain Layer
- **Use Cases**: Encapsulate business logic for each feature
- **Models**: Data classes representing core entities

### 3. Presentation Layer
- **ViewModels**: UI-related state management following Android Architecture Components
- **Jetpack Compose UI**: Modern UI implementation with three main screens (Setup, Home, Logs)

### 4. Service Layer
- **Unlock Detection Service**: Monitors device unlock events
- **Screen Recording Service**: Handles continuous screen recording during intruder sessions
- **Location Tracking Service**: Fetches GPS location at regular intervals
- **Evidence Collection Service**: Manages evidence collection and delivery

### 5. Security Layer
- **Encryption Module**: AES encryption for media files
- **Biometric Module**: Handles owner authentication
- **Face Recognition Module**: Implements face matching algorithms

## Data Flow

1. **Setup Flow**:
   - User enrolls via biometric authentication
   - Reference selfies captured and processed
   - Face embeddings stored securely in encrypted database
   - Email configured for alerts

2. **Detection Flow**:
   - Unlock Detection Service monitors ACTION_USER_PRESENT
   - On unlock, capture intruder photo silently
   - Run face recognition against owner profile
   - If mismatch, trigger fallback biometric prompt
   - If fail, mark as intruder and start evidence collection

3. **Evidence Collection**:
   - Screen recording starts and continues until session ends
   - GPS location fetched at regular intervals
   - Evidence encrypted and stored locally
   - Initial evidence emailed immediately
   - Video chunks queued for delivery after session

## Security Considerations

- All stored data encrypted with AES
- SecureSharedPreferences for credentials
- HTTPS for email delivery
- No cloud upload unless configured by user
- Root detection and appropriate handling