# ADR-0001: Wsparcie `@Slf4s` przez synthetic members w Scala PSI

## Status
Accepted

## Kontekst
Kod Scala oznaczony `@Slf4s` kompiluje sie po rewrite w buildzie, ale IntelliJ analizuje zrodla i zgłasza `Unresolved reference: log`.

Potrzebne jest semantyczne wsparcie po stronie IDE: resolve, typowanie i completion dla `log`.

## Decyzja
Uzywamy extension pointu Scala plugin `syntheticMembersInjector` i implementacji `SyntheticMembersInjector`.

Dla `ScTypeDefinition` z adnotacja `@Slf4s` (krotka, FQN i alias importu) plugin dodaje syntetyczny member:

- `def log: org.slf4j.Logger`

Member jest dodawany tylko gdy klasa nie ma wlasnego `log`.

## Konsekwencje
- Znika blad unresolved dla `log` w klasach z `@Slf4s`.
- Resolve i completion opieraja sie na natywnym mechanizmie Scala plugin.
- Przy braku `slf4j-api` na classpath uzywany jest fallback typu `AnyRef` bez crasha pluginu.

## Kompatybilnosc (target)
- IntelliJ IDEA `2026.1.x` (build line `261`)
- Scala plugin `2026.1.737` (konfigurowany przez `scalaPluginVersion` w `gradle.properties`)

W praktyce zalecane jest testowanie na minimum dwoch kombinacjach patch-level IDE + Scala plugin.

