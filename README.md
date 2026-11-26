# Lab 6 — Special Classes (enum, sealed class, sealed interface)

15 small console programs, one package each (`task01` … `task15`), under `src/main/kotlin`.
Each has its own `fun main()` — run it with the green ▶ next to `main` in IntelliJ / Android Studio,
then type the inputs in the Run window.

**Verified:** all 15 tasks compile and run on Kotlin 2.2.0 (zero errors/warnings).

## What each task shows
| Task | Topic | Final state delivered |
|---|---|---|
| 01 | enum basics, `entries`, `valueOf`, `ordinal` | `CANCELLED` added; identity `===` check |
| 02 | enum with property + abstract method | `MODULO` and `POWER` added |
| 03 | enum as `when` subject (exhaustive) | `DRONE` added + branch |
| 04 | sealed class, data subclasses, `data object` | base, restored |
| 05 | adding a subclass → compiler finds the `when`s | `Crypto` added |
| 06 | sealed UI state | `Offline` state added |
| 07 | sealed interface requests + sealed class responses | `RefreshRequest` added |
| 08 | sealed-class constructors (protected) | secondary ctor + `TooYoung` added |
| 09 | enum severity inside sealed incidents | `BLOCKER`/`OutOfMemory` + `ALERT` |
| 10 | enum implementing a sealed interface | `MUTE` added |
| 11 | one type in several sealed interfaces | `Waterproof` + `SmartLamp` chargeable |
| 12 | where subclasses may live (3 files) | `Errors.kt` / `DiskFull.kt` / `Main.kt` |
| 13 | **guard conditions** (`is X if …`) — needs Kotlin 2.2 | `Senior(age)` + >80 rides free |
| 14 | generic `Outcome<out T>` + `Nothing` | `parseEmail` + flat early-return style |
| 15 | enum vs sealed (support desk) | `HIGH` priority + `Reopen` action |

## Note
- Kotlin is pinned to **2.2.0** in `build.gradle.kts` because Task 13 uses guard conditions.
- The "break it on purpose / read the error / restore" steps in the worksheet are for you to try live —
  the delivered code is the **final working** state each task builds toward.
- The **WRITE** parts (Task 15 table: enum vs sealed vs normal class; Task 14's two-sentence explanation)
  are short written answers for you to add — ask me if you want them drafted.
