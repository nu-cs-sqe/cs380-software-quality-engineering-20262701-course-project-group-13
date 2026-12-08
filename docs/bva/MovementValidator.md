# Movement Validator Boundary Value Analysis

## Method under test

Proposed contract for team review:

`MovementValidator.isValidMovement(Board board, int fromRow, int fromCol, int toRow, int toCol)`

The method reports whether a basic knight move is valid on the supplied board.
Validation leaves every square unchanged. Turn order, king safety, actual moves
and captures, and rules for other pieces are outside this contract. All cases
supply a board. Null-board behavior is unspecified.

## Partitions and boundary values

- Each source and destination axis has the same valid range, `0` through `7`.
  The boundary values are `-1, 0, 1, 6, 7, 8`. Vary one axis at a time for
  out-of-range inputs. Use valid L-shaped moves for the in-range cases so a
  displacement check cannot mask a coordinate rejection.
- The valid absolute displacement pairs are `(2, 1)` and `(1, 2)`.
  Test all four sign combinations for each pair. The invalid cases include
  `(0, 0)`, one- and two-square moves along either straight axis, the adjacent diagonal `(1, 1)`, the wider
  diagonal `(2, 2)`, and an adjacent value beyond the valid long leg, `3`,
  on either axis. Use an interior source to separate these cases from bounds.
- An occupied source partitions into knight and unsupported piece type.
  A valid knight displacement partitions destination occupancy into empty,
  friendly, and opposing. Blocking pieces between the endpoints have no effect.
- Use an isolated Board stub for selected positions and a real initialized
  Board for the jump and board-preservation integration cases. The stub's
  superclass construction still allocates the real Board's empty backing array.
  The stub overrides lookup to use its own fixture squares and overrides setup
  to fail if called. Validation therefore does not use the real Board's lookup,
  starting-position logic, or backing array in these unit cases.

## Cases and automated test mapping

All cases call `isValidMovement`. Coordinates are `(row, col)`.
Unless stated otherwise, the source is a white knight when in range and all
other squares are empty. For invalid endpoints, a strict Board stub rejects
any lookup outside the board so the test requires the validator to return
`false` without relying on an out-of-range lookup. The invalid-destination
cases preserve a valid L-shaped displacement.

`Yes` means the automated test is implemented and passes.
The method names refer to `MovementValidatorTest` except for MV35 and MV37,
which refer to `MovementValidatorIntegrationTest`.

### Coordinate boundaries and board edges

| ID | Source → destination | State or boundary | Expected output | Implemented? | Automated test |
| --- | --- | --- | --- | --- | --- |
| MV01 | `(-1, 3) → (1, 4)` | Source row below range | `false` | Yes | `rejectsOutOfBoundsSource` |
| MV02 | `(8, 3) → (6, 4)` | Source row above range | `false` | Yes | `rejectsOutOfBoundsSource` |
| MV03 | `(3, -1) → (4, 1)` | Source column below range | `false` | Yes | `rejectsOutOfBoundsSource` |
| MV04 | `(3, 8) → (4, 6)` | Source column above range | `false` | Yes | `rejectsOutOfBoundsSource` |
| MV05 | `(1, 3) → (-1, 4)` | Destination row below range | `false` | Yes | `rejectsOutOfBoundsDestination` |
| MV06 | `(6, 3) → (8, 4)` | Destination row above range | `false` | Yes | `rejectsOutOfBoundsDestination` |
| MV07 | `(3, 1) → (4, -1)` | Destination column below range | `false` | Yes | `rejectsOutOfBoundsDestination` |
| MV08 | `(3, 6) → (4, 8)` | Destination column above range | `false` | Yes | `rejectsOutOfBoundsDestination` |
| MV09 | `(0, 0) → (1, 2)` | Inward from the first corner | `true` | Yes | `acceptsInBoundsEdgeAndCornerMoves` |
| MV10 | `(1, 2) → (0, 0)` | Onto the first corner | `true` | Yes | `acceptsInBoundsEdgeAndCornerMoves` |
| MV11 | `(7, 7) → (6, 5)` | Inward from the opposite corner | `true` | Yes | `acceptsInBoundsEdgeAndCornerMoves` |
| MV12 | `(6, 5) → (7, 7)` | Onto the opposite corner | `true` | Yes | `acceptsInBoundsEdgeAndCornerMoves` |
| MV13 | `(2, 0) → (0, 1)` | Between adjacent edges | `true` | Yes | `acceptsInBoundsEdgeAndCornerMoves` |
| MV14 | `(0, 1) → (2, 0)` | Reverse move between adjacent edges | `true` | Yes | `acceptsInBoundsEdgeAndCornerMoves` |
| MV15 | `(5, 7) → (7, 6)` | Between the opposite adjacent edges | `true` | Yes | `acceptsInBoundsEdgeAndCornerMoves` |
| MV16 | `(7, 6) → (5, 7)` | Reverse move between the opposite adjacent edges | `true` | Yes | `acceptsInBoundsEdgeAndCornerMoves` |

MV09–MV16 exercise `0, 1, 6, 7` on both axes at both endpoints.

### Displacement

The source is `(3, 3)` in each case. The signed displacement is destination
minus source.

| ID | Destination | Displacement (row, col) | Expected output | Implemented? | Automated test |
| --- | --- | --- | --- | --- | --- |
| MV17 | `(5, 4)` | `(+2, +1)` | `true` | Yes | `acceptsKnightDirections` |
| MV18 | `(5, 2)` | `(+2, -1)` | `true` | Yes | `acceptsKnightDirections` |
| MV19 | `(1, 4)` | `(-2, +1)` | `true` | Yes | `acceptsKnightDirections` |
| MV20 | `(1, 2)` | `(-2, -1)` | `true` | Yes | `acceptsKnightDirections` |
| MV21 | `(4, 5)` | `(+1, +2)` | `true` | Yes | `acceptsKnightDirections` |
| MV22 | `(4, 1)` | `(+1, -2)` | `true` | Yes | `acceptsKnightDirections` |
| MV23 | `(2, 5)` | `(-1, +2)` | `true` | Yes | `acceptsKnightDirections` |
| MV24 | `(2, 1)` | `(-1, -2)` | `true` | Yes | `acceptsKnightDirections` |
| MV25 | `(3, 3)` | `(0, 0)`, same square | `false` | Yes | `rejectsInvalidDisplacement` |
| MV26 | `(5, 3)` | `(2, 0)`, straight along a column | `false` | Yes | `rejectsInvalidDisplacement` |
| MV27 | `(3, 5)` | `(0, 2)`, straight along a row | `false` | Yes | `rejectsInvalidDisplacement` |
| MV28 | `(4, 4)` | `(1, 1)`, adjacent diagonal | `false` | Yes | `rejectsInvalidDisplacement` |
| MV29 | `(5, 5)` | `(2, 2)`, wider diagonal | `false` | Yes | `rejectsInvalidDisplacement` |
| MV30 | `(6, 4)` | `(3, 1)`, row displacement too large | `false` | Yes | `rejectsInvalidDisplacement` |
| MV31 | `(4, 6)` | `(1, 3)`, column displacement too large | `false` | Yes | `rejectsInvalidDisplacement` |
| MV38 | `(4, 3)` | `(1, 0)`, one square along a column | `false` | Yes | `rejectsInvalidDisplacement` |
| MV39 | `(3, 4)` | `(0, 1)`, one square along a row | `false` | Yes | `rejectsInvalidDisplacement` |

### Occupancy, piece type, and board preservation

| ID | Source → destination | Board state | Expected output | Implemented? | Automated test |
| --- | --- | --- | --- | --- | --- |
| MV32 | `(3, 3) → (5, 4)` | Empty source and destination | `false` | Yes | `rejectsEmptySource` |
| MV33 | `(3, 3) → (5, 4)` | White knight and white pawn | `false` | Yes | `rejectsFriendlyDestination` |
| MV34 | `(3, 3) → (5, 4)` | White knight and black pawn | `true`, both pieces remain in place | Yes | `acceptsOpposingDestination` |
| MV35 | `(0, 1) → (2, 2)` | Real starting board with a black knight at the source, black pawns at `(1, 1)` and `(1, 2)`, and an empty destination | `true`, all 64 squares retain their original piece references | Yes | `acceptsJumpWithoutChangingBoard` |
| MV36 | `(3, 3) → (5, 4)` | Source is a white pawn. Rook support is covered by MV42–MV140. Bishop rejection on the same displacement is covered by MV164. Queen rejection is covered by MV219. King rejection is covered by MV261 | `false` for each type | Superseded | `rejectsUnsupportedPieceTypes` |
| MV37 | `(0, 1) → (1, 3)` | Real starting board with a black knight at the source and a black pawn at the destination | `false`, all 64 squares retain their original piece references | Yes | `rejectsFriendlyMoveWithoutChangingBoard` |
| MV40 | `(3, 3) → (5, 4)` | Black knight and white pawn on an isolated Board stub | `true`, both pieces remain in place | Yes | `acceptsOpposingDestination` |
| MV41 | `(3, 3) → (5, 4)` | Black knight and empty destination on an isolated Board stub | `true` | Yes | `acceptsBlackKnightOnEmptyDestination` |

MV17–MV24 also cover an empty destination. MV35 uses an occupied intervening
rank on the normal starting board to verify that validation allows the jump.

## Rook movement and path obstruction

Extends `isValidMovement` with rook support. The signature, the shared coordinate, empty-source and
destination checks, and the knight cases MV01–MV41 are unchanged.

A rook moves any distance from 1 to 7 along one row or one column. It cannot jump, so every square
between the source and destination must be empty, whatever its color. The destination is judged
separately: empty or opposing is accepted, friendly is rejected. Validation never changes the board.

Fixtures: coordinates are `(row, col)`. Unless stated, tests use an isolated Board stub with a white rook
at the source and all other squares empty. Blockers are pawns, because the blocker type does not matter.
Cases are planned and marked not implemented until their tests pass.

### Rook: valid straight-line movement

Covers all four directions at distances 1, 2, 3, 6, and 7, including board edges and corners. Empty boards isolate geometry from occupancy.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV42 | (3, 3) → (4, 3) | White rook at source, otherwise empty | Minimum distance 1, increasing row | `true` | Yes | `acceptsAdjacentRookMoves` |
| MV43 | (3, 3) → (2, 3) | White rook at source, otherwise empty | Minimum distance 1, decreasing row | `true` | Yes | `acceptsAdjacentRookMoves` |
| MV44 | (3, 3) → (3, 4) | White rook at source, otherwise empty | Minimum distance 1, increasing column | `true` | Yes | `acceptsAdjacentRookMoves` |
| MV45 | (3, 3) → (3, 2) | White rook at source, otherwise empty | Minimum distance 1, decreasing column | `true` | Yes | `acceptsAdjacentRookMoves` |
| MV46 | (0, 0) → (0, 1) | White rook at source, otherwise empty | Distance 1 from a corner along an edge | `true` | Yes | `acceptsAdjacentRookMoves` |
| MV47 | (7, 7) → (6, 7) | White rook at source, otherwise empty | Distance 1 from the opposite corner along an edge | `true` | Yes | `acceptsAdjacentRookMoves` |
| MV48 | (3, 3) → (5, 3) | White rook at source, otherwise empty | Distance 2 (minimum + 1), increasing row | `true` | Yes | `acceptsIntermediateDistanceRookMoves` |
| MV49 | (3, 3) → (3, 5) | White rook at source, otherwise empty | Distance 2 (minimum + 1), increasing column | `true` | Yes | `acceptsIntermediateDistanceRookMoves` |
| MV50 | (3, 3) → (6, 3) | White rook at source, otherwise empty | Distance 3, increasing row | `true` | Yes | `acceptsIntermediateDistanceRookMoves` |
| MV51 | (3, 3) → (0, 3) | White rook at source, otherwise empty | Distance 3, decreasing row | `true` | Yes | `acceptsIntermediateDistanceRookMoves` |
| MV52 | (3, 3) → (3, 6) | White rook at source, otherwise empty | Distance 3, increasing column | `true` | Yes | `acceptsIntermediateDistanceRookMoves` |
| MV53 | (3, 3) → (3, 0) | White rook at source, otherwise empty | Distance 3, decreasing column | `true` | Yes | `acceptsIntermediateDistanceRookMoves` |
| MV54 | (0, 0) → (6, 0) | White rook at source, otherwise empty | Distance 6 (maximum - 1), increasing row | `true` | Yes | `acceptsIntermediateDistanceRookMoves` |
| MV55 | (7, 7) → (7, 1) | White rook at source, otherwise empty | Distance 6 (maximum - 1), decreasing column | `true` | Yes | `acceptsIntermediateDistanceRookMoves` |
| MV56 | (0, 0) → (7, 0) | White rook at source, otherwise empty | Maximum distance 7. Corner to corner, increasing row | `true` | Yes | `acceptsFullBoardRookMoves` |
| MV57 | (7, 0) → (0, 0) | White rook at source, otherwise empty | Maximum distance 7. Corner to corner, decreasing row | `true` | Yes | `acceptsFullBoardRookMoves` |
| MV58 | (0, 0) → (0, 7) | White rook at source, otherwise empty | Maximum distance 7. Corner to corner, increasing column | `true` | Yes | `acceptsFullBoardRookMoves` |
| MV59 | (0, 7) → (0, 0) | White rook at source, otherwise empty | Maximum distance 7. Corner to corner, decreasing column | `true` | Yes | `acceptsFullBoardRookMoves` |
| MV60 | (7, 7) → (0, 7) | White rook at source, otherwise empty | Maximum distance 7. Opposite corner, decreasing row | `true` | Yes | `acceptsFullBoardRookMoves` |
| MV61 | (0, 7) → (7, 7) | White rook at source, otherwise empty | Maximum distance 7. Opposite corner, increasing row | `true` | Yes | `acceptsFullBoardRookMoves` |
| MV62 | (7, 7) → (7, 0) | White rook at source, otherwise empty | Maximum distance 7. Opposite corner, decreasing column | `true` | Yes | `acceptsFullBoardRookMoves` |
| MV63 | (7, 0) → (7, 7) | White rook at source, otherwise empty | Maximum distance 7. Opposite corner, increasing column | `true` | Yes | `acceptsFullBoardRookMoves` |
| MV64 | (3, 0) → (3, 7) | White rook at source, otherwise empty | Maximum distance 7. Edge to edge along an interior row | `true` | Yes | `acceptsFullBoardRookMoves` |
| MV65 | (3, 7) → (3, 0) | White rook at source, otherwise empty | Maximum distance 7. Edge to edge, reverse | `true` | Yes | `acceptsFullBoardRookMoves` |
| MV66 | (0, 3) → (7, 3) | White rook at source, otherwise empty | Maximum distance 7. Edge to edge along an interior column | `true` | Yes | `acceptsFullBoardRookMoves` |
| MV67 | (7, 3) → (0, 3) | White rook at source, otherwise empty | Maximum distance 7. Edge to edge, reverse | `true` | Yes | `acceptsFullBoardRookMoves` |

### Rook: invalid displacement

Every destination is in bounds and empty, so only the displacement can cause rejection.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV68 | (3, 3) → (3, 3) | White rook at source, otherwise empty | Zero displacement | `false` | Yes | `rejectsRookSameSquare` |
| MV69 | (3, 3) → (4, 4) | White rook at source, otherwise empty | Adjacent diagonal | `false` | Yes | `rejectsRookDiagonalMoves` |
| MV70 | (3, 3) → (2, 2) | White rook at source, otherwise empty | Adjacent diagonal, opposite direction | `false` | Yes | `rejectsRookDiagonalMoves` |
| MV71 | (3, 3) → (5, 5) | White rook at source, otherwise empty | Wider diagonal | `false` | Yes | `rejectsRookDiagonalMoves` |
| MV72 | (3, 3) → (6, 0) | White rook at source, otherwise empty | Wider anti-diagonal | `false` | Yes | `rejectsRookDiagonalMoves` |
| MV73 | (3, 3) → (5, 4) | White rook at source, otherwise empty | Knight displacement (+2, +1) | `false` | Yes | `rejectsRookKnightDisplacements` |
| MV74 | (3, 3) → (4, 5) | White rook at source, otherwise empty | Knight displacement (+1, +2) | `false` | Yes | `rejectsRookKnightDisplacements` |
| MV75 | (3, 3) → (1, 2) | White rook at source, otherwise empty | Knight displacement (-2, -1) | `false` | Yes | `rejectsRookKnightDisplacements` |
| MV76 | (3, 3) → (2, 1) | White rook at source, otherwise empty | Knight displacement (-1, -2) | `false` | Yes | `rejectsRookKnightDisplacements` |
| MV77 | (3, 3) → (6, 4) | White rook at source, otherwise empty | Both axes change, (+3, +1) | `false` | Yes | `rejectsRookOtherNonStraightMoves` |
| MV78 | (3, 3) → (7, 0) | White rook at source, otherwise empty | Both axes change, (+4, -3) | `false` | Yes | `rejectsRookOtherNonStraightMoves` |
| MV79 | (0, 0) → (7, 7) | White rook at source, otherwise empty | Longest diagonal, distance 7 on both axes | `false` | Yes | `rejectsRookDiagonalMoves` |

### Rook: coordinate boundaries

MV01–MV08 already cover the shared coordinate check before piece lookup. These cases only show that rook movement reaches the same check, using straight-line displacements so the geometry cannot mask the rejection. The strict stub throws if the validator looks up an out-of-range square.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV80 | (-1, 3) → (3, 3) | Strict Board stub | Source row below range, straight line to an in-range square | `false` | Yes | `rejectsRookOutOfBoundsSource` |
| MV81 | (8, 3) → (3, 3) | Strict Board stub | Source row above range, straight line to an in-range square | `false` | Yes | `rejectsRookOutOfBoundsSource` |
| MV82 | (3, -1) → (3, 3) | Strict Board stub | Source column below range, straight line to an in-range square | `false` | Yes | `rejectsRookOutOfBoundsSource` |
| MV83 | (3, 8) → (3, 3) | Strict Board stub | Source column above range, straight line to an in-range square | `false` | Yes | `rejectsRookOutOfBoundsSource` |
| MV84 | (0, 3) → (-1, 3) | White rook at source on the edge, otherwise empty | Rook on the top edge, row 0 → -1, one square past the boundary | `false` | Yes | `rejectsRookOutOfBoundsDestination` |
| MV85 | (7, 3) → (8, 3) | White rook at source on the edge, otherwise empty | Rook on the bottom edge, row 7 → 8, one square past the boundary | `false` | Yes | `rejectsRookOutOfBoundsDestination` |
| MV86 | (3, 0) → (3, -1) | White rook at source on the edge, otherwise empty | Rook on the left edge, column 0 → -1, one square past the boundary | `false` | Yes | `rejectsRookOutOfBoundsDestination` |
| MV87 | (3, 7) → (3, 8) | White rook at source on the edge, otherwise empty | Rook on the right edge, column 7 → 8, one square past the boundary | `false` | Yes | `rejectsRookOutOfBoundsDestination` |

### Rook: short paths

Zero intervening squares are covered by the distance 1 cases above. A blocker on the only intervening square and one next to the destination catch off-by-one errors.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV88 | (3, 3) → (3, 5) | White pawn at (3, 4) is the only intervening square | One intervening square, increasing column | `false` | Yes | `rejectsRookWithSingleInterveningBlocker` |
| MV89 | (3, 3) → (3, 1) | Black pawn at (3, 2) is the only intervening square | One intervening square, decreasing column | `false` | Yes | `rejectsRookWithSingleInterveningBlocker` |
| MV90 | (3, 3) → (5, 3) | White pawn at (4, 3) is the only intervening square | One intervening square, increasing row | `false` | Yes | `rejectsRookWithSingleInterveningBlocker` |
| MV91 | (3, 3) → (1, 3) | Black pawn at (2, 3) is the only intervening square | One intervening square, decreasing row | `false` | Yes | `rejectsRookWithSingleInterveningBlocker` |
| MV92 | (3, 3) → (3, 6) | Black pawn at (3, 5), one square before the destination | Blocker immediately before the destination, increasing column | `false` | Yes | `rejectsRookBlockedBeforeDestination` |
| MV93 | (3, 3) → (3, 0) | White pawn at (3, 1), one square before the destination | Blocker immediately before the destination, decreasing column | `false` | Yes | `rejectsRookBlockedBeforeDestination` |
| MV94 | (3, 3) → (6, 3) | White pawn at (5, 3), one square before the destination | Blocker immediately before the destination, increasing row | `false` | Yes | `rejectsRookBlockedBeforeDestination` |
| MV95 | (3, 3) → (0, 3) | Black pawn at (1, 3), one square before the destination | Blocker immediately before the destination, decreasing row | `false` | Yes | `rejectsRookBlockedBeforeDestination` |

### Rook: blocker position along the longest path

Each rook starts on a corner and travels the full 7 squares, so there are 6 intervening squares. Blocker positions are the first, third (middle), last, and a pair on the second and fifth squares. Both traversal directions are covered on both axes. A path loop that skips a square, reverses direction, or tests the source or destination fails here.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV96 | (0, 0) → (0, 7) | White pawn at (0, 1), destination empty | Friendly piece on the first intervening square, increasing column | `false` | Yes | `rejectsRookBlockedAtFirstInterveningSquare` |
| MV97 | (0, 7) → (0, 0) | White pawn at (0, 6), destination empty | Friendly piece on the first intervening square, decreasing column | `false` | Yes | `rejectsRookBlockedAtFirstInterveningSquare` |
| MV98 | (0, 0) → (7, 0) | White pawn at (1, 0), destination empty | Friendly piece on the first intervening square, increasing row | `false` | Yes | `rejectsRookBlockedAtFirstInterveningSquare` |
| MV99 | (7, 0) → (0, 0) | White pawn at (6, 0), destination empty | Friendly piece on the first intervening square, decreasing row | `false` | Yes | `rejectsRookBlockedAtFirstInterveningSquare` |
| MV100 | (0, 0) → (0, 7) | Black pawn at (0, 1), destination empty | Opposing piece on the first intervening square, increasing column | `false` | Yes | `rejectsRookBlockedAtFirstInterveningSquare` |
| MV101 | (0, 7) → (0, 0) | Black pawn at (0, 6), destination empty | Opposing piece on the first intervening square, decreasing column | `false` | Yes | `rejectsRookBlockedAtFirstInterveningSquare` |
| MV102 | (0, 0) → (7, 0) | Black pawn at (1, 0), destination empty | Opposing piece on the first intervening square, increasing row | `false` | Yes | `rejectsRookBlockedAtFirstInterveningSquare` |
| MV103 | (7, 0) → (0, 0) | Black pawn at (6, 0), destination empty | Opposing piece on the first intervening square, decreasing row | `false` | Yes | `rejectsRookBlockedAtFirstInterveningSquare` |
| MV104 | (0, 0) → (0, 7) | White pawn at (0, 3), destination empty | Blocker in the middle of the path, increasing column | `false` | Yes | `rejectsRookBlockedAtMiddleSquare` |
| MV105 | (0, 7) → (0, 0) | Black pawn at (0, 4), destination empty | Blocker in the middle of the path, decreasing column | `false` | Yes | `rejectsRookBlockedAtMiddleSquare` |
| MV106 | (0, 0) → (7, 0) | White pawn at (3, 0), destination empty | Blocker in the middle of the path, increasing row | `false` | Yes | `rejectsRookBlockedAtMiddleSquare` |
| MV107 | (7, 0) → (0, 0) | Black pawn at (4, 0), destination empty | Blocker in the middle of the path, decreasing row | `false` | Yes | `rejectsRookBlockedAtMiddleSquare` |
| MV108 | (0, 0) → (0, 7) | Black pawn at (0, 6), destination empty | Blocker on the last intervening square, increasing column | `false` | Yes | `rejectsRookBlockedAtLastInterveningSquare` |
| MV109 | (0, 7) → (0, 0) | White pawn at (0, 1), destination empty | Blocker on the last intervening square, decreasing column | `false` | Yes | `rejectsRookBlockedAtLastInterveningSquare` |
| MV110 | (0, 0) → (7, 0) | Black pawn at (6, 0), destination empty | Blocker on the last intervening square, increasing row | `false` | Yes | `rejectsRookBlockedAtLastInterveningSquare` |
| MV111 | (7, 0) → (0, 0) | White pawn at (1, 0), destination empty | Blocker on the last intervening square, decreasing row | `false` | Yes | `rejectsRookBlockedAtLastInterveningSquare` |
| MV112 | (0, 0) → (0, 7) | White pawn at (0, 2) and Black pawn at (0, 5), destination empty | Multiple blockers, increasing column | `false` | Yes | `rejectsRookWithMultipleBlockers` |
| MV113 | (0, 7) → (0, 0) | White pawn at (0, 5) and Black pawn at (0, 2), destination empty | Multiple blockers, decreasing column | `false` | Yes | `rejectsRookWithMultipleBlockers` |
| MV114 | (0, 0) → (7, 0) | White pawn at (2, 0) and Black pawn at (5, 0), destination empty | Multiple blockers, increasing row | `false` | Yes | `rejectsRookWithMultipleBlockers` |
| MV115 | (7, 0) → (0, 0) | White pawn at (5, 0) and Black pawn at (2, 0), destination empty | Multiple blockers, decreasing row | `false` | Yes | `rejectsRookWithMultipleBlockers` |

### Rook: occupied squares outside the path

Pieces behind the source, beyond the destination, and beside the path must not affect the result.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV116 | (3, 3) → (3, 6) | White pawn at (3, 2) behind the source, black pawn at (3, 7) beyond the destination, white pawn at (4, 4) and black pawn at (2, 5) beside the path | Occupied squares outside the path, increasing column | `true` | Yes | `acceptsRookWithOccupiedSquaresOutsideIncreasingColumnPath` |
| MV117 | (3, 3) → (3, 1) | White pawn at (3, 4) behind the source, black pawn at (3, 0) beyond the destination, white pawn at (4, 2) and black pawn at (2, 2) beside the path | Occupied squares outside the path, decreasing column | `true` | Yes | `acceptsRookWithOccupiedSquaresOutsideDecreasingColumnPath` |
| MV118 | (3, 3) → (6, 3) | White pawn at (2, 3) behind the source, black pawn at (7, 3) beyond the destination, white pawn at (4, 4) and black pawn at (5, 2) beside the path | Occupied squares outside the path, increasing row | `true` | Yes | `acceptsRookWithOccupiedSquaresOutsideIncreasingRowPath` |
| MV119 | (3, 3) → (1, 3) | White pawn at (4, 3) behind the source, black pawn at (0, 3) beyond the destination, white pawn at (2, 2) and black pawn at (2, 4) beside the path | Occupied squares outside the path, decreasing row | `true` | Yes | `acceptsRookWithOccupiedSquaresOutsideDecreasingRowPath` |

### Rook: destination occupancy

An opposing piece at the destination can be captured but never counts as a path obstruction. A blocker rejects the move regardless of its color.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV120 | (3, 3) → (3, 6) | White rook, destination empty | Empty destination, white rook | `true` | Yes | `acceptsRookToEmptyDestinationForBothColors` |
| MV121 | (3, 3) → (3, 6) | Black rook, destination empty | Empty destination, black rook | `true` | Yes | `acceptsRookToEmptyDestinationForBothColors` |
| MV122 | (3, 3) → (3, 6) | White rook, white pawn at the destination | Friendly destination several squares away | `false` | Yes | `rejectsRookFriendlyDestination` |
| MV123 | (3, 3) → (3, 6) | Black rook, black pawn at the destination | Friendly destination several squares away | `false` | Yes | `rejectsRookFriendlyDestination` |
| MV124 | (3, 3) → (3, 6) | White rook, black pawn at the destination, clear path | Opposing destination several squares away | `true` | Yes | `acceptsRookCapturableDestination` |
| MV125 | (3, 3) → (3, 6) | Black rook, white pawn at the destination, clear path | Opposing destination several squares away | `true` | Yes | `acceptsRookCapturableDestination` |
| MV126 | (3, 3) → (3, 4) | White rook, white pawn at the destination | Adjacent friendly destination | `false` | Yes | `rejectsRookFriendlyDestination` |
| MV127 | (3, 3) → (4, 3) | Black rook, black pawn at the destination | Adjacent friendly destination | `false` | Yes | `rejectsRookFriendlyDestination` |
| MV128 | (3, 3) → (2, 3) | White rook, black pawn at the destination | Adjacent opposing destination | `true` | Yes | `acceptsRookCapturableDestination` |
| MV129 | (3, 3) → (3, 2) | Black rook, white pawn at the destination | Adjacent opposing destination | `true` | Yes | `acceptsRookCapturableDestination` |
| MV130 | (3, 3) → (6, 3) | White rook, black rook at the destination | Opposing destination of a different piece type, increasing row | `true` | Yes | `acceptsRookCapturableDestination` |
| MV131 | (3, 3) → (0, 3) | Black rook, black rook at the destination | Friendly destination of the same piece type, decreasing row | `false` | Yes | `rejectsRookFriendlyDestination` |
| MV132 | (3, 3) → (3, 6) | White rook, black pawn at the destination, white pawn at (3, 4) | Opposing destination, friendly blocker in the path | `false` | Yes | `rejectsRookBlockedOpposingDestination` |
| MV133 | (3, 3) → (3, 6) | White rook, black pawn at the destination, black pawn at (3, 5) | Opposing destination, opposing blocker in the path | `false` | Yes | `rejectsRookBlockedOpposingDestination` |
| MV134 | (3, 3) → (0, 3) | White rook, black pawn at the destination, white pawn at (2, 3) | Opposing destination, friendly blocker, decreasing row | `false` | Yes | `rejectsRookBlockedOpposingDestination` |
| MV135 | (0, 0) → (0, 7) | White rook, black pawn at the destination, squares between empty | Opposing destination at maximum distance is not an obstruction | `true` | Yes | `acceptsRookCapturableDestination` |

### Rook: board preservation

The starting position leaves every rook blocked or facing a friendly piece, and `Board` has no placement method. Accepted moves therefore use the Board stub, and the real board covers the rejected moves. Each test compares all 64 squares with `assertSame`.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV136 | (0, 0) → (3, 0) | Real starting board, black rook at the source, black pawn at (1, 0) | Invalid blocked move on a real board | `false`, all 64 squares retain their original piece references | Yes | `rejectsBlockedRookMoveWithoutChangingBoard` |
| MV137 | (7, 7) → (6, 7) | Real starting board, white rook at the source, white pawn at the destination | Invalid friendly destination on a real board | `false`, all 64 squares retain their original piece references | Yes | `rejectsFriendlyRookMoveWithoutChangingBoard` |
| MV138 | (7, 0) → (0, 0) | Real starting board, white rook at the source, black rook at the destination, white pawn at (6, 0) | Blocked move toward an opposing destination on a real board | `false`, all 64 squares retain their original piece references | Yes | `rejectsBlockedRookMoveWithoutChangingBoard` |
| MV139 | (3, 3) → (3, 6) | White rook, otherwise empty, Board stub | Valid move leaves the board unchanged | `true`, all 64 squares retain their original piece references | Yes | `acceptsRookMoveWithoutChangingBoard` |
| MV140 | (3, 3) → (3, 6) | White rook, black pawn at the destination, Board stub | Accepted capture destination leaves the board unchanged | `true`, all 64 squares retain their original piece references | Yes | `acceptsRookCaptureWithoutChangingBoard` |

### Regression

MV01–MV41 and their tests stay unchanged. The knight cases above them keep running against the new dispatch. The first case below revises MV36 for the new specification. Its current row stays as written until the RED commit that changes the test, and its rook coverage moves to the rook sections above.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV141 | (3, 3) → (5, 4) | Pawn at the source | Revised MV36 for rook support and narrowed for bishop and queen support. MV164 covers bishop rejection on this displacement and MV219 covers queen rejection. King rejection on this displacement is covered by MV261 | `false` for each type | Superseded | `rejectsUnsupportedPieceTypes` |
| MV142 | (3, 3) → (3, 6) | Pawn at the source, clear path and empty destination | Unsupported pieces must not inherit rook geometry. MV161 covers bishop rejection on this displacement and MV203–MV208 cover queen straight and diagonal geometry. King rejection on this displacement is covered by MV262 | `false` for each type | Superseded | `rejectsUnsupportedPiecesOnRookGeometry` |
| MV143 | (3, 3) → (5, 4) | White knight with all eight neighbouring squares occupied | Knight still jumps over occupied squares | `true` | Yes | `acceptsKnightSurroundedByPieces` |
| MV144 | `(3, 3) → (3, 6)` and `(3, 3) → (6, 3)` | White knight, clear paths, destinations empty | Knight must not use rook geometry | `false` for both | Yes | `rejectsKnightStraightLineMoves` |

## Bishop movement

These cases extend `MovementValidator.isValidMovement` to basic bishop
movement. Each valid displacement has equal, nonzero absolute row and column
distances. The board limits the distance to 1–7. Validate geometry before
checking the intervening squares, then apply the existing destination color
rule. Validation reads the board and leaves every square unchanged. The
scope excludes move execution, turn order, and king safety. Null-board
behavior remains unspecified.

Unless stated otherwise, use a white bishop at the source, a `BoardStub`,
and empty squares everywhere else. Listed blockers and destination pieces
are pawns unless specified. The stub overrides lookup and rejects setup calls.
Its inherited construction still allocates the real Board's unused backing
array, and fixtures use real `Piece` instances. Coordinate order is
`(row, col)`. Method names refer to the planned `BishopMovementTest` except
where another test class is named. `Yes` marks a case whose automated test is implemented and passing.

### Bishop diagonal geometry

A one-square move has no intervening squares, a two-square move has exactly
one, and a seven-square move has six. The clear-path cases cover all four
sign combinations both near the source and across the board. Intermediate
distances include the value just below the maximum.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV145 | (3, 3) → (4, 4) | White bishop, clear | Distance 1, row +, column + | `true` | Yes | `acceptsAdjacentBishopMoves` |
| MV146 | (3, 3) → (4, 2) | White bishop, clear | Distance 1, row +, column − | `true` | Yes | `acceptsAdjacentBishopMoves` |
| MV147 | (3, 3) → (2, 4) | Black bishop, clear | Distance 1, row −, column + | `true` | Yes | `acceptsAdjacentBishopMoves` |
| MV148 | (3, 3) → (2, 2) | Black bishop, clear | Distance 1, row −, column − | `true` | Yes | `acceptsAdjacentBishopMoves` |
| MV149 | (1, 1) → (3, 3) | White bishop, clear | Distance 2, exactly one empty intervening square | `true` | Yes | `acceptsIntermediateBishopMoves` |
| MV150 | (1, 6) → (4, 3) | Black bishop, clear | Distance 3, two empty intervening squares | `true` | Yes | `acceptsIntermediateBishopMoves` |
| MV151 | (6, 1) → (2, 5) | White bishop, clear | Distance 4, row −, column + | `true` | Yes | `acceptsIntermediateBishopMoves` |
| MV152 | (6, 6) → (1, 1) | Black bishop, clear | Distance 5, row −, column − | `true` | Yes | `acceptsIntermediateBishopMoves` |
| MV153 | (0, 1) → (6, 7) | White bishop, clear | Distance 6 between edges | `true` | Yes | `acceptsIntermediateBishopMoves` |
| MV154 | (0, 0) → (7, 7) | White bishop, clear | Distance 7, row +, column + | `true` | Yes | `acceptsFullBoardBishopMoves` |
| MV155 | (0, 7) → (7, 0) | Black bishop, clear | Distance 7, row +, column − | `true` | Yes | `acceptsFullBoardBishopMoves` |
| MV156 | (7, 0) → (0, 7) | White bishop, clear | Distance 7, row −, column + | `true` | Yes | `acceptsFullBoardBishopMoves` |
| MV157 | (7, 7) → (0, 0) | Black bishop, clear | Distance 7, row −, column − | `true` | Yes | `acceptsFullBoardBishopMoves` |

Invalid geometry stays within board bounds. In the same-square case the
bishop itself occupies the destination. The geometry check must reject zero
before path traversal even though the shared occupancy rule would also reject
that destination.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV158 | (3, 3) → (3, 3) | White bishop on both endpoints, which are the same square | (0, 0), zero distance | `false` | Yes | `rejectsInvalidBishopDisplacement` |
| MV159 | (3, 3) → (3, 4) | Empty destination | (0, 1), one square horizontally | `false` | Yes | `rejectsInvalidBishopDisplacement` |
| MV160 | (3, 3) → (4, 3) | Empty destination | (1, 0), one square vertically | `false` | Yes | `rejectsInvalidBishopDisplacement` |
| MV161 | (3, 3) → (3, 6) | Empty destination | (0, 3), horizontal at distance 3 | `false` | Yes | `rejectsInvalidBishopDisplacement` |
| MV162 | (3, 3) → (6, 3) | Empty destination | (3, 0), vertical at distance 3 | `false` | Yes | `rejectsInvalidBishopDisplacement` |
| MV163 | (3, 3) → (4, 5) | Empty destination | (1, 2), knight shape, row one below column | `false` | Yes | `rejectsInvalidBishopDisplacement` |
| MV164 | (3, 3) → (5, 4) | Empty destination | (2, 1), knight shape, column one below row | `false` | Yes | `rejectsInvalidBishopDisplacement` |
| MV165 | (3, 3) → (5, 6) | Empty destination | (2, 3), column one above row | `false` | Yes | `rejectsInvalidBishopDisplacement` |
| MV166 | (3, 3) → (6, 5) | Empty destination | (3, 2), row one above column | `false` | Yes | `rejectsInvalidBishopDisplacement` |

### Bishop endpoints and shared guards

MV01–MV16 and MV80–MV87 cover the shared per-axis bounds. MV32 covers
the shared empty-source guard. Bishop-specific endpoint cases use otherwise
diagonal displacements. The valid geometry cases exercise 0, 1, 6, and 7
at the edges or beside them. The stub throws on any invalid lookup.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV167 | (-1, 2) → (0, 3) | Empty strict stub, invalid source cannot hold a bishop | Source row −1, adjacent diagonal into board | `false` without out-of-range lookup | Yes | `rejectsOutOfBoundsBishopSource` |
| MV168 | (6, 8) → (5, 7) | Empty strict stub, invalid source cannot hold a bishop | Source column 8, adjacent diagonal into board | `false` without out-of-range lookup | Yes | `rejectsOutOfBoundsBishopSource` |
| MV169 | (1, 2) → (-1, 0) | White bishop | Destination row −1, otherwise distance 2 | `false` without out-of-range lookup | Yes | `rejectsOutOfBoundsBishopDestination` |
| MV170 | (6, 6) → (8, 8) | Black bishop | Destination row and column 8, otherwise distance 2 | `false` without out-of-range lookup | Yes | `rejectsOutOfBoundsBishopDestination` |
| MV171 | (3, 1) → (1, -1) | White bishop | Destination column −1, otherwise distance 2 | `false` without out-of-range lookup | Yes | `rejectsOutOfBoundsBishopDestination` |
| MV172 | (3, 3) → (4, 4) | Empty source and destination | Empty source on an otherwise valid diagonal | `false` | Yes | `rejectsEmptyBishopSource` |

### Bishop diagonal path obstruction

Blockers of either color prevent traversal. The first, middle, and last
intervening-square cases and their clear-path counterparts distinguish
endpoint inclusion, skipped squares, and wrong steps along either axis.
Occupied squares beside the path, behind the source, and beyond the
destination leave a valid diagonal clear.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV173 | (1, 1) → (3, 3) | White blocker at (2, 2), empty destination | Only intervening square, row +, column + | `false` | Yes | `rejectsBishopWithSingleBlocker` |
| MV174 | (1, 6) → (4, 3) | Black blocker at (2, 5), empty destination | Opposing blocker first, row +, column − | `false` | Yes | `rejectsBishopWithSingleBlocker` |
| MV175 | (6, 1) → (3, 4) | White blocker at (5, 2), empty destination | Friendly blocker first, row −, column + | `false` | Yes | `rejectsBishopWithSingleBlocker` |
| MV176 | (6, 6) → (3, 3) | Black blocker at (4, 4), empty destination | Opposing blocker last, row −, column − | `false` | Yes | `rejectsBishopWithSingleBlocker` |
| MV177 | (0, 0) → (7, 7) | Black blocker at (1, 1), empty destination | Maximum distance, first of six intervening squares | `false` | Yes | `rejectsBishopWithSingleBlocker` |
| MV178 | (0, 7) → (7, 0) | White blocker at (3, 4), empty destination | Maximum distance, middle blocker | `false` | Yes | `rejectsBishopWithSingleBlocker` |
| MV179 | (7, 0) → (0, 7) | Black blocker at (1, 6), empty destination | Maximum distance, last blocker before the corner | `false` | Yes | `rejectsBishopWithSingleBlocker` |
| MV180 | (7, 7) → (0, 0) | White blocker at (5, 5), black blocker at (2, 2), empty destination | Multiple blockers on a maximum reverse diagonal | `false` | Yes | `rejectsBishopWithMultipleBlockers` |
| MV181 | (1, 1) → (4, 4) | White pawn at (0, 0), black pawn at (5, 5), black pawn at (2, 3), empty destination | Behind source, beyond destination, and off diagonal | `true` | Yes | `acceptsBishopWithPiecesOutsidePath` |
| MV182 | (5, 2) → (2, 5) | Black bishop, white pawns at (4, 2) and (5, 3), empty destination | Probes incorrect row-only and column-only steps | `true` | Yes | `acceptsBishopWithPiecesBesideBothAxes` |

### Bishop destinations and board preservation

The opposing destination is excluded from the path scan. When an intervening
piece blocks the path, the destination remains unreachable regardless of color.
For the preservation assertions, snapshot all 64 piece references before the
call and compare them with `assertSame` afterward for both the stub and the
real Board scenarios.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV183 | (1, 1) → (4, 4) | White bishop, clear path and empty destination | Accepted non-adjacent move | `true`, all references unchanged | Yes | `acceptsBishopMoveWithoutChangingBoard` |
| MV184 | (3, 3) → (4, 4) | White bishop, white pawn at destination | Adjacent friendly destination | `false`, all references unchanged | Yes | `rejectsBishopFriendlyDestination` |
| MV185 | (5, 5) → (2, 2) | Black bishop, black pawn at destination, clear path | Distant friendly destination | `false`, all references unchanged | Yes | `rejectsBishopFriendlyDestination` |
| MV186 | (3, 3) → (4, 2) | White bishop, black pawn at destination | Adjacent opposing destination, no intervening squares | `true`, all references unchanged | Yes | `acceptsBishopOpposingDestination` |
| MV187 | (7, 0) → (0, 7) | Black bishop, white pawn at destination, clear path | Opposing destination at maximum distance | `true`, all references unchanged | Yes | `acceptsBishopOpposingDestination` |
| MV188 | (1, 1) → (4, 4) | White blocker at (2, 2), black pawn at destination | Opposing destination behind a friendly blocker | `false`, all references unchanged | Yes | `rejectsBishopBlockedOpposingDestination` |
| MV189 | (6, 6) → (3, 3) | Black bishop, white blocker at (4, 4), white pawn at destination | Opposing destination behind an opposing blocker | `false`, all references unchanged | Yes | `rejectsBishopBlockedOpposingDestination` |
| MV190 | (5, 5) → (2, 2) | Black bishop, clear path and empty destination | Accepted non-adjacent move, black bishop | `true`, all references unchanged | Yes | `acceptsBishopMoveWithoutChangingBoard` |
| MV191 | (0, 2) → (2, 4) | Real starting board, black pawn blocks (1, 3) | Starting black bishop, one intervening blocker | `false`, all references unchanged | Yes | `MovementValidatorIntegrationTest.rejectsBlockedBishopMoveWithoutChangingBoard` |
| MV192 | (0, 2) → (1, 3) | Real starting board, black pawn at destination | Starting black bishop, adjacent friendly destination | `false`, all references unchanged | Yes | `MovementValidatorIntegrationTest.rejectsFriendlyBishopMoveWithoutChangingBoard` |
| MV193 | (7, 2) → (5, 4) | Real starting board, white pawn blocks (6, 3) | Starting white bishop, reverse diagonal blocked | `false`, all references unchanged | Yes | `MovementValidatorIntegrationTest.rejectsBlockedBishopMoveWithoutChangingBoard` |

The standard setup leaves bishops blocked or facing friendly pieces, and the
current Board API supplies only standard setup and lookup. Successful
diagonals and opposing destinations therefore use the stub. The real-board
tests cover the movement-validator collaboration for the starting position.

### Bishop dispatch and regression

Preserve the history and identifiers of MV36, MV141, and MV142. When the tests
change, narrow the unsupported-source partition in
`MovementValidatorTest.rejectsUnsupportedPieceTypes` and
`rejectsUnsupportedPiecesOnRookGeometry` to PAWN, QUEEN, and KING, and update
those BVA mappings. Bishop rejection on those same displacements is covered
by MV164 and MV161 under invalid geometry. Continue to run the existing knight
jump tests (MV35, MV143), rook straight and blocked path tests (MV42–MV67,
MV88–MV115), rook diagonal rejections (MV69–MV72, MV79), and existing destination
tests (MV33–MV34, MV40–MV41, MV120–MV135).

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV194 | (3, 3) → (5, 5) | White PAWN at source, clear diagonal and empty destination | Unsupported pieces cannot inherit bishop geometry. Queen diagonal support is covered by MV199–MV202 and MV204. King rejection on this displacement is covered by MV259 | `false` for each type | Superseded | `MovementValidatorTest.rejectsUnsupportedPiecesOnBishopGeometry` |

### Proposed TDD increments

1. Add the adjacent diagonal cases MV145–MV148 and revise the unsupported
   partitions when adding the tests. The existing dispatch should reject these
   bishops. After observing assertion failures, add nonzero diagonal geometry
   to the bishop dispatch.
2. Verify MV149–MV172 and MV194 against the existing guards and the new
   geometry. Record any tests that already pass as coverage additions. The
   explicit nonzero geometry check remains required before path traversal.
3. Use MV173–MV180 and MV188–MV189 to drive the path check for bishops. The
   existing `isPathClear` uses independent signed row and column steps, starts
   one step after the source, and stops at the destination. It already
   supports nonzero diagonals. Extend its call site to include bishops while
   keeping knights outside the path check.
4. Verify outside-path occupancy, both colors, destination occupancy, and
   board preservation with MV181–MV187 and MV190–MV193. Run the knight and rook
   regression tests and all quality gates. Record tests that pass on
   introduction as coverage additions.

## Queen movement

These cases extend `MovementValidator.isValidMovement` to basic queen
movement. A queen uses the existing nonzero rook or bishop displacement
rules and the shared path traversal. Only squares between the endpoints
are checked for blockers. The shared destination check permits an empty
square or an opposing piece. Validation leaves the board unchanged.
Null-board behavior remains unspecified. Move execution, turn management,
and king safety are outside this contract.

Coordinates are `(row, col)`. Except where specified, the source holds a
white queen and all other squares are empty. Tests use the existing
`BoardStub` and real `Piece` objects. Stub lookup reads fixture squares,
stub setup fails if invoked, and inherited Board construction still
allocates its unused backing array. Listed blockers and destination pieces
are pawns unless stated otherwise. Unqualified planned methods belong to
`QueenMovementTest`. `Yes` means the mapped test passes, and `No` means the case is pending verification.

### Queen geometry

Adjacent cases exercise all eight directions with no intervening squares.
The distance-two cases exercise exactly one intervening square on each path
type. Distances three through six sample longer paths, and distance seven
checks the full extent of the board in every direction.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV195 | (3, 3) → (4, 3) | White queen, clear | Distance 1, row + | `true` | Yes | `acceptsAdjacentQueenMoves` |
| MV196 | (3, 3) → (2, 3) | Black queen, clear | Distance 1, row − | `true` | Yes | `acceptsAdjacentQueenMoves` |
| MV197 | (3, 3) → (3, 4) | White queen, clear | Distance 1, column + | `true` | Yes | `acceptsAdjacentQueenMoves` |
| MV198 | (3, 3) → (3, 2) | Black queen, clear | Distance 1, column − | `true` | Yes | `acceptsAdjacentQueenMoves` |
| MV199 | (3, 3) → (4, 4) | White queen, clear | Distance 1, row +, column + | `true` | Yes | `acceptsAdjacentQueenMoves` |
| MV200 | (3, 3) → (4, 2) | Black queen, clear | Distance 1, row +, column − | `true` | Yes | `acceptsAdjacentQueenMoves` |
| MV201 | (3, 3) → (2, 4) | White queen, clear | Distance 1, row −, column + | `true` | Yes | `acceptsAdjacentQueenMoves` |
| MV202 | (3, 3) → (2, 2) | Black queen, clear | Distance 1, row −, column − | `true` | Yes | `acceptsAdjacentQueenMoves` |
| MV203 | (1, 1) → (1, 3) | White queen, clear | Distance 2, exactly one horizontal intervening square | `true` | Yes | `acceptsIntermediateQueenMoves` |
| MV204 | (1, 1) → (3, 3) | Black queen, clear | Distance 2, exactly one diagonal intervening square | `true` | Yes | `acceptsIntermediateQueenMoves` |
| MV205 | (3, 4) → (0, 4) | White queen, clear | Distance 3 vertically to an edge | `true` | Yes | `acceptsIntermediateQueenMoves` |
| MV206 | (5, 1) → (1, 5) | Black queen, clear | Distance 4 on an interior diagonal | `true` | Yes | `acceptsIntermediateQueenMoves` |
| MV207 | (2, 6) → (2, 1) | White queen, clear | Distance 5 horizontally | `true` | Yes | `acceptsIntermediateQueenMoves` |
| MV208 | (0, 1) → (6, 7) | Black queen, clear | Distance 6 between edges | `true` | Yes | `acceptsIntermediateQueenMoves` |
| MV209 | (0, 3) → (7, 3) | White queen, clear | Distance 7, row + | `true` | Yes | `acceptsFullBoardQueenMoves` |
| MV210 | (7, 3) → (0, 3) | Black queen, clear | Distance 7, row − | `true` | Yes | `acceptsFullBoardQueenMoves` |
| MV211 | (3, 0) → (3, 7) | White queen, clear | Distance 7, column + | `true` | Yes | `acceptsFullBoardQueenMoves` |
| MV212 | (3, 7) → (3, 0) | Black queen, clear | Distance 7, column − | `true` | Yes | `acceptsFullBoardQueenMoves` |
| MV213 | (0, 0) → (7, 7) | White queen, clear | Distance 7, row +, column + | `true` | Yes | `acceptsFullBoardQueenMoves` |
| MV214 | (0, 7) → (7, 0) | Black queen, clear | Distance 7, row +, column − | `true` | Yes | `acceptsFullBoardQueenMoves` |
| MV215 | (7, 0) → (0, 7) | White queen, clear | Distance 7, row −, column + | `true` | Yes | `acceptsFullBoardQueenMoves` |
| MV216 | (7, 7) → (0, 0) | Black queen, clear | Distance 7, row −, column − | `true` | Yes | `acceptsFullBoardQueenMoves` |

All invalid geometry cases below use in-range endpoints. The shared
destination color check would also reject a same-square move, so geometry
itself must exclude zero before traversal.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV217 | (3, 3) → (3, 3) | White queen occupies the single endpoint square | Zero displacement | `false` | Yes | `rejectsInvalidQueenDisplacement` |
| MV218 | (3, 3) → (4, 5) | Empty destination | Knight shape (1, 2) | `false` | Yes | `rejectsInvalidQueenDisplacement` |
| MV219 | (3, 3) → (5, 4) | Empty destination | Knight shape (2, 1) | `false` | Yes | `rejectsInvalidQueenDisplacement` |
| MV220 | (3, 3) → (5, 6) | Empty destination | Unequal displacement (2, 3) | `false` | Yes | `rejectsInvalidQueenDisplacement` |
| MV221 | (3, 3) → (6, 5) | Empty destination | Unequal displacement (3, 2) | `false` | Yes | `rejectsInvalidQueenDisplacement` |

### Queen endpoints and shared guards

MV01–MV16 and MV80–MV87 cover per-axis bounds. MV32 and MV172 cover the
shared empty-source guard. The queen cases exercise both straight and
diagonal geometry with invalid endpoints. The fixture throws on an
out-of-range lookup. Valid endpoints at 0, 1, 6, and 7 appear in the clear
geometry cases.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV222 | (-1, 3) → (1, 3) | Empty stub, invalid source cannot hold a queen | Source row −1 on a straight move | `false` without invalid lookup | Yes | `rejectsOutOfBoundsQueenSource` |
| MV223 | (6, 8) → (5, 7) | Empty stub, invalid source cannot hold a queen | Source column 8 on a diagonal move | `false` without invalid lookup | Yes | `rejectsOutOfBoundsQueenSource` |
| MV224 | (3, 1) → (3, -1) | White queen | Destination column −1 on a straight move | `false` without invalid lookup | Yes | `rejectsOutOfBoundsQueenDestination` |
| MV225 | (6, 5) → (8, 7) | Black queen | Destination row 8 on a diagonal move | `false` without invalid lookup | Yes | `rejectsOutOfBoundsQueenDestination` |
| MV226 | (3, 3) → (4, 4) | Empty source and destination | Empty source on otherwise valid geometry | `false` | Yes | `rejectsEmptyQueenSource` |

### Queen obstruction

Exercise every direction without repeating each distance for every blocker
position. Both blocker colors stop traversal. The clear-path counterparts
cover correct initialization and termination, and the cases with off-path
pieces check that only the traversed squares influence obstruction.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV227 | (1, 3) → (3, 3) | White blocker at (2, 3), empty destination | Row +, sole intervening square, friendly | `false` | Yes | `rejectsQueenWithSingleBlocker` |
| MV228 | (7, 3) → (0, 3) | Black blocker at (6, 3), empty destination | Row −, maximum distance, opposing first blocker | `false` | Yes | `rejectsQueenWithSingleBlocker` |
| MV229 | (3, 0) → (3, 7) | Black blocker at (3, 3), empty destination | Column +, middle blocker on a maximum path | `false` | Yes | `rejectsQueenWithSingleBlocker` |
| MV230 | (3, 6) → (3, 2) | White blocker at (3, 3), black pawn at destination | Column −, last blocker before opposing destination | `false` | Yes | `rejectsQueenBlockedOpposingDestination` |
| MV231 | (1, 1) → (3, 3) | Black queen, white blocker at (2, 2), empty destination | Row +, column +, sole intervening square, opposing | `false` | Yes | `rejectsQueenWithSingleBlocker` |
| MV232 | (0, 7) → (7, 0) | White blocker at (1, 6) and black blocker at (4, 3), empty destination | Row +, column −, multiple blockers on maximum diagonal | `false` | Yes | `rejectsQueenWithMultipleBlockers` |
| MV233 | (6, 1) → (3, 4) | Black queen, white blocker at (4, 3), white pawn at destination | Row −, column +, last blocker and destination both opposing | `false` | Yes | `rejectsQueenBlockedOpposingDestination` |
| MV234 | (7, 7) → (0, 0) | White blocker at (4, 4), empty destination | Row −, column −, middle blocker on maximum diagonal | `false` | Yes | `rejectsQueenWithSingleBlocker` |
| MV235 | (3, 2) → (3, 5) | White pawn at (3, 1), black pawn at (3, 6), white pawn at (2, 4), empty destination | Occupied squares behind, beyond, and beside a straight path | `true` | Yes | `acceptsQueenWithPiecesOutsideStraightPath` |
| MV236 | (5, 2) → (2, 5) | Black queen, white pawns at (4, 2) and (5, 3), empty destination | Occupancy along either single axis beside the diagonal | `true` | Yes | `acceptsQueenWithPiecesOutsideDiagonalPath` |

### Queen destinations and board preservation

Compare every square's original piece reference with `assertSame` after
validation. Accepted opposing destinations leave the opposing piece in
place. The standard board blocks queens with friendly pieces, and the
current Board API provides only standard setup and lookup. Use the stub for
successful custom positions and the real standard board for rejected moves.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV237 | (3, 2) → (3, 5) | White queen, clear, empty destination | White queen to empty square on straight path | `true`, all references unchanged | Yes | `acceptsQueenMoveWithoutChangingBoard` |
| MV238 | (5, 2) → (2, 5) | Black queen, clear, empty destination | Black queen to empty square on diagonal path | `true`, all references unchanged | Yes | `acceptsQueenMoveWithoutChangingBoard` |
| MV239 | (3, 3) → (3, 4) | White queen, white pawn at destination | Adjacent friendly destination | `false`, all references unchanged | Yes | `rejectsQueenFriendlyDestination` |
| MV240 | (5, 5) → (2, 2) | Black queen, black pawn at destination, clear path | Distant friendly destination | `false`, all references unchanged | Yes | `rejectsQueenFriendlyDestination` |
| MV241 | (3, 3) → (4, 4) | White queen, black pawn at destination | Adjacent opposing destination with no intervening squares | `true`, all references unchanged | Yes | `acceptsQueenOpposingDestination` |
| MV242 | (7, 0) → (0, 0) | Black queen, white pawn at destination, clear path | Opposing destination on a maximum straight path | `true`, all references unchanged | Yes | `acceptsQueenOpposingDestination` |
| MV243 | (0, 3) → (2, 3) | Standard board, black queen, black pawn at (1, 3) | Starting queen blocked on a straight path | `false`, all references unchanged | Yes | `MovementValidatorIntegrationTest.rejectsBlockedQueenMoveWithoutChangingBoard` |
| MV244 | (7, 3) → (5, 5) | Standard board, white queen, white pawn at (6, 4) | Starting queen blocked on a diagonal path | `false`, all references unchanged | Yes | `MovementValidatorIntegrationTest.rejectsBlockedQueenMoveWithoutChangingBoard` |
| MV245 | (0, 3) → (0, 4) | Standard board, black queen and friendly king at destination | Adjacent friendly destination on standard board | `false`, all references unchanged | Yes | `MovementValidatorIntegrationTest.rejectsFriendlyQueenMoveWithoutChangingBoard` |

### Queen dispatch and regression

Retain MV36, MV141, MV142, and MV194 and their historical purpose. When the
queen tests are added, narrow their unsupported-source test inputs to PAWN
and KING and update the mappings. MV207 and MV208 cover accepted queen
movement in the straight and diagonal partitions. MV219 covers rejection
of the same knight-shaped displacement used in MV36 and MV141. Run the
existing knight jump regressions (MV35, MV143), rook path regressions
(MV88–MV119), and bishop geometry and obstruction regressions (MV145–MV166,
MV173–MV189).

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV246 | (3, 3) → (3, 6) | White pawn at source, clear path and empty destination | Unsupported pieces on clear queen straight geometry. King rejection on this displacement is covered by MV262 | `false` for each type | Superseded | `MovementValidatorTest.rejectsUnsupportedPiecesOnRookGeometry` |
| MV247 | (3, 3) → (5, 5) | White pawn at source, clear path and empty destination | Unsupported pieces on clear queen diagonal geometry. King rejection on this displacement is covered by MV259 | `false` for each type | Superseded | `MovementValidatorTest.rejectsUnsupportedPiecesOnBishopGeometry` |

### Proposed queen TDD increments

1. Run MV217–MV221 before changing dispatch and record any immediate passes
   as added coverage. Add MV195–MV202 and revise the existing unsupported
   inputs in the dispatch RED increment. Observe the assertions for valid
   adjacent moves failing before adding queen dispatch. Use the existing
   rook or bishop geometry checks for GREEN. Re-run the recorded geometry
   cases and the regression suite.
2. Add MV227–MV234 before enabling path checks for queens. Observe blocked
   moves being accepted in RED, then include queens in the existing path
   guard for GREEN. Independent signed steps already support both path
   types. Re-run the existing knight, rook, and bishop path cases.
3. Add the remaining distances, endpoint, off-path, occupancy, preservation,
   integration, and unsupported regression mappings. Record immediate
   passes as coverage additions. The Java 11 clean build and PIT run must
   preserve the existing five quality gates.

## King movement

These cases extend `MovementValidator.isValidMovement` to basic king
movement. A valid displacement has absolute row and column distances of at
most one, with at least one of them equal to one. The common bounds,
empty-source, and destination color checks apply. A one-square move has no
intervening squares, so the king stays outside the path-traversal guard.
Validation leaves the board unchanged. Checking for attacked squares and
king safety belongs in a separate layer. Castling, checkmate, move
execution, and turn management are outside this contract. Null-board
behavior remains unspecified.

Coordinates are `(row, col)`. Except where specified, the source holds a
white king and the rest of the board is empty. Tests use the existing
`BoardStub` and real `Piece` instances. Stub lookup reads fixture squares,
stub setup fails if invoked, and inherited Board construction still
allocates its unused backing array. Unqualified methods belong to the
planned `KingMovementTest`. `Yes` means the mapped test passes and `No` means it is pending verification.

### King geometry

The valid directions exercise all signed combinations of the one-square
boundary with at least one axis changing. The invalid cases keep both
endpoints in bounds and each distinct destination empty so bounds and
occupancy cannot mask invalid geometry. The source is also the destination
for zero displacement, so the geometry check must reject zero even though
the destination color check would also reject it.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV248 | (3, 3) → (4, 3) | White king, empty destination | Row +, absolute displacement (1, 0) | `true` | Yes | `acceptsAdjacentKingMoves` |
| MV249 | (3, 3) → (2, 3) | Black king, empty destination | Row −, absolute displacement (1, 0) | `true` | Yes | `acceptsAdjacentKingMoves` |
| MV250 | (3, 3) → (3, 4) | White king, empty destination | Column +, absolute displacement (0, 1) | `true` | Yes | `acceptsAdjacentKingMoves` |
| MV251 | (3, 3) → (3, 2) | Black king, empty destination | Column −, absolute displacement (0, 1) | `true` | Yes | `acceptsAdjacentKingMoves` |
| MV252 | (3, 3) → (4, 4) | White king, empty destination | Row +, column + | `true` | Yes | `acceptsAdjacentKingMoves` |
| MV253 | (3, 3) → (4, 2) | Black king, empty destination | Row +, column − | `true` | Yes | `acceptsAdjacentKingMoves` |
| MV254 | (3, 3) → (2, 4) | White king, empty destination | Row −, column + | `true` | Yes | `acceptsAdjacentKingMoves` |
| MV255 | (3, 3) → (2, 2) | Black king, empty destination | Row −, column − | `true` | Yes | `acceptsAdjacentKingMoves` |
| MV256 | (3, 3) → (3, 3) | White king occupies the single endpoint square | (0, 0), zero displacement | `false` | Yes | `rejectsInvalidKingDisplacement` |
| MV257 | (3, 3) → (3, 5) | White king, empty destination | (0, 2), just above the horizontal limit | `false` | Yes | `rejectsInvalidKingDisplacement` |
| MV258 | (3, 3) → (5, 3) | White king, empty destination | (2, 0), just above the vertical limit | `false` | Yes | `rejectsInvalidKingDisplacement` |
| MV259 | (3, 3) → (5, 5) | White king, empty destination | (2, 2), just above the diagonal limit | `false` | Yes | `rejectsInvalidKingDisplacement` |
| MV260 | (3, 3) → (4, 5) | White king, empty destination | (1, 2), knight-shaped, column outside limit | `false` | Yes | `rejectsInvalidKingDisplacement` |
| MV261 | (3, 3) → (5, 4) | White king, empty destination | (2, 1), knight-shaped, row outside limit | `false` | Yes | `rejectsInvalidKingDisplacement` |
| MV262 | (3, 3) → (3, 6) | White king, empty destination | (0, 3), longer horizontal displacement | `false` | Yes | `rejectsInvalidKingDisplacement` |
| MV263 | (3, 3) → (6, 3) | White king, empty destination | (3, 0), longer vertical displacement | `false` | Yes | `rejectsInvalidKingDisplacement` |
| MV264 | (3, 3) → (6, 6) | White king, empty destination | (3, 3), longer diagonal displacement | `false` | Yes | `rejectsInvalidKingDisplacement` |
| MV265 | (3, 3) → (5, 6) | White king, empty destination | (2, 3), unequal long displacement | `false` | Yes | `rejectsInvalidKingDisplacement` |

### King endpoints and shared guards

MV01–MV16 and MV80–MV87 cover bounds on each axis. MV32, MV172, and
MV226 cover the shared empty-source guard. These king cases exercise valid
inward movement from corners and edges, plus otherwise valid one-square
geometry with invalid endpoints. The stub throws on out-of-range lookup.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV266 | (0, 0) → (0, 1) | White king, empty destination | Corner along the top edge | `true` | Yes | `acceptsKingEdgeAndCornerMoves` |
| MV267 | (0, 7) → (1, 6) | Black king, empty destination | Inward diagonal from upper-right corner | `true` | Yes | `acceptsKingEdgeAndCornerMoves` |
| MV268 | (7, 0) → (6, 0) | White king, empty destination | Corner along the left edge | `true` | Yes | `acceptsKingEdgeAndCornerMoves` |
| MV269 | (7, 7) → (6, 6) | Black king, empty destination | Inward diagonal from lower-right corner | `true` | Yes | `acceptsKingEdgeAndCornerMoves` |
| MV270 | (0, 3) → (1, 3) | Black king, empty destination | Inward from a non-corner top-edge square | `true` | Yes | `acceptsKingEdgeAndCornerMoves` |
| MV271 | (6, 4) → (7, 4) | White king, empty destination | Onto a non-corner bottom-edge square | `true` | Yes | `acceptsKingEdgeAndCornerMoves` |
| MV272 | (-1, 3) → (0, 3) | Empty stub, invalid source cannot hold a king | Source row −1 on an adjacent straight move | `false` without invalid lookup | Yes | `rejectsOutOfBoundsKingSource` |
| MV273 | (6, 8) → (5, 7) | Empty stub, invalid source cannot hold a king | Source column 8 on an adjacent diagonal move | `false` without invalid lookup | Yes | `rejectsOutOfBoundsKingSource` |
| MV274 | (0, 3) → (-1, 3) | Black king on the top edge | Destination row −1 on an adjacent straight move | `false` without invalid lookup | Yes | `rejectsOutOfBoundsKingDestination` |
| MV275 | (6, 7) → (7, 8) | White king on the right edge | Destination column 8 on an adjacent diagonal move | `false` without invalid lookup | Yes | `rejectsOutOfBoundsKingDestination` |
| MV276 | (3, 3) → (4, 4) | Empty source and destination | Empty source on otherwise valid geometry | `false` | Yes | `rejectsEmptyKingSource` |

### King destinations and board preservation

The common occupancy rule permits empty and opposing destinations. For
these cases, snapshot all 64 original piece references before validation
and compare every square with `assertSame` afterward. Accepted opposing
destinations retain the opposing piece. Real-board tests start with normal
setup. Preparatory `Board.movePiece` calls arrange fixtures before the
snapshot and before invoking the validator.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV277 | (3, 3) → (4, 3) | White king, empty destination | White king to empty straight destination | `true`, all references unchanged | Yes | `acceptsKingMoveWithoutChangingBoard` |
| MV278 | (3, 3) → (2, 2) | Black king, empty destination | Black king to empty diagonal destination | `true`, all references unchanged | Yes | `acceptsKingMoveWithoutChangingBoard` |
| MV279 | (3, 3) → (3, 4) | White king, white pawn at destination | Friendly destination, white king | `false`, all references unchanged | Yes | `rejectsKingFriendlyDestination` |
| MV280 | (3, 3) → (4, 2) | Black king, black pawn at destination | Friendly destination, black king | `false`, all references unchanged | Yes | `rejectsKingFriendlyDestination` |
| MV281 | (3, 3) → (4, 4) | White king, black pawn at destination | Opposing destination, white king | `true`, all references unchanged | Yes | `acceptsKingOpposingDestination` |
| MV282 | (3, 3) → (2, 3) | Black king, white pawn at destination | Opposing destination, black king | `true`, all references unchanged | Yes | `acceptsKingOpposingDestination` |
| MV283 | (0, 4) → (1, 4) | Standard board, black king and black pawn | Starting black king faces a friendly pawn | `false`, all references unchanged | Yes | `MovementValidatorIntegrationTest.rejectsFriendlyKingMoveWithoutChangingBoard` |
| MV284 | (7, 4) → (6, 4) | Standard board, white king and white pawn | Starting white king faces a friendly pawn | `false`, all references unchanged | Yes | `MovementValidatorIntegrationTest.rejectsFriendlyKingMoveWithoutChangingBoard` |
| MV285 | (0, 4) → (1, 4) | Standard board after moving black pawn (1, 4) → (2, 4) | Real board with an empty adjacent destination | `true`, all references unchanged | Yes | `MovementValidatorIntegrationTest.acceptsKingMoveWithoutChangingBoard` |
| MV286 | (0, 4) → (1, 5) | Standard board after moving black pawn (1, 5) → (2, 5), then white pawn (6, 5) → (1, 5) | Real board with an adjacent opposing destination | `true`, all references unchanged | Yes | `MovementValidatorIntegrationTest.acceptsKingOpposingDestinationWithoutChangingBoard` |

### King dispatch and regression

Preserve the historical IDs and purpose of MV36, MV141, MV142, MV194,
MV246, and MV247. When changing their automated tests, narrow the unsupported
source set to PAWN and update the mappings. The former long and knight-shaped
king displacements are covered by MV259, MV261, and MV262. Continue to run
the knight, rook, bishop, and queen suites and the existing Game tests.
Game selection, actual movement, and turn behavior remain outside this
increment.

| ID | Source → destination | Board state | Partition or boundary | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- |
| MV287 | (3, 3) → (4, 3) | White pawn at source, empty destination | Unsupported piece with adjacent straight king geometry | `false` | Superseded | `MovementValidatorTest.rejectsUnsupportedPieceOnKingGeometry` |
| MV288 | (3, 3) → (4, 4) | White pawn at source, empty destination | Unsupported piece with adjacent diagonal king geometry | `false` | Superseded | `MovementValidatorTest.rejectsUnsupportedPieceOnKingGeometry` |
| MV289 | (3, 3) → (5, 4) | White pawn at source, empty destination | Unsupported piece with knight geometry | `false` | Superseded | `MovementValidatorTest.rejectsUnsupportedPieceTypes` |

### Proposed king TDD increments

1. Run MV256–MV265 before changing dispatch and commit cases that pass as
   additional coverage. Introduce MV248–MV255 and update unsupported-piece
   test inputs and their historical BVA mappings. Observe the adjacent
   moves failing before committing RED. Add king dispatch using
   `Math.max(rowDistance, colDistance) == 1` and verify the full regression
   suite and quality gates before committing GREEN.
2. Verify MV266–MV282 and MV287–MV289. Reuse the shared bounds, source and
   destination checks and leave kings outside the path guard. Record tests
   that pass on introduction as coverage.
3. Add the real-board cases MV283–MV286. Verify board identity at every
   square after validation. Run the Java 11 clean build, mutation suite,
   and both analyzers. If SpotBugs reports are missing, force its tasks to
   regenerate them before reviewing findings.

## Pawn movement

These cases extend `MovementValidator.isValidMovement` to basic pawn movement. This is the last basic
piece. Coordinates are `(row, col)`. Black pawns start on row 1 and move toward increasing rows. White pawns
start on row 6 and move toward decreasing rows. Rows 0 and 7 are the final ranks.

A pawn differs from every other piece in four ways:

- Direction matters. The signed row change must equal the pawn's forward direction (-1 for white, +1 for black),
  so absolute row distance alone is not enough.
- A straight move needs an empty destination. A pawn cannot capture forward, and the shared destination check
  (empty or opposing) would wrongly accept an opposing piece.
- A diagonal move needs an opposing piece. An empty diagonal is rejected, which also leaves en passant out of
  the basic contract.
- A two-square advance is allowed only from the starting row, with both the intermediate and destination
  squares empty. There is no moved flag.

Validation does not move, capture, promote, or switch turns. Moving onto a final rank is accepted and no
promotion happens. Null-board behavior stays unspecified. Move execution, promotion, en passant, and king safety
are outside this contract.

Unless stated, tests use the existing `BoardStub` with only the listed pieces on the board. The stub still
allocates the real `Board` backing array, so these are not fully isolated unit tests. Blockers and targets
are pawns unless stated. Unqualified planned methods belong to a new `PawnMovementTest`. `Kind` marks each case
as a boundary, an equivalence partition, or an interaction between two rules. `No` means the test is not
written yet.

### Pawn: forward direction and distance

White pawns move toward decreasing rows and black pawns toward increasing rows. Every destination is in bounds and empty, so an empty square never causes a rejection of a straight forward move. A rejection can only come from direction or distance.

| ID | Color | Source → destination | Board state | Partition or boundary | Kind | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| MV290 | White | (6, 3) → (5, 3) | Pawn only, otherwise empty | One square forward from the starting row | Boundary | `true` | Yes | `acceptsSingleSquareForwardMoves` |
| MV291 | White | (4, 3) → (3, 3) | Pawn only, otherwise empty | One square forward from the middle of the board | Boundary | `true` | Yes | `acceptsSingleSquareForwardMoves` |
| MV292 | Black | (1, 3) → (2, 3) | Pawn only, otherwise empty | One square forward from the starting row | Boundary | `true` | Yes | `acceptsSingleSquareForwardMoves` |
| MV293 | Black | (4, 3) → (5, 3) | Pawn only, otherwise empty | One square forward from the middle of the board | Boundary | `true` | Yes | `acceptsSingleSquareForwardMoves` |
| MV294 | White | (4, 3) → (5, 3) | Pawn only, otherwise empty | Backward one square | Boundary | `false` | Yes | `rejectsBackwardPawnMoves` |
| MV295 | Black | (4, 3) → (3, 3) | Pawn only, otherwise empty | Backward one square | Boundary | `false` | Yes | `rejectsBackwardPawnMoves` |
| MV296 | White | (4, 3) → (6, 3) | Pawn only, otherwise empty | Backward two squares | Boundary | `false` | Yes | `rejectsBackwardPawnMoves` |
| MV297 | Black | (4, 3) → (2, 3) | Pawn only, otherwise empty | Backward two squares | Boundary | `false` | Yes | `rejectsBackwardPawnMoves` |
| MV298 | White | (4, 3) → (4, 3) | Pawn only, otherwise empty | Zero displacement | Boundary | `false` | Yes | `rejectsPawnSameSquare` |
| MV299 | Black | (4, 3) → (4, 3) | Pawn only, otherwise empty | Zero displacement | Boundary | `false` | Yes | `rejectsPawnSameSquare` |
| MV300 | White | (4, 3) → (4, 4) | Pawn only, otherwise empty | Horizontal, increasing column | Partition | `false` | Yes | `rejectsHorizontalPawnMoves` |
| MV301 | Black | (4, 3) → (4, 2) | Pawn only, otherwise empty | Horizontal, decreasing column | Partition | `false` | Yes | `rejectsHorizontalPawnMoves` |
| MV302 | White | (6, 3) → (3, 3) | Pawn only, otherwise empty, clear path | Three squares forward from the starting row, one past the maximum | Boundary | `false` | Yes | `rejectsPawnThreeSquareAdvance` |
| MV303 | Black | (1, 3) → (4, 3) | Pawn only, otherwise empty, clear path | Three squares forward from the starting row, one past the maximum | Boundary | `false` | Yes | `rejectsPawnThreeSquareAdvance` |
| MV304 | White | (4, 3) → (2, 4) | Pawn only, otherwise empty | Knight-shaped displacement to an empty square | Partition | `false` | Yes | `rejectsPawnKnightDisplacements` |
| MV305 | Black | (4, 3) → (6, 2) | Pawn only, otherwise empty | Knight-shaped displacement to an empty square | Partition | `false` | Yes | `rejectsPawnKnightDisplacements` |

### Pawn: forward destination occupancy

Unlike the other pieces, a pawn cannot move onto an occupied square straight ahead, whatever its color. The common check would accept an opposing piece, so these cases isolate the pawn rule.

| ID | Color | Source → destination | Board state | Partition or boundary | Kind | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| MV306 | White | (6, 3) → (5, 3) | White pawn at the destination | Friendly piece straight ahead, from the starting row | Partition | `false` | Yes | `rejectsPawnForwardOntoPiece` |
| MV307 | White | (6, 3) → (5, 3) | Black pawn at the destination | Opposing piece straight ahead, from the starting row. Pawns cannot capture forward | Partition | `false` | Yes | `rejectsPawnForwardOntoPiece` |
| MV308 | Black | (1, 3) → (2, 3) | Black pawn at the destination | Friendly piece straight ahead, from the starting row | Partition | `false` | Yes | `rejectsPawnForwardOntoPiece` |
| MV309 | Black | (1, 3) → (2, 3) | White pawn at the destination | Opposing piece straight ahead, from the starting row. Pawns cannot capture forward | Partition | `false` | Yes | `rejectsPawnForwardOntoPiece` |
| MV310 | White | (4, 3) → (3, 3) | White pawn at the destination | Friendly piece straight ahead, from a nonstarting row | Partition | `false` | Yes | `rejectsPawnForwardOntoPiece` |
| MV311 | White | (4, 3) → (3, 3) | Black pawn at the destination | Opposing piece straight ahead, from a nonstarting row. Pawns cannot capture forward | Partition | `false` | Yes | `rejectsPawnForwardOntoPiece` |
| MV312 | Black | (4, 3) → (5, 3) | Black pawn at the destination | Friendly piece straight ahead, from a nonstarting row | Partition | `false` | Yes | `rejectsPawnForwardOntoPiece` |
| MV313 | Black | (4, 3) → (5, 3) | White pawn at the destination | Opposing piece straight ahead, from a nonstarting row. Pawns cannot capture forward | Partition | `false` | Yes | `rejectsPawnForwardOntoPiece` |
| MV314 | White | (4, 3) → (3, 3) | Black king at the destination | Opposing king straight ahead is not capturable by a pawn | Interaction | `false` | Yes | `rejectsPawnForwardOntoPiece` |
| MV315 | Black | (4, 3) → (5, 3) | White rook at the destination | Opposing rook straight ahead is not capturable by a pawn | Interaction | `false` | Yes | `rejectsPawnForwardOntoPiece` |

### Pawn: two-square advance and starting row

Rows 5 and 7 for white and rows 0 and 2 for black are the starting-row boundaries. Paths and destinations are empty so only the starting row can cause rejection. Single-square movement from nonstarting rows is covered in the forward section.

| ID | Color | Source → destination | Board state | Partition or boundary | Kind | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| MV316 | White | (6, 3) → (4, 3) | Pawn only, otherwise empty | Starting row 6, two squares forward, clear path | Boundary | `true` | Yes | `acceptsPawnDoubleAdvanceFromStartingRow` |
| MV317 | Black | (1, 3) → (3, 3) | Pawn only, otherwise empty | Starting row 1, two squares forward, clear path | Boundary | `true` | Yes | `acceptsPawnDoubleAdvanceFromStartingRow` |
| MV318 | White | (5, 3) → (3, 3) | Pawn only, otherwise empty, clear path | Row 5, the nonstarting row before the starting row. Synthetic fixture if not reachable in play | Boundary | `false` | Yes | `rejectsPawnDoubleAdvanceOutsideStartingRow` |
| MV319 | White | (7, 3) → (5, 3) | Pawn only, otherwise empty, clear path | Row 7, the nonstarting row after the starting row. Synthetic fixture if not reachable in play | Boundary | `false` | Yes | `rejectsPawnDoubleAdvanceOutsideStartingRow` |
| MV320 | Black | (0, 3) → (2, 3) | Pawn only, otherwise empty, clear path | Row 0, the nonstarting row before the starting row. Synthetic fixture if not reachable in play | Boundary | `false` | Yes | `rejectsPawnDoubleAdvanceOutsideStartingRow` |
| MV321 | Black | (2, 3) → (4, 3) | Pawn only, otherwise empty, clear path | Row 2, the nonstarting row after the starting row. Synthetic fixture if not reachable in play | Boundary | `false` | Yes | `rejectsPawnDoubleAdvanceOutsideStartingRow` |
| MV322 | White | (1, 3) → (3, 3) | Pawn only, otherwise empty, clear path | White pawn on black's starting row moving backward two squares | Interaction | `false` | Yes | `rejectsPawnDoubleAdvanceOutsideStartingRow` |
| MV323 | Black | (6, 3) → (4, 3) | Pawn only, otherwise empty, clear path | Black pawn on white's starting row moving backward two squares | Interaction | `false` | Yes | `rejectsPawnDoubleAdvanceOutsideStartingRow` |

### Pawn: two-square advance occupancy

The all-empty combination is MV316 and MV317. The four cases with exactly one occupied square isolate the intermediate check and the destination check independently. Cases with both squares occupied show that either one is enough to reject.

| ID | Color | Source → destination | Board state | Partition or boundary | Kind | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| MV324 | White | (6, 3) → (4, 3) | White pawn at (5, 3) | Intermediate square friendly, destination square empty | Partition | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |
| MV325 | White | (6, 3) → (4, 3) | Black pawn at (5, 3) | Intermediate square opposing, destination square empty | Partition | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |
| MV326 | White | (6, 3) → (4, 3) | White pawn at (4, 3) | Intermediate square empty, destination square friendly | Partition | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |
| MV327 | White | (6, 3) → (4, 3) | Black pawn at (4, 3) | Intermediate square empty, destination square opposing | Partition | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |
| MV328 | White | (6, 3) → (4, 3) | White pawn at (5, 3), white pawn at (4, 3) | Intermediate square friendly, destination square friendly | Interaction | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |
| MV329 | White | (6, 3) → (4, 3) | White pawn at (5, 3), black pawn at (4, 3) | Intermediate square friendly, destination square opposing | Interaction | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |
| MV330 | White | (6, 3) → (4, 3) | Black pawn at (5, 3), white pawn at (4, 3) | Intermediate square opposing, destination square friendly | Interaction | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |
| MV331 | White | (6, 3) → (4, 3) | Black pawn at (5, 3), black pawn at (4, 3) | Intermediate square opposing, destination square opposing | Interaction | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |
| MV332 | Black | (1, 3) → (3, 3) | Black pawn at (2, 3) | Intermediate square friendly, destination square empty | Partition | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |
| MV333 | Black | (1, 3) → (3, 3) | White pawn at (2, 3) | Intermediate square opposing, destination square empty | Partition | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |
| MV334 | Black | (1, 3) → (3, 3) | Black pawn at (3, 3) | Intermediate square empty, destination square friendly | Partition | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |
| MV335 | Black | (1, 3) → (3, 3) | White pawn at (3, 3) | Intermediate square empty, destination square opposing | Partition | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |
| MV336 | Black | (1, 3) → (3, 3) | Black pawn at (2, 3), black pawn at (3, 3) | Intermediate square friendly, destination square friendly | Interaction | `false` | Yes | `rejectsBlockedPawnDoubleAdvance` |

### Pawn: diagonal captures

Column displacement 1 with one row forward is the only capture geometry. Rejected cases that depend on geometry use an opposing destination piece, and rejected cases that depend on occupancy use valid geometry, so one rule cannot mask the other.

| ID | Color | Source → destination | Board state | Partition or boundary | Kind | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| MV337 | White | (4, 3) → (3, 2) | Black pawn at the destination | Forward-left diagonal capture of an opposing piece | Partition | `true` | Yes | `acceptsPawnDiagonalCapture` |
| MV338 | White | (4, 3) → (3, 4) | Black pawn at the destination | Forward-right diagonal capture of an opposing piece | Partition | `true` | Yes | `acceptsPawnDiagonalCapture` |
| MV339 | Black | (4, 3) → (5, 2) | White pawn at the destination | Forward-left, increasing row diagonal capture of an opposing piece | Partition | `true` | Yes | `acceptsPawnDiagonalCapture` |
| MV340 | Black | (4, 3) → (5, 4) | White pawn at the destination | Forward-right, increasing row diagonal capture of an opposing piece | Partition | `true` | Yes | `acceptsPawnDiagonalCapture` |
| MV341 | White | (6, 3) → (5, 2) | Black pawn at the destination | Diagonal capture from the starting row | Partition | `true` | Yes | `acceptsPawnDiagonalCapture` |
| MV342 | Black | (1, 3) → (2, 4) | White pawn at the destination | Diagonal capture from the starting row | Partition | `true` | Yes | `acceptsPawnDiagonalCapture` |
| MV343 | White | (4, 3) → (3, 4) | Black queen at the destination | Opposing piece of another type | Partition | `true` | Yes | `acceptsPawnDiagonalCapture` |
| MV344 | Black | (4, 3) → (5, 2) | White knight at the destination | Opposing piece of another type | Partition | `true` | Yes | `acceptsPawnDiagonalCapture` |
| MV345 | White | (4, 3) → (3, 2) | Black king at the destination | Opposing king at the geometry layer. Check handling is outside this contract | Partition | `true` | Yes | `acceptsPawnDiagonalCapture` |
| MV346 | White | (4, 3) → (3, 2) | Destination empty | Forward-left diagonal onto an empty square. En passant is excluded | Partition | `false` | Yes | `rejectsPawnDiagonalOntoEmptySquare` |
| MV347 | White | (4, 3) → (3, 4) | Destination empty | Forward-right diagonal onto an empty square. En passant is excluded | Partition | `false` | Yes | `rejectsPawnDiagonalOntoEmptySquare` |
| MV348 | Black | (4, 3) → (5, 2) | Destination empty | Forward-left, increasing row diagonal onto an empty square. En passant is excluded | Partition | `false` | Yes | `rejectsPawnDiagonalOntoEmptySquare` |
| MV349 | Black | (4, 3) → (5, 4) | Destination empty | Forward-right, increasing row diagonal onto an empty square. En passant is excluded | Partition | `false` | Yes | `rejectsPawnDiagonalOntoEmptySquare` |
| MV350 | White | (4, 3) → (3, 2) | White pawn at the destination | Forward-left diagonal onto a friendly piece | Partition | `false` | Yes | `rejectsPawnDiagonalOntoFriendlyPiece` |
| MV351 | White | (4, 3) → (3, 4) | White pawn at the destination | Forward-right diagonal onto a friendly piece | Partition | `false` | Yes | `rejectsPawnDiagonalOntoFriendlyPiece` |
| MV352 | Black | (4, 3) → (5, 2) | Black pawn at the destination | Forward-left, increasing row diagonal onto a friendly piece | Partition | `false` | Yes | `rejectsPawnDiagonalOntoFriendlyPiece` |
| MV353 | Black | (4, 3) → (5, 4) | Black pawn at the destination | Forward-right, increasing row diagonal onto a friendly piece | Partition | `false` | Yes | `rejectsPawnDiagonalOntoFriendlyPiece` |
| MV354 | White | (4, 3) → (5, 2) | Black pawn at the destination | Backward-left diagonal onto an opposing piece, so only the direction can reject | Interaction | `false` | Yes | `rejectsPawnBackwardDiagonalCapture` |
| MV355 | White | (4, 3) → (5, 4) | Black pawn at the destination | Backward-right diagonal onto an opposing piece, so only the direction can reject | Interaction | `false` | Yes | `rejectsPawnBackwardDiagonalCapture` |
| MV356 | Black | (4, 3) → (3, 2) | White pawn at the destination | Backward-left diagonal onto an opposing piece, so only the direction can reject | Interaction | `false` | Yes | `rejectsPawnBackwardDiagonalCapture` |
| MV357 | Black | (4, 3) → (3, 4) | White pawn at the destination | Backward-right diagonal onto an opposing piece, so only the direction can reject | Interaction | `false` | Yes | `rejectsPawnBackwardDiagonalCapture` |
| MV358 | White | (4, 3) → (3, 5) | Black pawn at the destination | Column distance 2, positive, one row forward, opposing piece so occupancy cannot reject | Boundary | `false` | Yes | `rejectsPawnWideDiagonalCapture` |
| MV359 | White | (4, 3) → (3, 1) | Black pawn at the destination | Column distance 2, negative, one row forward, opposing piece so occupancy cannot reject | Boundary | `false` | Yes | `rejectsPawnWideDiagonalCapture` |
| MV360 | Black | (4, 3) → (5, 1) | White pawn at the destination | Column distance 2, negative, one row forward, opposing piece so occupancy cannot reject | Boundary | `false` | Yes | `rejectsPawnWideDiagonalCapture` |
| MV361 | Black | (4, 3) → (5, 5) | White pawn at the destination | Column distance 2, positive, one row forward, opposing piece so occupancy cannot reject | Boundary | `false` | Yes | `rejectsPawnWideDiagonalCapture` |
| MV362 | White | (6, 3) → (4, 4) | Black pawn at the destination | Knight-shaped (-2, +1) from the starting row, opposing piece at the destination | Boundary | `false` | Yes | `rejectsPawnTwoRowDiagonalMoves` |
| MV363 | White | (6, 3) → (4, 2) | Black pawn at the destination | Knight-shaped (-2, -1) from the starting row, opposing piece at the destination | Boundary | `false` | Yes | `rejectsPawnTwoRowDiagonalMoves` |
| MV364 | Black | (1, 3) → (3, 2) | White pawn at the destination | Knight-shaped (+2, -1) from the starting row, opposing piece at the destination | Boundary | `false` | Yes | `rejectsPawnTwoRowDiagonalMoves` |
| MV365 | Black | (1, 3) → (3, 4) | White pawn at the destination | Knight-shaped (+2, +1) from the starting row, opposing piece at the destination | Boundary | `false` | Yes | `rejectsPawnTwoRowDiagonalMoves` |
| MV366 | White | (6, 3) → (4, 5) | Black pawn at the destination | Two-square diagonal from the starting row, opposing piece at the destination | Boundary | `false` | Yes | `rejectsPawnTwoRowDiagonalMoves` |
| MV367 | Black | (1, 3) → (3, 1) | White pawn at the destination | Two-square diagonal from the starting row, opposing piece at the destination | Boundary | `false` | Yes | `rejectsPawnTwoRowDiagonalMoves` |

### Pawn: edge columns and out-of-bounds sources

MV01–MV08 already cover the shared coordinate check before piece lookup. These cases use pawn geometry so they show that pawn handling reaches the same check. Outward captures target a destination column of -1 or 8 with otherwise valid pawn geometry. Since the source is out of range, the fixture board has no pawn and the test only asserts `false`.

| ID | Color | Source → destination | Board state | Partition or boundary | Kind | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| MV368 | White | (4, 0) → (3, 0) | Pawn only, otherwise empty | Forward move on column 0 | Boundary | `true` | Yes | `acceptsPawnForwardMovesOnEdgeColumns` |
| MV369 | White | (4, 7) → (3, 7) | Pawn only, otherwise empty | Forward move on column 7 | Boundary | `true` | Yes | `acceptsPawnForwardMovesOnEdgeColumns` |
| MV370 | Black | (4, 0) → (5, 0) | Pawn only, otherwise empty | Forward move on column 0 | Boundary | `true` | Yes | `acceptsPawnForwardMovesOnEdgeColumns` |
| MV371 | Black | (4, 7) → (5, 7) | Pawn only, otherwise empty | Forward move on column 7 | Boundary | `true` | Yes | `acceptsPawnForwardMovesOnEdgeColumns` |
| MV372 | White | (6, 0) → (4, 0) | Pawn only, otherwise empty | Double advance on column 0 | Boundary | `true` | Yes | `acceptsPawnDoubleAdvanceOnEdgeColumns` |
| MV373 | Black | (1, 7) → (3, 7) | Pawn only, otherwise empty | Double advance on column 7 | Boundary | `true` | Yes | `acceptsPawnDoubleAdvanceOnEdgeColumns` |
| MV374 | White | (4, 0) → (3, 1) | Black pawn at the destination | Inward capture from column 0 | Boundary | `true` | Yes | `acceptsPawnInwardEdgeCaptures` |
| MV375 | White | (4, 7) → (3, 6) | Black pawn at the destination | Inward capture from column 7 | Boundary | `true` | Yes | `acceptsPawnInwardEdgeCaptures` |
| MV376 | Black | (4, 0) → (5, 1) | White pawn at the destination | Inward capture from column 0 | Boundary | `true` | Yes | `acceptsPawnInwardEdgeCaptures` |
| MV377 | Black | (4, 7) → (5, 6) | White pawn at the destination | Inward capture from column 7 | Boundary | `true` | Yes | `acceptsPawnInwardEdgeCaptures` |
| MV378 | White | (4, 0) → (3, -1) | Pawn only, otherwise empty | Outward capture attempt from column 0, destination column -1 | Boundary | `false` | Yes | `rejectsPawnOutwardEdgeCaptures` |
| MV379 | White | (4, 7) → (3, 8) | Pawn only, otherwise empty | Outward capture attempt from column 7, destination column 8 | Boundary | `false` | Yes | `rejectsPawnOutwardEdgeCaptures` |
| MV380 | Black | (4, 0) → (5, -1) | Pawn only, otherwise empty | Outward capture attempt from column 0, destination column -1 | Boundary | `false` | Yes | `rejectsPawnOutwardEdgeCaptures` |
| MV381 | Black | (4, 7) → (5, 8) | Pawn only, otherwise empty | Outward capture attempt from column 7, destination column 8 | Boundary | `false` | Yes | `rejectsPawnOutwardEdgeCaptures` |
| MV382 | White | (8, 3) → (7, 3) | No piece at any in-range square | Source row 8, one forward for white. The source is outside the board | Boundary | `false` | Yes | `rejectsPawnOutOfBoundsSource` |
| MV383 | Black | (-1, 3) → (0, 3) | No piece at any in-range square | Source row -1, one forward for black. The source is outside the board | Boundary | `false` | Yes | `rejectsPawnOutOfBoundsSource` |
| MV384 | White | (3, -1) → (2, 0) | No piece at any in-range square | Source column -1, forward-right for white. The source is outside the board | Boundary | `false` | Yes | `rejectsPawnOutOfBoundsSource` |
| MV385 | Black | (3, 8) → (4, 7) | No piece at any in-range square | Source column 8, forward-left for black. The source is outside the board | Boundary | `false` | Yes | `rejectsPawnOutOfBoundsSource` |

### Pawn: promotion rank

Validation only reports whether the move is geometrically valid. Nothing is promoted or replaced. Rows 0 and 7 are the final ranks for white and black.

| ID | Color | Source → destination | Board state | Partition or boundary | Kind | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| MV386 | White | (1, 3) → (0, 3) | Pawn only, otherwise empty | Forward onto row 0, no promotion executed | Boundary | `true` | Yes | `acceptsPawnMovesOntoPromotionRank` |
| MV387 | Black | (6, 3) → (7, 3) | Pawn only, otherwise empty | Forward onto row 7, no promotion executed | Boundary | `true` | Yes | `acceptsPawnMovesOntoPromotionRank` |
| MV388 | White | (1, 3) → (0, 4) | Black pawn at the destination | Capture onto the final rank | Boundary | `true` | Yes | `acceptsPawnCapturesOntoPromotionRank` |
| MV389 | White | (1, 3) → (0, 2) | Black pawn at the destination | Capture onto the final rank | Boundary | `true` | Yes | `acceptsPawnCapturesOntoPromotionRank` |
| MV390 | Black | (6, 3) → (7, 2) | White pawn at the destination | Capture onto the final rank | Boundary | `true` | Yes | `acceptsPawnCapturesOntoPromotionRank` |
| MV391 | Black | (6, 3) → (7, 4) | White pawn at the destination | Capture onto the final rank | Boundary | `true` | Yes | `acceptsPawnCapturesOntoPromotionRank` |
| MV392 | White | (1, 3) → (0, 3) | Black pawn at the destination | Opposing piece on the final rank, straight ahead | Partition | `false` | Yes | `rejectsPawnForwardOntoOccupiedPromotionSquare` |
| MV393 | White | (1, 3) → (0, 3) | White pawn at the destination | Friendly piece on the final rank, straight ahead | Partition | `false` | Yes | `rejectsPawnForwardOntoOccupiedPromotionSquare` |
| MV394 | Black | (6, 3) → (7, 3) | White pawn at the destination | Opposing piece on the final rank, straight ahead | Partition | `false` | Yes | `rejectsPawnForwardOntoOccupiedPromotionSquare` |
| MV395 | Black | (6, 3) → (7, 3) | Black pawn at the destination | Friendly piece on the final rank, straight ahead | Partition | `false` | Yes | `rejectsPawnForwardOntoOccupiedPromotionSquare` |
| MV396 | White | (1, 3) → (0, 4) | Destination empty | Empty diagonal on the final rank | Partition | `false` | Yes | `rejectsPawnEmptyDiagonalOntoPromotionRank` |
| MV397 | Black | (6, 3) → (7, 2) | Destination empty | Empty diagonal on the final rank | Partition | `false` | Yes | `rejectsPawnEmptyDiagonalOntoPromotionRank` |
| MV398 | White | (0, 3) → (-1, 3) | Pawn only, otherwise empty | Pawn on its final rank moving forward off the board | Boundary | `false` | Yes | `rejectsPawnMovesBeyondFinalRank` |
| MV399 | Black | (7, 3) → (8, 3) | Pawn only, otherwise empty | Pawn on its final rank moving forward off the board | Boundary | `false` | Yes | `rejectsPawnMovesBeyondFinalRank` |
| MV400 | White | (1, 3) → (-1, 3) | Pawn only, otherwise empty | Two squares forward off the board from row 1 | Boundary | `false` | Yes | `rejectsPawnMovesBeyondFinalRank` |
| MV401 | Black | (6, 3) → (8, 3) | Pawn only, otherwise empty | Two squares forward off the board from row 6 | Boundary | `false` | Yes | `rejectsPawnMovesBeyondFinalRank` |

### Pawn: real board and board preservation

These use a real `Board`, so each test compares all 64 references with `assertSame`. The package-private `Board.movePiece` already exists for move execution and is available to tests in the same package, so no new production API is needed to build the blocked, capture, and promotion positions. Setting up a position with `movePiece` happens before the snapshot is taken.

| ID | Color | Source → destination | Board state | Partition or boundary | Kind | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| MV402 | White | (6, 3) → (5, 3) | Real starting board | Single advance from the starting position | Interaction | `true, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.acceptsStartingPawnAdvancesWithoutChangingBoard` |
| MV403 | White | (6, 3) → (4, 3) | Real starting board | Double advance from the starting position | Interaction | `true, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.acceptsStartingPawnAdvancesWithoutChangingBoard` |
| MV404 | Black | (1, 3) → (2, 3) | Real starting board | Single advance from the starting position | Interaction | `true, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.acceptsStartingPawnAdvancesWithoutChangingBoard` |
| MV405 | Black | (1, 3) → (3, 3) | Real starting board | Double advance from the starting position | Interaction | `true, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.acceptsStartingPawnAdvancesWithoutChangingBoard` |
| MV406 | White | (6, 3) → (7, 3) | Real starting board | Backward onto a friendly piece | Interaction | `false, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.rejectsStartingPawnMovesWithoutChangingBoard` |
| MV407 | Black | (1, 3) → (0, 3) | Real starting board | Backward onto a friendly piece | Interaction | `false, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.rejectsStartingPawnMovesWithoutChangingBoard` |
| MV408 | White | (6, 3) → (5, 4) | Real starting board | Diagonal onto an empty square | Interaction | `false, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.rejectsStartingPawnMovesWithoutChangingBoard` |
| MV409 | Black | (1, 3) → (2, 4) | Real starting board | Diagonal onto an empty square | Interaction | `false, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.rejectsStartingPawnMovesWithoutChangingBoard` |
| MV410 | White | (6, 3) → (5, 3) | Starting board, black pawn moved from (1, 3) to (5, 3) with `movePiece` | Blocked single advance, which is also a rejected forward capture | Interaction | `false, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.rejectsBlockedStartingPawnWithoutChangingBoard` |
| MV411 | White | (6, 3) → (4, 3) | Starting board, black pawn moved from (1, 3) to (5, 3) with `movePiece` | Double advance blocked on the intermediate square | Interaction | `false, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.rejectsBlockedStartingPawnWithoutChangingBoard` |
| MV412 | White | (6, 3) → (4, 3) | Starting board, black pawn moved from (1, 3) to (4, 3) with `movePiece` | Double advance blocked on the destination square only | Interaction | `false, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.rejectsBlockedStartingPawnWithoutChangingBoard` |
| MV413 | White | (6, 3) → (5, 4) | Starting board, black pawn moved from (1, 4) to (5, 4) with `movePiece` | Diagonal capture of an opposing pawn | Interaction | `true, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.acceptsPawnCaptureWithoutChangingBoard` |
| MV414 | White | (1, 3) → (0, 3) | Starting board, black queen moved from (0, 3) to (3, 3) and white pawn from (6, 3) to (1, 3) with `movePiece` | Advance onto the final rank | Interaction | `true, all 64 squares retain their original piece references` | Yes | `MovementValidatorIntegrationTest.acceptsPawnPromotionRankMoveWithoutChangingBoard` |

### Pawn: dispatch and regression

With king and pawn both supported, every `PieceType` has movement rules, so no piece is left in the
unsupported partition. The tests that used an unsupported source piece were retired when the king and pawn
branches were merged: `rejectsUnsupportedPieceTypes`, `rejectsUnsupportedPiecesOnRookGeometry`,
`rejectsUnsupportedPiecesOnBishopGeometry`, and `rejectsUnsupportedPieceOnKingGeometry`. Their cases are
marked `Superseded` below and in the sections that introduced them (MV36, MV141, MV142, MV194, MV246, MV247,
MV287–MV289). The rows stay as history. The pawn cases (MV290–MV414) and the king cases replace the
unsupported-piece coverage for those geometries. MV415–MV417 were drafted as the pawn-era revisions of
MV36, MV246, and MV247 and were retired with them.
The pawn-only occupancy rule must not change other pieces. The existing capture cases MV34, MV40,
MV124–MV135, MV181–MV187, and MV235–MV245 must keep passing unchanged, as must the knight jump cases
(MV35, MV143) and the rook, bishop, queen, and king cases.

| ID | Color | Source → destination | Board state | Partition or boundary | Kind | Expected output | Implemented? | Planned automated test |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| MV415 | White | (3, 3) → (5, 4) | White king at the source | Revised MV36: PAWN is now supported, so the unsupported partition keeps only KING | Partition | `false` | Superseded | `MovementValidatorTest.rejectsUnsupportedPieceTypes` |
| MV416 | White | (3, 3) → (3, 6) | White king at the source, clear path and empty destination | Revised MV246: unsupported king on rook geometry | Partition | `false` | Superseded | `MovementValidatorTest.rejectsUnsupportedPiecesOnRookGeometry` |
| MV417 | White | (3, 3) → (5, 5) | White king at the source, clear path and empty destination | Revised MV247: unsupported king on bishop geometry | Partition | `false` | Superseded | `MovementValidatorTest.rejectsUnsupportedPiecesOnBishopGeometry` |

### Notes for king safety, promotion, and en passant

`isValidMovement` is not an attack check for pawns. A white pawn attacks the two squares diagonally ahead even
when they are empty, but this validator rejects a diagonal move onto an empty square. Attacked-square
detection must use its own pawn rule and must not call `isValidMovement` for pawns. En passant captures a pawn
that is not on the destination square and depends on move history, so it needs its own feature.

### Proposed pawn TDD increments

1. Forward direction and distance (MV290–MV305). Start with single-square moves for both colors, then the
   backward, same-square, horizontal, three-square, and knight-shaped rejections. Record which pass at once.
   Pawn dispatch will be an early branch in `isValidMovement` that uses signed row change.
2. Forward occupancy (MV306–MV315). Observe forward captures being accepted, then require an empty destination.
3. Two-square advance and starting row (MV316–MV323), then double-advance occupancy (MV324–MV336). Observe the
   missing double move, add it from the starting row, then observe blocked paths being accepted and add the
   intermediate and destination checks.
4. Diagonal captures (MV337–MV367). Observe the missing capture, add it, then record which rejections already pass.
5. Edge columns, out-of-bounds sources, and promotion rank (MV368–MV401). Expect most to pass already and record
   them honestly as added coverage.
6. Real-board integration (MV402–MV414) and the unsupported-piece tests (MV415–MV417), which were first narrowed to KING and then retired once king support merged.
7. Full `clean build pitest` run. Inspect surviving mutants for direction, starting row, and occupancy.

### Shared sliding traversal

Movement and attack checks use the same Board ray traversal after geometry is
established. Movement still checks legal destination occupancy and attack
detection retains its own occupancy and pin semantics. The existing sliding
blocker cases and [attack cases](AttackDetector.md) exercise both callers.
`BoardStub` supports this traversal through its overridden lookup and rejects
copy, preview, and execution operations that would use inherited storage.
