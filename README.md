# Kengu Client (Fabric 1.21.11)

Klientsky mod: modre GUI + animace + uvodni loading 1.5 s. Gameplay se nemeni.

## Build
1. Potrebujes JDK 21 (`java -version`).
2. Do slozky pridej Gradle wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`):
   - mas-li Gradle: `gradle wrapper --gradle-version 9.2.1`
   - nebo je zkopiruj z libovolne sablony z https://fabricmc.net/develop/template/
3. `./gradlew runClient` (prvni spusteni trva 5-15 min)
4. Hotovy jar: `./gradlew build` -> `build/libs/kengu-client-1.0.0.jar`
   (do `mods/` spolu s Fabric API)

## Struktura
- `KenguClient` - vstupni bod, napojeni na ScreenEvents
- `KenguGui` - animovana vrstva (vinetace, svetelny pas, casticky, pruh)
- `KenguIntro` - 1.5s intro s progress barem
- `assets/minecraft/textures/gui/...` - modre textury tlacitek, slideru, textovych poli, hotbaru a pozadi menu
