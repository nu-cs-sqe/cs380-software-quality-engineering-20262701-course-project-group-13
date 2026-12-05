# AttackDetector Boundary Value Analysis

`isSquareAttacked(board, row, col, attackingColor)` reports whether a piece
of the given color attacks that square. It uses the piece's attack pattern
and intervening blockers. The target's own occupancy and color are irrelevant:
pieces can defend friendly pieces, and pawns attack empty forward diagonals.
Pinned pieces also count as attackers. This query does not apply turn order or
simulate moves.

`isInCheck(board, kingColor)` finds that color's king and checks whether
the opposing color attacks its square. The position must contain the queried
king. Both queries leave the board unchanged.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| AD01 | Both | Null board or null color | NullPointerException | Yes | `rejectsNullInputs` |
| AD02 | `isSquareAttacked` | Each target axis at -1 or 8 | False without looking up an invalid square | Yes | `rejectsOutOfBoundsTargets` |
| AD03 | `isSquareAttacked` | Target at 0, 1, 6, and 7 on both axes, attacked by a knight | True at each in-bounds edge and adjacent value | Yes | `detectsAttacksAtBoardBoundaries` |
| AD04 | `isSquareAttacked` | Empty board, mismatched attacker color, or target is the piece's own square | False | Yes | `ignoresMissingOrWrongColorAttackers`, `piecesDoNotAttackTheirOwnSquare` |
| AD05 | `isSquareAttacked` | From an interior square, rook/bishop/queen straight, diagonal, or off-pattern targets | True only for the piece's permitted pattern | Yes | `recognizesSlidingPatterns` |
| AD06 | `isSquareAttacked` | Sliding ray with a blocker at an intermediate square | Blocker square is attacked; beyond it is not attacked by that piece | Yes | `slidingAttacksStopAtFirstBlocker` |
| AD07 | `isSquareAttacked` | Knight L-shape in all eight directions; adjacent blockers and off-pattern targets | True for L-shapes only; blockers have no effect | Yes | `knightsJumpInEveryDirection`, `rejectsNonKnightPatterns` |
| AD08 | `isSquareAttacked` | King with adjacent straight/diagonal targets and targets two squares away | True only one square away | Yes | `recognizesAdjacentKingAttacks` |
| AD09 | `isSquareAttacked` | White and Black pawn diagonals, forward, backward, sideways, and two-square targets | True only one forward diagonal; White row decreases and Black row increases | Yes | `pawnsAttackOnlyOneForwardDiagonal` |
| AD10 | `isSquareAttacked` | Target empty or occupied by a friend or opponent | Same result in all three cases | Yes | `targetOccupancyDoesNotChangeAttacks` |
| AD11 | `isSquareAttacked` | Knight pinned to its king by an opposing rook | Its L-shaped target is still attacked | Yes | `pinnedPieceStillAttacks` |
| AD12 | `isInCheck` | White or Black king attacked by the other color | True for the queried king | Yes | `detectsCheckAgainstEitherKing` |
| AD13 | `isInCheck` | Both kings on a real starting board, or only a friendly rook on a clear ray toward the queried king | False | Yes | `startingKingsAreNotInCheck`, `friendlyAttacksDoNotPutKingInCheck` |
| AD14 | `isInCheck` | The opposing king is present and the queried king is absent | IllegalArgumentException | Yes | `rejectsPositionWithoutQueriedKing` |
| AD15 | Both | Checked position with several pieces | All 64 square references are unchanged after the queries | Yes | `queriesPreserveBoard` |
