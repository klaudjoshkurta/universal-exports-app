# Universal Exports (007 Spy Toolkit)

> *“Shaken, not stirred.”*

**Universal Exports** is an elite, high-security covert agent toolkit designed for field operatives operating in hostile environments. Built with modern Android architecture (**Jetpack Compose**, **Material Design 3**, and **Kotlin Coroutines/Flow**), Q Labs combines utilitarian tactical tools with impenetrable local security.

---

## 📸 Screenshots & Operative Preview

| Covert Stealth Calculator | Mission Briefings | Tactical Gadgets |
| :---: | :---: | :---: |
| *[Placeholder: Calculator Disguise UI]* | *[Placeholder: Classified Briefing Screen]* | *[Placeholder: Tactical Compass & Morse Code]* |

| Dead Drops Manager | Martini Mixology | Burn Notice Security |
| :---: | :---: | :---: |
| *[Placeholder: Geolocation Drop Map/List]* | *[Placeholder: 007 Cocktail Guide]* | *[Placeholder: Emergency Burn Animation]* |

---

## 🏛️ System Architecture

Universal Exports adheres to modular Clean Architecture principles, separating core capabilities, security layers, design tokens, and discrete feature domains.

```mermaid
graph TD
    subgraph App[:app]
        A[MainActivity]
        B[QLabsApplication]
    end

    subgraph Features[:feature:*]
        C[:feature:calculator]
        D[:feature:briefings]
        E[:feature:deaddrops]
        F[:feature:gadgets]
        G[:feature:martini]
    end

    subgraph Core[:core:*]
        H[:core:data]
        I[:core:security]
        J[:core:designsystem]
    end

    A --> C
    A --> D
    A --> E
    A --> F
    A --> G
    
    C --> I
    C --> J
    D --> H
    D --> I
    D --> J
    E --> H
    E --> I
    E --> J
    F --> I
    F --> J
    G --> I
    G --> J

    H --> I
    I --> J
```

---

## 🛡️ v1 Feature Matrix

| Module | Feature | Tactical Description |
| :--- | :--- | :--- |
| **`:feature:calculator`** | **Stealth Disguise** | Fully functional basic calculator that acts as a secure cryptographic vault. Entering your secret agent PIN unlocks access to classified intelligence. |
| **`:feature:briefings`** | **Mission Briefings** | Archive of 16 missions retold from the Bond films and Fleming novels (orders, people, route, coded signal, debrief), with saved progress, plus encrypted self-destructing messages. |
| **`:feature:deaddrops`** | **Dead Drop Manager** | Secure coordinate tracker enabling field agents to log, inspect, and retrieve secret drop locations with fine-grained location permissions. |
| **`:feature:gadgets`** | **Q's Gadget Hub** | Tactical field utilities including a tactical Compass, Laser Watch controls, Morse Code Translator, Spirit Level, and a keyword Cipher Machine. |
| **`:feature:martini`** | **Mixology Database** | Essential repository of 007's preferred cocktail recipes and precise preparation guidelines. |
| **`:core:security`** | **Burn Notice & Encryption** | Biometric authentication (Prompt/Manager), Android KeyStore cipher wrapping, Shake-to-Burn panic erase trigger, and hardware controllers (flashlight/vibrator). |
| **`:core:designsystem`** | **Classified UI System** | Near-black and gold Material 3 theme, bundled Arya and Rajdhani fonts (OFL, see `core/designsystem/licenses`), watch-dial drawing helpers, and the burn animation. |

---

## ⚙️ Setup & Build Instructions

### Prerequisites
- **Android Studio** (Koala / Jellyfish or newer recommended)
- **Android SDK Platform 34+**
- **Gradle 8.x**
- Physical Android device or Emulator running Android 8.0 (API 26) or higher.

### Building from Source

1. **Clone the Repository:**
   ```bash
   git clone https://github.com/klaudjoshkurta/qlabs-app.git
   cd qlabs-app
   ```

2. **Sync Project with Gradle Files:**
   Open the project directory in Android Studio and allow Gradle to sync dependencies.

3. **Assemble Debug Build:**
   Run the following Gradle command from the project root:
   ```bash
   ./gradlew :app:assembleDebug
   ```

4. **Run Unit Tests:**
   ```bash
   ./gradlew testDebugUnitTest
   ```

---

*Property of Universal Exports. Unauthorized access is punishable under Section 42 of the Official Secrets Act.*
