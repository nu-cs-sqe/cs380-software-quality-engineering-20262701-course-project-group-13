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
| MV36 | `(3, 3) → (5, 4)` | Source is a white pawn, rook, bishop, queen, or king, tested once per type | `false` for each type | Yes | `rejectsUnsupportedPieceTypes` |
| MV37 | `(0, 1) → (1, 3)` | Real starting board with a black knight at the source and a black pawn at the destination | `false`, all 64 squares retain their original piece references | Yes | `rejectsFriendlyMoveWithoutChangingBoard` |
| MV40 | `(3, 3) → (5, 4)` | Black knight and white pawn on an isolated Board stub | `true`, both pieces remain in place | Yes | `acceptsOpposingDestination` |
| MV41 | `(3, 3) → (5, 4)` | Black knight and empty destination on an isolated Board stub | `true` | Yes | `acceptsBlackKnightOnEmptyDestination` |

MV17–MV24 also cover an empty destination. MV35 uses an occupied intervening
rank on the normal starting board to verify that validation allows the jump.
