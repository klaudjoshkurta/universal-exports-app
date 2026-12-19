# Universal Exports Implementation Plan

Building "Universal Exports" — a spy toolkit Q would make for 007, featuring a multi-module architecture, Dark MI6 design system, covert security, and 5 fully functional spy feature modules.

## User Review Required

> [!IMPORTANT]
> - **Multi-Module Architecture**: 9 modules (`:app`, `:core:data`, `:core:security`, `:core:designsystem`, `:feature:calculator`, `:feature:briefings`, `:feature:deaddrops`, `:feature:gadgets`, `:feature:martini`).
> - **MinSdk 26**: Configured across all modules for modern Android API support (Biometric, SensorManager, MapLibre).
> - **Navigation 3**: Utilizing Jetpack Navigation 3 (`navigation3-ui`, `navigation3-runtime`, `adaptive-navigation3`).

## Proposed Changes

### Gradle & Project Skeleton
#### [NEW] [settings.gradle.kts](file:///C:/Users/Klaudjo/AndroidStudioProjects/qlabs-app/settings.gradle.kts)
- Include all 9 modules (`:core:data`, `:core:security`, `:core:designsystem`, `:feature:calculator`, `:feature:briefings`, `:feature:deaddrops`, `:feature:gadgets`, `:feature:martini`).
#### [NEW] [libs.versions.toml](file:///C:/Users/Klaudjo/AndroidStudioProjects/qlabs-app/gradle/libs.versions.toml)
- Add versions and libraries for Hilt, Biometric, MapLibre, Room, DataStore, Navigation 3, kotlinx.serialization.

### Core Modules
#### [NEW] `:core:designsystem`
- Dark MI6 Theme, gold accent tokens, monospace classified typography, classified watermark/grain overlay.
#### [NEW] `:core:security`
- Biometric authentication wrapper (`BiometricPrompt`), secure PIN management, encrypted storage helpers.
#### [NEW] `:core:data`
- Room database for mission dossiers and dead drops, DataStore preferences for agent settings.

### Feature Modules
#### [NEW] `:feature:calculator`
- Deceptive calculator UI that acts as a secure PIN vault unlocking Universal Exports when secret code is entered.
#### [NEW] `:feature:briefings`
- Secure mission dossiers reader with classified redaction and self-destructing message timer.
#### [NEW] `:feature:deaddrops`
- MapLibre GL integration for covert agent location drop points and encrypted message markers.
#### [NEW] `:feature:gadgets`
- Q Branch inventory simulation (Geiger counter sensor, laser cutter animation, EMP device).
#### [NEW] `:feature:martini`
- Interactive "Shaken, not stirred" martini builder responding to accelerometer/gyroscope shake events via `SensorManager`.

### App Module & Navigation
#### [NEW] `:app`
- Main entry point, Navigation 3 setup with `NavDisplay`, adaptive layout supporting phones and foldables/tablets, Hilt `Application` class.

## Verification Plan

### Automated Tests
- `./gradlew assembleDebug` to verify compilation across all 9 modules.
- Unit and instrumented tests for data and security modules.

### Manual Verification
- Deploy to emulator/device, verify Calculator PIN unlock, Briefings, MapLibre dead drops, Gadgets sensor integration, and Martini shake sensor.
