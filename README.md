# Coilix Framework dla IntelliJ IDEA

Plugin IntelliJ IDEA ze wsparciem IDE dla frameworka [Coilix](https://github.com/Coilix/coilix) (Scala 3). To osobny produkt niż Coilix AI.

| | |
|---|---|
| Id pluginu | `dev.coilix.intellij` (po publikacji w Marketplace nie da się go zmienić) |
| Nazwa | Coilix Framework |
| Pakiet | `dev.coilix.intellij`, każda funkcja w osobnym podpakiecie |

## Funkcje

| Funkcja | Pakiet | Opis |
|---|---|---|
| [`@Slf4s`](docs/features/slf4s.md) | `dev.coilix.intellij.slf4s` | syntetyczne membery `log: org.slf4j.Logger` i `logF: IOLogger`, te same, które dodaje plugin kompilatora Coilix |

Decyzje architektoniczne są w `docs/adr/`.

## Wersje

W `gradle.properties`:

- `platformVersion`: wersja IntelliJ IDEA,
- `scalaPluginVersion`: wersja pluginu Scala,
- `pluginSinceBuild`: minimalny build IDE.

Gdy danej wersji IDE albo pluginu Scala nie da się pobrać (np. EAP), wskaż lokalne instalacje. Ścieżki zależą od komputera, więc podawaj je przez `-P` albo w `~/.gradle/gradle.properties`, nie w repo:

```properties
platformLocalPath=C:/Program Files/JetBrains/IntelliJ IDEA 262.4852.50
scalaPluginLocalPath=C:/Users/<użytkownik>/AppData/Roaming/JetBrains/IntelliJIdea2026.3/plugins/Scala
```

## Build i uruchamianie

Gradle wymaga Javy 17 lub nowszej.

```powershell
.\gradlew.bat test          # testy
.\gradlew.bat runIde        # IDE w piaskownicy z pluginem
.\gradlew.bat buildPlugin   # zip do instalacji z dysku: build/distributions/
```

Instalacja z dysku: *Settings → Plugins → ⚙ → Install Plugin from Disk...* i wybór zipa z `build/distributions/`.

## Publikacja

Plugin nie jest jeszcze w JetBrains Marketplace. Repo zostaje prywatne, dopóki nie będzie licencji i pierwszej publikacji.
