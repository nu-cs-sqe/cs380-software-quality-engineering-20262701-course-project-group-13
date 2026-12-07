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
gameplay feature.

## Square selection and turns

`handleSquareClick(row, col)` requires a started game. A supported piece of the active color can be
selected, reselected, or deselected by clicking it again. With a selection,
another destination is passed to Game.tryMove. Success clears selection and
renders the updated board/turn. Rejection preserves both game state and the
selection and reports a localized error. With no selection, unselectable
squares are ignored. New Game clears selection and errors and keeps the locale.
`SetupView.showSelection` and `showInvalidMove` are optional view callbacks.

These cases are implemented in `KnightTurnControllerTest`.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| C09 | `handleSquareClick` | Before language/start | IllegalStateException; no callback | Yes | `requiresStartedGameBeforeClick` |
| C10 | `handleSquareClick` | No selection; active knight clicked | Selected coordinates reported; board/turn unchanged | Yes | `selectsActiveKnight` |
| C11 | `handleSquareClick` | No selection; empty, opponent (including a pawn), or out-of-bounds square | No selection or state change | Yes | `ignoresUnselectableFirstClick` |
| C12 | `handleSquareClick` | Selected knight clicked again | Selection becomes (-1,-1); next empty click does not move | Yes | `clickingSelectedKnightDeselects` |
| C13 | `handleSquareClick` | Another active knight clicked | Selection moves to that knight | Yes | `canReselectAnotherKnight` |
| C14 | `handleSquareClick` | Valid destination after selection, White then Black | Two real moves; each clears selection, refreshes board and switches turns | Yes | `playsAlternatingKnightTurns` |
| C15 | `handleSquareClick` | Invalid destination after selection, including each out-of-bounds axis | Board/turn/selection preserved; localized error; valid retry succeeds | Yes | `invalidDestinationKeepsSelection` |
| C16 | `newGame` | Selected/moved game or game with error | Fresh board, White active, no selection; locale retained | Yes | `newGameClearsSelectionAndErrors` |
| C17 | `startGame` | New locale chosen after selection | Fresh board, new locale, no selection | Yes | `startingAgainClearsSelection` |
| C18 | `startGame(null)` | Selected Spanish knight | Exception; existing selection and locale remain usable | Yes | `nullLocalePreservesSelection` |
| C19 | Optional view callbacks | View implements only showGame | Start/select/invalid attempt do not require extra callbacks | Yes | `optionalViewCallbacksRemainUsable` |

`KnightTurnViewTest` clicks real square buttons, inspects the
selection highlight and localized turn/error labels, executes a capture through
legal knight displacements, and checks reset in English and Spanish. These
exercise the Play a Turn feature in addition to the existing New Game feature.

## Rook and bishop integration

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| C20 | `handleSquareClick` | English and Spanish boards, select a rook and attempt a blocked move, move that rook once its path clears, then capture with a bishop | Highlights and prompts match the active locale, the blocked move preserves the turn and selection, successful moves update pieces and turn | Yes | `KnightTurnViewTest.playsRookAndBishopThroughSquareButtons` |

## Queen integration

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| C21 | `handleSquareClick` | English and Spanish boards; select the queen, attempt d1-d3 while blocked, then play a diagonal capture and straight move through square buttons | Invalid move preserves selection, board and turn; each accepted move redraws the board, clears selection and updates the localized turn label | Yes | `KnightTurnViewTest.playsQueenThroughSquareButtons` |

## Check indicator

The view's optional `showCheck(String)` callback displays the active player and
check in the turn label. A rejected move can update the move feedback without
clearing check. Reset and a successful defense refresh the displayed turn.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| C22 | `handleSquareClick`, `newGame` | English and Spanish boards; check by a knight on c7, reject an unrelated knight move, then capture the checking knight and reset | Shows localized check and preserves it on rejection; a successful defense and reset display the usual turn label | Yes | `KnightTurnViewTest.displaysCheckUntilDefended` |
| C23 | `handleSquareClick`, optional `showCheck` callback | View implements only `showGame`; White knight checks Black from c7 | View still receives the checked position and active color | Yes | `KnightTurnControllerTest.viewWithOnlyShowGameReceivesCheckedPosition` |

## Pawn promotion

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| C24 | `handleSquareClick`, `choosePromotion` | English or Spanish board; reach a legal promotion capture and dismiss the chooser | The board, turn, and selected pawn stay in place, with no invalid-move message | Yes | `KnightTurnViewTest.cancelsAndRetriesPromotion` |
| C25 | `handleSquareClick`, `choosePromotion` | Retry the capture and choose a knight | The promoted knight replaces the captured piece before the board redraws and the turn passes | Yes | `KnightTurnViewTest.cancelsAndRetriesPromotion` |

## Castling

Castling needs no new control. The player selects the king and clicks the
square two columns away. A castle that `Game` refuses is shown as an ordinary
rejected move. No new English or Spanish text is added.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| C26 | `handleSquareClick` | English and Spanish; White clears the kingside, selects the king, then clicks g1 | The board redraws with the king on g1 and the rook on f1, Black to move, the selection is cleared, and no invalid-move message appears | Yes | `SetupControllerCastlingTest.castlesWhenKingAndDestinationAreClicked` |
| C27 | `handleSquareClick` | A castle that is refused because the king moved earlier, then because the crossing square is attacked | The invalid-move message is shown, the king stays selected, and the board and turn are unchanged | Yes | `SetupControllerCastlingTest.showsInvalidMoveForRefusedCastle` |
| C28 | Real square buttons | English and Spanish; White and Black castle through the actual buttons of the board view | Piece icons move for both the king and the rook, the turn label changes once per move, and the New Game button restores the starting board | Yes | `CastlingViewTest.castlesThroughRealSquareButtons` |

## En passant integration

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| C29 | `handleSquareClick` | Following an opposing double advance, click a neighboring pawn and its empty diagonal destination on the English or Spanish board | Both old squares clear, the capturing pawn appears at its destination, selection clears, and the localized turn passes to the opponent | Yes | `KnightTurnViewTest.capturesEnPassantThroughSquareButtons` |

## Draw actions

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| C30 | `claimDraw`, `handleSquareClick` | Claim an eligible current position or select a piece and declare a destination. Try a nonqualifying destination first | Successful claim shows the localized result and locks the board. Rejection keeps the selected piece and turn | Yes | `DrawViewTest.claimsOnCurrentPosition`, `DrawViewTest.claimsWithAnIntendedMove` |
| C31 | `offerDraw`, `newGame` | Decline or accept a draw offer, try another offer after acceptance, then start a new game | Declining preserves play. Acceptance displays the localized result and disables the board. New Game restores the controls | Yes | `DrawViewTest.acceptsOrDeclinesAnOfferAndResets` |

## Additional public entry points

| ID | Method | State/input | Expected result | Implemented? | Automated test |
| --- | --- | --- | --- | --- | --- |
| C32 | `startGame(Locale, boolean)` | Start in English or Spanish with Super Knights enabled, then restart. Start through the default overload to return to standard rules. | Both players can make long jumps in variant mode, including after New Game. Standard mode rejects the long jump. | Yes | [SuperKnightViewTest.playsSuperKnightTurnsAndResets](../../src/test/java/ui/SuperKnightViewTest.java) |
| C33 | `offerDraw()`, `claimDraw()` | Controller constructed with a recording view, before language selection or game start | Both calls throw `IllegalStateException` | Yes | [DrawViewTest.requiresStartedGameBeforeOfferingOrClaiming](../../src/test/java/ui/DrawViewTest.java) |
