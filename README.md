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

## Instalacja

Plugin jest w [repozytorium pluginów](docs/adr/0002-custom-plugin-repository.md) na stronie Coilix:

1. *Settings → Plugins → ⚙ → Manage Plugin Repositories...* i dodaj `https://docs.coilix.dev/intellij/updatePlugins.xml`.
2. W zakładce *Marketplace* wyszukaj „Coilix Framework” i zainstaluj.

Nowe wersje IDE pokazuje potem jak zwykłe aktualizacje pluginów.

Do testów lokalnego builda: *Settings → Plugins → ⚙ → Install Plugin from Disk...* i wybór zipa z `build/distributions/`.

## Publikacja

1. Podnieś `pluginVersion` w `gradle.properties` i zatwierdź zmiany.
2. Uruchom `.\scripts\publish.ps1`. Skrypt buduje zip, kopiuje go z `updatePlugins.xml` do `intellij/` na gałęzi `gh-pages` repo `Coilix/coilix` i wypycha.

## Licencja

Plugin jest na [licencji Apache 2.0](LICENSE), tak jak framework Coilix. Zasady kontrybucji (DCO, `git commit -s`) są w [CONTRIBUTING.md](CONTRIBUTING.md), a zgłaszanie podatności w [SECURITY.md](SECURITY.md).

## Znaki towarowe

Coilix Framework to niezależny projekt, niepowiązany z JetBrains s.r.o. i przez nią niepopierany. IntelliJ IDEA jest znakiem towarowym JetBrains s.r.o.
