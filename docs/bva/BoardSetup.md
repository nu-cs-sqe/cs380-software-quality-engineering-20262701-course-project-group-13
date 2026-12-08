# Board Boundary Value Analysis

Rows and columns use indices `0` through `7`. Row `0` is Black's back
rank, row `7` is White's back rank, and column `0` is the `a` file.

## `getPieceAt(int row, int col)`

Cases B01-B13 use a fresh, empty `Board` before `setupStartingPosition()`
is called. Case B14 calls setup first. To test one coordinate's boundaries, hold the other at `3`.
A valid square returns its piece, or `null` if empty. An out-of-range
row or column throws `IndexOutOfBoundsException`.

| ID | Input `(row, col)` | Expected result | Implemented? |
| --- | --- | --- | --- |
| B01 | `(-1, 3)` | Throws `IndexOutOfBoundsException` | Yes |
| B02 | `(0, 3)` | Returns `null` | Yes |
| B03 | `(1, 3)` | Returns `null` | Yes |
| B04 | `(6, 3)` | Returns `null` | Yes |
| B05 | `(7, 3)` | Returns `null` | Yes |
| B06 | `(8, 3)` | Throws `IndexOutOfBoundsException` | Yes |
| B07 | `(3, -1)` | Throws `IndexOutOfBoundsException` | Yes |
| B08 | `(3, 0)` | Returns `null` | Yes |
| B09 | `(3, 1)` | Returns `null` | Yes |
| B10 | `(3, 6)` | Returns `null` | Yes |
| B11 | `(3, 7)` | Returns `null` | Yes |
| B12 | `(3, 8)` | Throws `IndexOutOfBoundsException` | Yes |
| B13 | `(3, 3)` | Returns `null` | Yes |
| B14 | `(0, 0)` after `setupStartingPosition()` | Returns a black rook | Yes |

## `setupStartingPosition()`

This operation is package-private and expects a fresh board. G64 checks
that application callers cannot use it to alter an active game.

| ID | State before call | Expected state after call | Implemented? |
| --- | --- | --- | --- |
| B15 | Fresh, empty `Board` | All 64 squares match the layout below | Yes |
| B16 | Fresh, empty `Board` | After setup, row `1` contains a black pawn in every column | Yes |
| B17 | Fresh, empty `Board` | After setup, row `0` contains a black rook, knight, bishop, queen, king, bishop, knight, rook in columns `0` through `7` | Yes |
| B18 | Fresh, empty `Board` | After setup, row `7` contains a white rook, knight, bishop, queen, king, bishop, knight, rook in columns `0` through `7` | Yes |
| B19 | Fresh, empty `Board` | After setup, row `6` contains a white pawn in every column | Yes |
| B20 | Fresh, empty `Board` | After setup, all 32 squares in rows `2` through `5` are empty | Yes |

`Yes` means the corresponding automated test is implemented and passes.
`No` means verification is pending or failing.

### Automated test mapping

| Cases | `BoardTest` method | Coverage |
| --- | --- | --- |
| B01 | `rejectsRowBelowZero` | Row below the board |
| B06, B07, B12 | `rejectsOutOfBoundsCoordinates` | Other out-of-range boundaries |
| B02-B05, B08-B11, B13 | `returnsNullForEmptySquares` | Valid coordinate boundaries on a fresh board |
| B14, B17, B18 | `placesBackRankPieces` | All 16 back-rank squares, including the black rook at `(0, 0)` |
| B16 | `placesBlackPawnsOnRowOne` | All 8 black-pawn squares |
| B19 | `placesWhitePawnsOnRowSix` | All 8 white-pawn squares |
| B20 | `leavesMiddleRowsEmptyAfterSetup` | All 32 middle squares after setup |
| B15 | The two pawn methods, `placesBackRankPieces`, and `leavesMiddleRowsEmptyAfterSetup` | Together verify all 64 squares after setup |

Check the resulting state with `getPieceAt(row, col)`. Pieces in each
back rank are listed from column `0` to column `7`.

| Rows | Expected contents |
| --- | --- |
| `0` | Black rook, knight, bishop, queen, king, bishop, knight, rook |
| `1` | One black pawn in each column |
| `2–5` | Every square is empty |
| `6` | One white pawn in each column |
| `7` | White rook, knight, bishop, queen, king, bishop, knight, rook |

## Internal validated transfer

Package-private `movePiece(fromRow, fromCol, toRow, toCol)` is called by Game
only after validation. It transfers the existing reference and clears the
source; it does not decide legality or turn order. No public arbitrary setter
is introduced. Invalid internal calls are outside this helper's contract.

| ID | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- |
| B21 | Validated move onto an empty square | Same piece at destination; source null; other 62 references unchanged | Yes | `GameMovementTest.movesBothColorsAndAlternatesTurns` |
| B22 | Validated capture | Opposing piece replaced by the moving reference; source null; other 62 references unchanged | Yes | `GameMovementTest.capturesOpposingPieceForBothColors` |

## Internal move preview

`afterMove(fromRow, fromCol, toRow, toCol)` produces an independent board
for a validated move. It transfers the moving reference in the preview,
retains all other references besides the destination, and leaves the
original unchanged. The caller supplies valid coordinates and a piece.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| B23 | `afterMove` | Starting board with a piece at the target | Preview source clears, mover replaces target, other 62 references match, and original position is unchanged | Yes | `BoardTest.previewsCaptureWithoutChangingOriginal` |

## Internal promotion

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| B24 | `promotePawn` | Game supplies a validated pawn move and piece choice, with an empty or enemy-occupied destination | Source clears; destination contains the chosen piece of the pawn's color; the other 62 references are unchanged | Yes | `GamePromotionTest.promotesOnAdvanceOrCapture` |

## Internal en passant and draw-claim previews

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| B25 | `captureEnPassant`, `afterEnPassant` | Game supplies a validated en passant move for either color | Mover transfers to the empty destination and the pawn on the source rank and destination file is removed. Preview leaves the live board unchanged | Yes | `GameEnPassantTest.capturesAfterDoubleAdvance`, `GameEnPassantTest.rejectsExposingOwnKing` |
| B26 | `copy` | A board is copied for an intended draw claim with a legal knight move | The preview can move a piece while retaining the board rules. The live board stays unchanged if a claim ends the game | Yes | `GameDrawTest.claimWithMovePreservesTheFinalBoard`, `SuperKnightTest.kingSafetyUsesModeInPreview` |
