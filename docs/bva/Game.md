# Game Boundary Value Analysis

## Methods under test

- `Game()` constructs a game that is already started: it delegates to
  `startNewGame()`, so `getBoard()` and `getActiveColor()` never return `null`.
- `startNewGame()` replaces the board with a new `Board`, calls
  `setupStartingPosition()` on it, and sets the active color to `WHITE`.
- `getBoard()` returns the current board.
- `getActiveColor()` returns the color whose turn it is.

`Color` is a finite enum domain, so numeric boundaries do not apply.
Exhaustive 64-square setup checks stay in `BoardTest`;
G05 and G06 check representative squares to catch a missing call from `Game`
to `Board.setupStartingPosition()`.

Representative squares: black rook `(0, 0)`, black king `(0, 4)`, black pawn
`(1, 3)`, empty `(3, 3)`, white pawn `(6, 3)`, white queen `(7, 3)`, white
rook `(7, 7)`.

## Cases and automated test mapping

`Yes` means the corresponding automated test is implemented and passes.
`No` means verification is pending or failing.

| ID | Method(s) under test | State of the system | Expected output | Implemented? | Automated test |
| --- | --- | --- | --- | --- | --- |
| G01 | `Game()`, `getBoard()` | A newly constructed `Game` | Returns a non-null `Board` | Yes | `GameTest.constructorCreatesBoard` |
| G02 | `Game()`, `getActiveColor()` | A newly constructed `Game` | Returns `Color.WHITE` | Yes | `GameTest.newGameStartsWithWhite` |
| G03 | `getBoard()` | `getBoard()` called twice with no `startNewGame()` between | Both calls return the same non-null `Board` instance | Yes | `GameTest.getBoardReturnsSameInstance` |
| G04 | `startNewGame()`, `getBoard()` | `startNewGame()` called on an initialized `Game` | `getBoard()` returns a different `Board` instance than before | Yes | `GameTest.startNewGameReplacesBoard` |
| G05 | `Game()`, `startNewGame()`, `getBoard()` | A new `Game`, and a `Game` after `startNewGame()` | Board matches the standard starting position at the representative squares | Yes | `GameTest.constructorSetsUpStartingPosition`, `GameTest.startNewGameSetsUpStartingPosition` |
| G06 | `startNewGame()`, `getBoard()`, `getActiveColor()` | `startNewGame()` called several times in a row | Each call gives a new, initialized `Board`, and `WHITE` is active after each call | Yes | `GameTest.repeatedStartNewGameResetsEachTime` |

## Basic knight turns

`canSelectPiece(row, col)` accepts only an in-bounds knight of the active color.
`tryMove(fromRow, fromCol, toRow, toCol)` returns false without changing any
square or the turn when selection or MovementValidator rejects the move.
Otherwise it transfers the same piece, clears the source, replaces an opposing
destination piece if present, and switches the active color once. The current
Board instance is retained. This increment does not implement king-safety,
check/checkmate, or rules for other pieces.

Coordinates have boundaries -1, 0, 1, 6, 7, 8. Tests inspect all 64 references
when checking rejection or preservation outside the two changed squares.
The following cases are implemented in `GameMovementTest`.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| G07 | `canSelectPiece` | Active White or Black knight, including columns 1 and 6 and rows 0 and 7 | true | Yes | `selectsOnlyActiveKnights` |
| G08 | `canSelectPiece` | Empty square, inactive piece, or active non-knight | false | Yes | `rejectsUnselectableSquares` |
| G09 | `canSelectPiece` | Row or column -1 or 8 | false without throwing | Yes | `rejectsOutOfBoundsSelection` |
| G10 | `tryMove` | White b1-c3, then Black b8-c6 | true; each transfer changes exactly source/destination, keeps board identity, and alternates turns | Yes | `movesBothColorsAndAlternatesTurns` |
| G11 | `tryMove` | Any endpoint outside the board | false; all squares and active player unchanged | Yes | `rejectsOutOfBoundsMoves` |
| G12 | `tryMove` | Inactive knight, empty source, non-knight, same square, invalid displacement, or friendly destination | false; all squares and active player unchanged | Yes | `rejectsMovesWithoutChangingState` |
| G13 | `tryMove` | White or Black knight captures an opposing pawn after real alternating turns | Same knight replaces target, source empty, exactly one piece removed, turn switches | Yes | `capturesOpposingPieceForBothColors` |
| G14 | `startNewGame` | Game after turns and a capture | Fresh standard board, 32 pieces, White active | Yes | `resetAfterPlayRestoresStartingPosition` |
| G15 | `canSelectPiece` | Active knight moved onto column 0 or 7 through real turns | true on both file boundaries | Yes | `selectsKnightOnFileBoundary` |
