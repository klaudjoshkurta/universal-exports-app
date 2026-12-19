# Universal Exports

A spy's field kit for Android, hidden behind a working calculator.

On the home screen it's called Calculator, and it calculates. Type your PIN, hold `=`, and it opens into mission files, self-destructing messages, dead drops and gadgets. The look is inspired by the in-game menus of *007 First Light*.

**[Watch the 1:43 showcase video](docs/showcase.mp4)** (no sound; gives away the ending of *Goldfinger*)

| Calculator | Home | Mission orders | Coded signal |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/calculator.png" width="200" alt="A dark calculator showing 96"> | <img src="docs/screenshots/home.png" width="200" alt="Home menu with Goldfinger as the active mission, 2 of 5 objectives done"> | <img src="docs/screenshots/orders.png" width="200" alt="M's orders and the list of objectives for Goldfinger"> | <img src="docs/screenshots/signal.png" width="200" alt="An intercepted signal decoded with the key ODDJOB"> |

| Dead drops | Field compass | Cipher machine | Martini |
| :---: | :---: | :---: | :---: |
| <img src="docs/screenshots/dead-drops.png" width="200" alt="Map with a list of drops and their distances, one in range"> | <img src="docs/screenshots/compass.png" width="200" alt="Compass drawn as a watch bezel, pointing north"> | <img src="docs/screenshots/cipher.png" width="200" alt="A message encoded with the key VESPER"> | <img src="docs/screenshots/martini.png" width="200" alt="Cocktail recipe with ingredients and method"> |

## Getting in

1. On first launch, choose your **agent PIN**. It starts as `007`, so change it. You can also set a **duress PIN**.
2. From then on the app opens as a calculator. Type your PIN, then press and hold `=`.
3. Confirm with your fingerprint or screen lock. If that isn't available, enter the PIN again.

> [!WARNING]
> Entering the duress PIN erases your messages, dead drops, mission progress and PINs straight away, without asking.

## Features

- **Missions:** 16 files retold from nine films and seven Fleming novels. Each has orders to accept, objectives to tick off, people, a route, a coded signal to crack and a sealed debrief.
- **Messages:** private notes with an optional timer that destroys them after they're opened.
- **Dead drops:** notes pinned to a place on the map, readable only within 50 metres of it.
- **Gadgets:** field compass, spirit level, laser watch (steady light, strobe or SOS), Morse sender and a keyword cipher machine.
- **Martini:** a cocktail recipe, with a new one each time you shake.
- **Burn notice:** while unlocked, shake the phone three times, then hold the button for three seconds to erase everything.

A few example messages and dead drops are added the first time you unlock the app, so there's something to look at.

## Build and run

You need JDK 17 or newer, Android SDK Platform 37, and a device or emulator running Android 8.0 (API 26) or newer. The Gradle wrapper downloads the right Gradle version for you.

```bash
git clone https://github.com/klaudjoshkurta/qlabs-app.git
cd qlabs-app
./gradlew :app:installDebug
```

On macOS or Linux, run `chmod +x gradlew` first. On Windows, use `gradlew.bat` instead of `./gradlew`. You can also open the folder in Android Studio and press Run.

Run the unit tests:

```bash
./gradlew testDebugUnitTest
```

GitHub Actions runs the tests and a debug build on every push and pull request to `main` or `master`.

The map needs an internet connection and loads its tiles from OpenStreetMap. Dead drops need location access and Google Play services. The compass, spirit level, light and vibration depend on the phone's hardware.

## How it's built

Kotlin and Jetpack Compose (Material 3), with Navigation 3, Hilt, Room, DataStore and MapLibre.

| Module | What it holds |
| :--- | :--- |
| `:app` | Navigation, home screen, unlocking and burning |
| `:core:data` | Room database, repositories and example content |
| `:core:security` | PINs, biometrics, encryption, shake detection, sensors and flashlight |
| `:core:designsystem` | Theme, fonts, shared components and the burn animation |
| `:feature:calculator` | The calculator and PIN check |
| `:feature:briefings` | Missions and messages |
| `:feature:deaddrops` | Map and dead drops |
| `:feature:gadgets` | The five gadgets |
| `:feature:martini` | Cocktail recipes |

Feature modules depend only on core modules, never on each other.

To add a mission, add a `Mission` to [FilmMissions.kt](feature/briefings/src/main/java/com/klaudjoshkurta/qlabs/feature/briefings/missions/FilmMissions.kt) or [NovelMissions.kt](feature/briefings/src/main/java/com/klaudjoshkurta/qlabs/feature/briefings/missions/NovelMissions.kt). The tests in `MissionArchiveTest` check the whole archive.

Ideas for later versions are in [IDEAS.md](IDEAS.md).

## How private is it?

This is a fun project, not a security product. Don't trust it with real secrets.

- Message text and dead drop notes are encrypted with AES-256-GCM, using a key held in the Android Keystore.
- Message titles, dead drop locations and sender names, mission progress and both PINs are stored **unencrypted** in the app's private storage.
- Android backup is on with the default rules, so that data may be included in device backups.
- Screenshots and screen recording are blocked while the app is unlocked.
- The app doesn't lock itself when you switch away. It stays open until it's closed.
- The cipher machine is a Vigenère cipher: good for puzzles, easy to break.

## Credits

- Map data © [OpenStreetMap contributors](https://www.openstreetmap.org/copyright), drawn with [MapLibre](https://maplibre.org).
- Fonts: [Arya](core/designsystem/licenses/Arya-OFL.txt) and [Rajdhani](core/designsystem/licenses/Rajdhani-OFL.txt), under the SIL Open Font License.

This is an unofficial fan project. It isn't affiliated with or endorsed by the owners of James Bond or *007 First Light*. Mission texts are original retellings.
