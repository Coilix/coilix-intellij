# ADR-0002: Dystrybucja przez własne repozytorium pluginów na GitHub Pages

## Status

Przyjęta. Miejsce publikacji i sposób wydania zmienił [ADR-0003](0003-ci-and-tag-releases.md): `https://plugins.coilix.dev/updatePlugins.xml` z gałęzi `gh-pages` tego repo, publikowane przez CI po tagu.

## Kontekst

Repo `coilix-intellij` jest prywatne, dopóki nie ma licencji i publikacji w JetBrains Marketplace. Instalowanie zipa z dysku jest uciążliwe: każdą nową wersję trzeba zbudować i zainstalować ręcznie, a IDE nie informuje o aktualizacjach. IntelliJ nie pobiera pluginów z prywatnego repo GitHuba, bo do własnych repozytoriów pluginów nie da się podać danych logowania. Framework `Coilix/coilix` jest publiczny, a jego strona `docs.coilix.dev` stoi na GitHub Pages (gałąź `gh-pages`).

## Decyzja

- Plugin jest dystrybuowany przez [własne repozytorium pluginów](https://plugins.jetbrains.com/docs/intellij/custom-plugin-repository.html): `https://docs.coilix.dev/intellij/updatePlugins.xml`.
- Pliki leżą w katalogu `intellij/` gałęzi `gh-pages` repo `Coilix/coilix`. Workflow dokumentacji (`docs.yml`) zostawia ten katalog przy każdej publikacji.
- `updatePlugins.xml` generuje zadanie Gradle `updatePluginsXml`, a publikuje `scripts/publish.ps1`: buduje zip, kopiuje go z XML-em do `gh-pages` i wypycha. Skrypt odmawia publikacji wersji SNAPSHOT, niezatwierdzonych zmian i wersji, która już jest.
- Wersja pochodzi z `pluginVersion` w `gradle.properties`. IDE proponuje aktualizację tylko wtedy, gdy wersja jest wyższa od zainstalowanej, więc przed każdą publikacją trzeba ją podnieść.
- Publikacja była ręczna, bo buildu IDE 263.7307.200 i pluginu Scala 2026.3.801 nie dało się pobrać z repozytoriów JetBrains. Od [ADR-0003](0003-ci-and-tag-releases.md) publikuje CI po tagu, a skrypt jest drogą awaryjną.

## Konsekwencje

- Zip pluginu jest publiczny. Kod jest na licencji Apache 2.0, a repo można upublicznić niezależnie od tej decyzji.
- Adres repozytorium dodaje się w IDE raz. Potem nowe wersje przychodzą jak aktualizacje z Marketplace.
- Starsze zipy zostają w `intellij/`, więc wycofanie wersji polega na skierowaniu `updatePlugins.xml` na poprzedni zip. Wtedy trzeba podnieść wersję, bo IDE nie robi downgrade'u.
- Gdy plugin trafi do Marketplace, to repozytorium można wygasić. Id pluginu (od ADR-0003 `dev.coilix.framework`) zostaje bez zmian.
- Publikację przeniesiono do CI w [ADR-0003](0003-ci-and-tag-releases.md).
