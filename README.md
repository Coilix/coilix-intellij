# Coilix Framework dla IntelliJ IDEA

Plugin IntelliJ IDEA ze wsparciem IDE dla frameworka [Coilix](https://github.com/Coilix/coilix) (Scala 3). To osobny produkt niż Coilix AI.

| | |
|---|---|
| Id pluginu | `dev.coilix.framework` (po publikacji w Marketplace nie da się go zmienić; JetBrains nie dopuszcza słowa „intellij” w id, ADR-0003) |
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

Obie wersje są pobierane z repozytoriów JetBrains, tak samo lokalnie i w CI. Gdy danej wersji nie da się pobrać (np. EAP), wskaż lokalne instalacje. Ścieżki zależą od komputera, więc podawaj je przez `-P` albo w `~/.gradle/gradle.properties`, nie w repo:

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

Plugin jest w [repozytorium pluginów](docs/adr/0002-custom-plugin-repository.md) pod `plugins.coilix.dev`:

1. *Settings → Plugins → ⚙ → Manage Plugin Repositories...* i dodaj `https://plugins.coilix.dev/updatePlugins.xml`.
2. W zakładce *Marketplace* wyszukaj „Coilix Framework” i zainstaluj.

Nowe wersje IDE pokazuje potem jak zwykłe aktualizacje pluginów.

Do testów lokalnego builda: *Settings → Plugins → ⚙ → Install Plugin from Disk...* i wybór zipa z `build/distributions/`.

## CI i publikacja

Każdy PR i push na `master` przechodzi `test`, `verifyPluginStructure`, `verifyPlugin` i `buildPlugin` (workflow `ci.yml`). Wydanie ([ADR-0003](docs/adr/0003-ci-and-tag-releases.md)):

1. Podnieś `pluginVersion` w `gradle.properties` w PR i scal go.
2. Daj tag na `master` i wypchnij go:

   ```powershell
   git checkout master; git pull
   git tag v0.2.0
   git push origin v0.2.0
   ```

3. Workflow `release.yml` sprawdza tag, buduje plugin, wrzuca zip i `updatePlugins.xml` na gałąź `gh-pages` tego repo (GitHub Pages pod `plugins.coilix.dev`) i tworzy GitHub Release. IDE pokaże aktualizację samo.

Gdy CI nie działa, to samo robi ręcznie `.\scripts\publish.ps1` na `master`.

## Licencja

Plugin jest na [licencji Apache 2.0](LICENSE), tak jak framework Coilix. Zasady kontrybucji (DCO, `git commit -s`) są w [CONTRIBUTING.md](CONTRIBUTING.md), a zgłaszanie podatności w [SECURITY.md](SECURITY.md).

## Znaki towarowe

Coilix Framework to niezależny projekt, niepowiązany z JetBrains s.r.o. i przez nią niepopierany. IntelliJ IDEA jest znakiem towarowym JetBrains s.r.o.
