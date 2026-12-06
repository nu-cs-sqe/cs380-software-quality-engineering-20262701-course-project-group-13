# CastlingRights Boundary Value Analysis

`CastlingRights` records which of the four castling options are still
available: each color can castle kingside and queenside. All four start
available. `canCastleKingside(color)` and `canCastleQueenside(color)` report
one option. `recordMove(fromRow, fromCol, toRow, toCol)` is called once for
every completed move. `reset()` makes all four options available again.

A move revokes rights when its source or destination is the starting square of
a king or a rook. Row 7 belongs to White and row 0 to Black. The king starts on
column 4, the queenside rook on column 0, and the kingside rook on column 7.
A king move revokes both of that color's options. A rook move or the capture of
a rook on its starting square revokes that side only. The rule uses squares,
not piece types, so one rule covers king moves, rook moves, and captures,
including a capture by a promoting pawn. A revoked right is never restored by a
move, only by `reset()`.

Coordinates passed to `recordMove` are in bounds. A null color throws
`NullPointerException`. Rights tracking does not decide legality.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| CR01 | `canCastleKingside`, `canCastleQueenside` | Null color | NullPointerException | Yes | `CastlingRightsTest.rejectsNullColor` |
| CR02 | Both queries | New object, both colors, both sides | All four true | Yes | `CastlingRightsTest.startsWithAllRights` |
| CR03 | `recordMove` | Source (7, 4), White king start | White kingside and queenside false; Black unchanged | Yes | `CastlingRightsTest.kingMoveRevokesBothRights` |
| CR04 | `recordMove` | Source (0, 4), Black king start | Black both false; White unchanged | Yes | `CastlingRightsTest.kingMoveRevokesBothRights` |
| CR05 | `recordMove` | Source (7, 7), White kingside rook start | White kingside false; White queenside and Black unchanged | Yes | `CastlingRightsTest.rookMoveRevokesOneSide` |
| CR06 | `recordMove` | Source (7, 0), White queenside rook start | White queenside false; White kingside and Black unchanged | Yes | `CastlingRightsTest.rookMoveRevokesOneSide` |
| CR07 | `recordMove` | Source (0, 7), Black kingside rook start | Black kingside false; everything else unchanged | Yes | `CastlingRightsTest.rookMoveRevokesOneSide` |
| CR08 | `recordMove` | Source (0, 0), Black queenside rook start | Black queenside false; everything else unchanged | Yes | `CastlingRightsTest.rookMoveRevokesOneSide` |
| CR09 | `recordMove` | Destination (7, 7), (7, 0), (0, 7), or (0, 0) from an interior source, a rook capture | Only the rook's own color and side become false | Yes | `CastlingRightsTest.rookCaptureRevokesThatSide` |
| CR10 | `recordMove` | Source and destination both rook start squares, (0, 7) to (7, 7) | Black kingside and White kingside both false | Yes | `CastlingRightsTest.revokesBothSidesOfARookCapture` |
| CR11 | `recordMove` | Destination (7, 4) or (0, 4) from an interior source | That color's two rights become false | Yes | `CastlingRightsTest.kingSquareDestinationRevokesBothRights` |
| CR12 | `recordMove` | Source is each of the 14 squares next to a start square: (7, 1), (7, 3), (7, 5), (7, 6), (6, 0), (6, 4), (6, 7) and the same on row 0 and row 1 | No right is revoked | Yes | `CastlingRightsTest.ignoresSquaresNextToStartSquares` |
| CR13 | `recordMove` | Destination is each of those 14 squares, from an interior source | No right is revoked | Yes | `CastlingRightsTest.ignoresSquaresNextToStartSquares` |
| CR14 | `recordMove` | Interior source and destination, such as (4, 3) to (3, 3) | No right is revoked | Yes | `CastlingRightsTest.ignoresInteriorMoves` |
| CR15 | `recordMove`, queries | A right revoked, then an interior move, then a move onto the same start square | The right stays false | Yes | `CastlingRightsTest.revokedRightsStayRevoked` |
| CR16 | `recordMove`, queries | Revoke each of the four rights in turn | Each becomes false at its own step and the earlier ones stay false | Yes | `CastlingRightsTest.revokesRightsIndependently` |
| CR17 | `reset`, queries | All four revoked, then reset | All four true | Yes | `CastlingRightsTest.resetRestoresAllRights` |
| CR18 | `reset`, queries | Reset on a new object | All four still true | Yes | `CastlingRightsTest.resetOnNewRightsChangesNothing` |
| CR19 | `afterMove` | Black has lost queenside rights, and a proposed move takes the White king off e1 | The preview retains Black's state and revokes both White rights. The live rights stay unchanged | Yes | `CastlingRightsTest.previewsRightsLossWithoutChangingOriginal` |
