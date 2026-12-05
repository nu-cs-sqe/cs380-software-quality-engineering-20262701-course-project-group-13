# SetupController Boundary Value Analysis

## Contract

`application.SetupController` owns a real `Game` and calls a `SetupView`
boundary. Construction does not render a game. A locale must be chosen through
`startGame(Locale)` before `newGame()` can reset it. A successful start/reset
replaces the board and renders the current board, White active, and messages
for the selected locale exactly once. The view displays state and does not
implement chess rules. The controller does not expose its Game.

`SetupView.showGame(Board, Color, Messages)` is a view callback. The integration
tests use a recording callback with the real controller, Game, Board, and Piece
classes. Swing rendering is verified separately.

## Cases

`Yes` means the named test is implemented and passing. `No` means pending or failing.

| ID | Method | State/input | Expected output/state | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| C01 | `SetupController(SetupView)` | Null view | Throws `NullPointerException` | Yes | `rejectsNullView` |
| C02 | Constructor | Valid recording view | No render callback | Yes | `constructorDoesNotRender` |
| C03 | `newGame()` | No language selected | Throws `IllegalStateException`; no callback | Yes | `requiresLanguageBeforeReset` |
| C04 | `startGame(Locale)` | English selected | One callback, all 64 starting squares correct, White active, English messages | Yes | `startsEnglishGame` |
| C05 | `startGame(Locale)` | Spanish selected | Same board state, Spanish messages | Yes | `startsSpanishGame` |
| C06 | `newGame()` | A Spanish game already started; reset twice | Each callback has a fresh board, White active, and the same selected messages | Yes | `resetCreatesFreshBoardAndPreservesLanguage` |
| C07 | `startGame(Locale)` | Null locale before any start | Throws `NullPointerException`; no callback; reset still rejected | Yes | `nullLocaleDoesNotStartGame` |
| C08 | `startGame(Locale)` | Null locale after a successful Spanish start | Throws `NullPointerException`; no extra callback; subsequent reset preserves Spanish | Yes | `nullLocalePreservesStartedGame` |

Tests are in `src/test/java/application/SetupControllerTest.java`. C04-C06
exercise real model collaboration for the New Game feature, not a second
gameplay feature. Reset after moves will be added when movement exists.
