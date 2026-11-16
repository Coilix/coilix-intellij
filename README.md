# Slf4sPlugin

Plugin IntelliJ dodaje semantyczne wsparcie dla adnotacji `@Slf4s` w kodzie Scala.

## Co robi plugin

- wykrywa `@Slf4s` (krotka nazwa, FQN, alias importu),
- dodaje syntetyczny member `log`,
- wystawia `log` jako `org.slf4j.Logger` (lub `AnyRef` jako fallback, gdy `slf4j-api` nie jest na classpath),
- nie dodaje synthetic member, gdy klasa ma juz wlasny `log`.

Mechanizm jest oparty o extension point Scala plugin: `syntheticMembersInjector`.

## Architektura

- `src/main/kotlin/com/scaling/slf4s/core/AnnotationDetector.kt`
- `src/main/kotlin/com/scaling/slf4s/core/ConflictGuard.kt`
- `src/main/kotlin/com/scaling/slf4s/scala/LoggerTypeResolver.kt`
- `src/main/kotlin/com/scaling/slf4s/scala/Slf4sSyntheticMembersInjector.kt`

Decyzja architektoniczna jest opisana w `docs/adr-0001-slf4s-synthetic-members.md`.

## Konfiguracja wersji

W `gradle.properties`:

- `platformVersion` - wersja IntelliJ IDEA,
- `scalaPluginVersion` - wersja Scala plugin,
- `pluginSinceBuild` - minimalny build IDE.

Gdy tej wersji IDE lub pluginu Scala nie da sie pobrac (np. EAP), wskaz lokalne instalacje.
Sciezki sa zalezne od maszyny, wiec podawaj je przez `-P` albo w `~/.gradle/gradle.properties`, nie w repo:

```properties
platformLocalPath=C:/Program Files/JetBrains/IntelliJ IDEA 262.4852.50
scalaPluginLocalPath=C:/Users/Pawel/AppData/Roaming/JetBrains/IntelliJIdea2026.3/plugins/Scala
```

## Szybki start

Wymagane jest Java 17+ do uruchamiania Gradle.

```powershell
Set-Location "C:\Users\Pawel\IdeaProjects\Slf4sPlugin"
.\gradlew.bat runIde
```

## Testy

Aktualnie sa testy jednostkowe logiki detekcji i konfliktow:

```powershell
Set-Location "C:\Users\Pawel\IdeaProjects\Slf4sPlugin"
.\gradlew.bat test
```

Do testow integracyjnych resolve/completion w Scala PSI zalecane jest uruchamianie tych samych testow na minimum 2 kombinacjach `platformVersion` + `scalaPluginVersion`.
