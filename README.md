# MikroTik Controller Android App

A simple Android application for controlling MikroTik firewall rules via REST API.

## Features

- **TV Rule Control**: Enable/Disable TV access
- **Block Everything Rule Control**: Enable blocking or disable for configurable durations (15/30/60/90 min, till tomorrow)
- **Dual Connection Support**: Automatically tries local network (192.168.88.1) and falls back to remote connection
- **Connection Status**: Shows which server you're connected to (green if successful, red if failed)
- **Status Display**: Shows current state of both rules with icons
- **Auto Refresh**: Updates rule states every 15 seconds
- **Basic Authentication**: Uses HTTP Basic Auth with credentials from `local.properties`

## Configuration

⚠️ **IMPORTANT**: Credentials must be in `local.properties` (NOT in code!)

1. Copy the template:
```bash
cp local.properties.example local.properties
```

2. Edit `local.properties` and add your MikroTik credentials:
```properties
MIKROTIK_USERNAME=your_username
MIKROTIK_PASSWORD=your_password
MIKROTIK_BASE_URL_LOCAL=https://192.168.88.1
MIKROTIK_BASE_URL_REMOTE=https://your.remote.domain.com
```

3. Build the app - credentials are read from `local.properties` at build time
4. **NEVER commit `local.properties` to git** - it's in `.gitignore`

## Architecture

- **Data Layer**: Retrofit API service + Repository pattern
- **Presentation Layer**: MVVM with Jetpack Compose
- **Networking**: OkHttp with Basic Auth interceptor
- **State Management**: Kotlin Coroutines with StateFlow

## API Endpoints

- `GET /rest/ip/firewall/filter/*381` - TV rule state
- `GET /rest/ip/firewall/filter/*378` - Block everything rule state
- `POST /rest/system/script/run` - Execute scripts for rule changes

## UI Components

- **MainScreen**: Primary UI displaying both rule statuses
- **StatusCard**: Individual rule status display
- **Duration Buttons**: Five options for disabling block_everything rule
- **Error Handling**: Snackbar notifications for errors
- **Loading State**: Circular progress indicator during data fetching

## Project Structure

```
app/
├── src/main/
│   ├── java/com/mikrotik/controller/
│   │   ├── data/
│   │   │   ├── api/
│   │   │   │   ├── MikroTikApiService.kt
│   │   │   │   ├── BasicAuthInterceptor.kt
│   │   │   │   └── RetrofitClient.kt
│   │   │   ├── model/
│   │   │   │   ├── FirewallRule.kt
│   │   │   │   └── ScriptRequest.kt
│   │   │   └── repository/
│   │   │       └── MikroTikRepository.kt
│   │   ├── ui/
│   │   │   ├── MainActivity.kt
│   │   │   ├── screen/
│   │   │   │   └── MainScreen.kt
│   │   │   ├── viewmodel/
│   │   │   │   └── MainViewModel.kt
│   │   │   └── theme/
│   │   │       └── Theme.kt
│   ├── res/
│   │   ├── xml/network_security_config.xml
│   │   └── values/
│   │       ├── strings.xml
│   │       └── themes.xml
│   └── AndroidManifest.xml
├── build.gradle.kts
└── proguard-rules.pro
```

## Requirements

- Android SDK 26+ (Android 8.0)
- Kotlin 2.0+
- Java 17+

## Dependencies

- Jetpack Compose (UI framework)
- Retrofit 2 (HTTP client)
- OkHttp 4 (HTTP layer)
- Gson (JSON parsing)
- Kotlin Coroutines (async operations)
- AndroidX Lifecycle & Activity (modern Android components)
- Apache Commons Lang 3 (utility functions)

## Building

```bash
./gradlew build
```

## Running

```bash
./gradlew installDebug
```

## Security Notes

- The app trusts all SSL certificates for self-signed MikroTik certificates
- Credentials are stored in `local.properties` which is NOT committed to git (see `.gitignore`)
- Network security config allows HTTPS to custom domains
- `local.properties` is gitignored - never commit credentials to the repository
