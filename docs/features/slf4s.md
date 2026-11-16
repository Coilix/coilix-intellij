# `@Slf4s`

W klasach, traitach i obiektach oznaczonych `@Slf4s` IntelliJ traktuje `log` jak prawdziwy member typu `org.slf4j.Logger`. To wyłącznie wsparcie IDE, bo kompilacją zajmuje się plugin kompilatora `03_slf4s_plugin` w repo `coilix`. Decyzja: [ADR-0001](../adr/0001-slf4s-synthetic-members.md).

## Kryteria akceptacji

Przeniesione z COILIX-00001 w repo `coilix`.

| # | Kryterium | Stan |
|---|---|---|
| 1 | `log.info(...)` w klasie z `@Slf4s` nie jest podkreślane | sprawdzone ręcznie 2026-11-16 na `ClasspathEnvironmentLoader` |
| 2 | Podgląd typu `log` pokazuje `org.slf4j.Logger`, a `log.` podpowiada metody loggera | sprawdzone ręcznie 2026-11-16 |
| 3 | W klasie bez `@Slf4s` odwołanie do `log` jest błędem | sprawdzone ręcznie 2026-11-16 |
| 4 | Klasa z `@Slf4s` i własnym `log` nie dostaje drugiego `log` | testy jednostkowe `ConflictGuardTest` |
| 5 | Brak `slf4j-api` na classpath nie powoduje wyjątków w IDE | typ zapasowy `AnyRef`, bez testu integracyjnego |
| 6 | Testy integracyjne na fixture'ach IntelliJ | do zrobienia |

Działa także pełna nazwa (`@dev.coilix.annotation.Slf4s`) i alias importu w Scali 2 i 3, a adnotacja albo `log` w komentarzu nie są brane pod uwagę.
