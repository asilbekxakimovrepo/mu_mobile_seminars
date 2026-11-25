# ComposeArchLab — Seminar 5 / Lab 8

State, state hoisting, ViewModel, sealed UI state, and a Taste Picker screen.
Run the app and use the three chips at the top (Name / SignIn / Taste) to switch parts.

## Task → file map

| Task | What | File |
|---|---|---|
| 1 | Project + Git branch `lab-8` | *(do in Android Studio / terminal)* |
| 2–3 | `remember` vs `rememberSaveable`, stateless `NameField` + stateful `NameScreen` | `MainActivity.kt` |
| 4 | Pass only what a composable needs (`Header`) | `MainActivity.kt` |
| 5 | Sealed `SignInUiState` (4 cases) | `ui/signin/SignInUiState.kt` |
| 6 | `SignInViewModel` — state down, events up | `ui/signin/SignInViewModel.kt` |
| 7 | Stateless `SignInScreen` + 4 `@Preview`s + `SignInRoute` | `ui/signin/SignInScreen.kt` |
| 8–9 | Snackbar for error + consumed-event fix (`onErrorShown`) | `SignInViewModel.kt` + `SignInScreen.kt` |
| 10 | One immutable `TastePickerState`, everything derived | `ui/taste/TastePickerState.kt` |
| 11 | `TastePickerViewModel` with `StateFlow` | `ui/taste/TastePickerViewModel.kt` |
| 12 | Stateless `ArtistCard` + `ArtistGrid` + previews | `ui/taste/ArtistCard.kt`, `ArtistGrid.kt` |
| 13 | Genre chips filter the grid; `collectAsStateWithLifecycle` | `ui/taste/TastePickerScreen.kt` |
| 14 | Bottom bar: progress ring + counter + Continue | `ui/taste/TastePickerBottomBar.kt` |
| 15 | JVM unit tests (no emulator) | `app/src/test/.../TastePickerViewModelTest.kt` |

## Still YOUR job (run-and-observe parts)
- **Task 1:** `git init`, push to GitHub, create branch `lab-8`.
- **Task 2:** type in the Name field, rotate the device — `rememberSaveable` keeps the text, plain `remember` would lose it. Write what you saw as a comment.
- **Task 4:** add a `Log.d`/recomposition counter and watch Logcat to compare passing the whole object vs just title+subtitle.
- **Task 8:** trigger an error (type an email with no `@`), see the Snackbar, rotate, and note why the consumed-event fix (Task 9) matters.

## Run the tests
Right-click `TastePickerViewModelTest` → Run, or:
```
./gradlew test
```
