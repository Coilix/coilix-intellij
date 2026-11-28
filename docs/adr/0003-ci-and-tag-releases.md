# ADR-0003: CI i wydania z tagów

## Status

Przyjęta. Zastępuje miejsce publikacji i ręczną publikację z ADR-0002.

## Kontekst

ADR-0002 zakładał ręczną publikację przez `scripts/publish.ps1`, bo w CI nie dało się pobrać IDE 263.7307.200 ani pluginu Scala 2026.3.801. IDE 2026.3 (w tym build 263.7307.200) jest już w repozytorium JetBrains. Plugin Scala 2026.3.801 to wersja z lokalnej instalacji i nie ma jej w Marketplace, ale jest tam 2026.3.26 dla buildów 263.

## Decyzja

- Build używa pluginu Scala z Marketplace (`scalaPluginVersion=2026.3.26`), więc lokalne ścieżki z `~/.gradle/gradle.properties` nie są już potrzebne.
- Workflow `ci.yml` przy każdym PR i pushu na `master` uruchamia `test`, `verifyPluginStructure`, `verifyPlugin` (Plugin Verifier na IDE z `platformVersion`) i `buildPlugin`, a zip zostawia jako artefakt.
- Workflow `release.yml` publikuje wersję po wypchnięciu tagu `vX.Y.Z`. Sprawdza, że tag zgadza się z `pluginVersion`, że wersja nie jest SNAPSHOT-em i że commit tagu jest na `master`. Potem buduje i weryfikuje plugin, kopiuje zip, `updatePlugins.xml` i stronę `site/index.html` na gałąź `gh-pages` tego repo i tworzy GitHub Release z zipem.
- Repozytorium pluginów ma własną subdomenę `https://plugins.coilix.dev` (GitHub Pages tego repo, `CNAME` w `gh-pages`). `docs.coilix.dev` zostaje tylko dla dokumentacji frameworka, a katalog `intellij/` w `gh-pages` repo `Coilix/coilix` przestaje być używany.
- Workflow pisze wyłącznie do własnego repo, więc wystarcza mu `GITHUB_TOKEN`. Nie ma klucza wdrożeniowego ani tokenu osobistego z dostępem do repo frameworka, które trzeba by przechowywać i rotować.
- `scripts/publish.ps1` zostaje jako droga awaryjna, gdy CI nie działa.

## Konsekwencje

- Wydanie to PR z nowym `pluginVersion`, scalenie i tag `vX.Y.Z` na `master`.
- Wersja, która już jest w `gh-pages`, nie zostanie nadpisana: workflow przerywa publikację.
- Plugin z adresem `docs.coilix.dev/intellij` (0.1.0) trzeba przeinstalować, co i tak wymusza zmiana id poniżej.
- Check „Build and verify” można dodać jako wymagany w rulesecie `master`.
- Każda nowa linia IDE wymaga podniesienia `platformVersion`, `scalaPluginVersion` i `pluginSinceBuild` w jednym PR. Plugin Verifier w CI pokaże niezgodności API.

## Zmiana id pluginu

Plugin Verifier odrzuca id `dev.coilix.intellij` (problem `TemplateWordInPluginId`: id nie może zawierać słowa „intellij”), a Marketplace przyjmuje tylko pluginy, które przechodzą tę kontrolę. Od wersji 0.1.1 id to `dev.coilix.framework`, zgodne z nazwą „Coilix Framework”. Pakiet Kotlina `dev.coilix.intellij` zostaje, bo reguła dotyczy tylko id. IDE traktuje plugin z nowym id jako inny plugin, więc wersję 0.1.0 trzeba odinstalować ręcznie i zainstalować 0.1.1 z repozytorium pluginów.
