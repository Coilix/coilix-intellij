# ADR-0001: Wsparcie `@Slf4s` przez syntetyczne membery w PSI Scali

## Status

Przyjęta.

## Kontekst

Plugin kompilatora Coilix (`03_slf4s_plugin` w repo `coilix`) dodaje przed typerem pole `log: org.slf4j.Logger` do definicji oznaczonych `@Slf4s` (`dev.coilix.annotation.Slf4s`). IntelliJ nie uruchamia pluginów kompilatora podczas analizy kodu, więc bez wsparcia IDE `log` jest nierozwiązany i podkreślony na czerwono.

## Decyzja

- Extension point `org.intellij.scala.syntheticMemberInjector` pluginu Scala i implementacja `SyntheticMembersInjector`.
- Dla `ScTypeDefinition` z adnotacją `@Slf4s` (prosta nazwa, pełna nazwa albo alias importu w Scali 2 i 3) plugin dodaje `def log: _root_.org.slf4j.Logger`. Prefiks `_root_` chroni przed pakietem `org` zdefiniowanym w projekcie.
- Adnotacja jest rozpoznawana po prostej nazwie `Slf4s`, tak samo jak w pluginie kompilatora (`NameBasedSlf4sAnnotationDetector`), żeby IDE i kompilator się nie rozjeżdżały.
- Member nie jest dodawany, gdy definicja ma już własny `log`.
- Komentarze i scaladoc są pomijane przy wykrywaniu adnotacji i własnego `log`.

## Konsekwencje

- Resolve, typowanie i podpowiadanie `log` korzystają z natywnego mechanizmu pluginu Scala.
- Bez `slf4j-api` na classpath modułu member ma typ `AnyRef`, a plugin nie rzuca wyjątków.
- API pluginu Scala zmienia się między wersjami, więc każdą nową wersję IDE trzeba sprawdzić (`verifyPlugin`).

## Historia

Pierwsza wersja powstała jako moduł sbt `11_intellij_plugin` w repo `coilix` (COILIX-00001). Przeniesiono ją do osobnego repo `coilix-intellij` z buildem Gradle, żeby nie mieszać Gradle z sbt we frameworku i korzystać z oficjalnych narzędzi JetBrains do weryfikacji, podpisu i publikacji.
