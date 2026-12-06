# CastlingRules Boundary Value Analysis

`isLegalCastling(board, rights, fromRow, fromCol, toRow, toCol)` reports
whether the proposed move is a legal castling for the color of the piece on
the source square. It answers only for castling. An ordinary king move, any
other piece, and a move that fails any condition below all return false, and
`Game` then handles the move as an ordinary one. The method changes neither
the board nor the rights.

A castle is legal when all of these hold:

1. The source holds a king on its starting square, (7, 4) for White or (0, 4)
   for Black, and the destination is two columns away on the same row:
   column 6 for kingside or column 2 for queenside.
2. The matching right is still available in `rights`.
3. The rook of the same color is on its starting square, column 7 for kingside
   or column 0 for queenside.
4. Every square between the king and the rook is empty: columns 5 and 6 for
   kingside, columns 1, 2, and 3 for queenside.
5. The opposing color does not attack the king's starting square, the square
   it crosses (column 5 or column 3), or the square where it lands. The
   square next to the rook on the b-file and the rook's own square may be
   attacked. Attacks are found with `AttackDetector`, so a pawn attacks an
   empty diagonal and a blocked line does not attack.

Null `board` or `rights` throws `NullPointerException`. A coordinate outside
0 through 7 returns false before any lookup. Tests use `BoardStub` and a real
`CastlingRights`. The attack checks use the real `AttackDetector`, so these are
not fully isolated unit tests. The unit cases set up only the pieces listed.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| CL01 | `isLegalCastling` | Null board, then null rights | NullPointerException | Yes | `CastlingRulesTest.rejectsNullInputs` |
| CL02 | `isLegalCastling` | Each of the four coordinates at -1 or 8, including a source and destination that share row -1 or 8 | False without looking up a square | Yes | `CastlingRulesTest.rejectsOutOfBoundsCoordinates` |
| CL03 | `isLegalCastling` | King and own rook on their start squares, clear path, all rights, no attacks. White and Black, kingside and queenside | True for all four | Yes | `CastlingRulesTest.acceptsCastlingForBothColorsAndSides` |
| CL04 | `isLegalCastling` | White king (7, 4) to columns 0, 1, 3, 5, and 7 on row 7, everything else legal | False. Columns 3 and 5 are ordinary king moves, 1 and 7 are one column too far, 0 is the rook square | Yes | `CastlingRulesTest.rejectsOtherDestinationColumns` |
| CL05 | `isLegalCastling` | White king (7, 4) to (6, 6), (6, 2), and (5, 6); Black king (0, 4) to (1, 6) | False. Column and distance are right, the row is not | Yes | `CastlingRulesTest.rejectsOtherDestinationRows` |
| CL06 | `isLegalCastling` | White king on (7, 3) to (7, 5), (7, 5) to (7, 7), and (6, 4) to (6, 6); Black king (0, 3) to (0, 5) | False. Not on the starting square | Yes | `CastlingRulesTest.rejectsKingOffItsStartingSquare` |
| CL07 | `isLegalCastling` | Empty source (7, 4); a queen, rook, or pawn on (7, 4) moving two columns | False | Yes | `CastlingRulesTest.rejectsNonKingSource` |
| CL08 | `isLegalCastling` | White kingside: corner empty, friendly bishop on the corner, or opposing rook on the corner. Black queenside: corner empty | False | Yes | `CastlingRulesTest.rejectsMissingOrWrongRook` |
| CL09 | `isLegalCastling` | Right for the attempted side revoked, each color and side | False | Yes | `CastlingRulesTest.rejectsCastlingWithoutRights` |
| CL10 | `isLegalCastling` | White kingside right revoked and White castles queenside; Black rights revoked and White castles | True | Yes | `CastlingRulesTest.ignoresUnrelatedRights` |
| CL11 | `isLegalCastling` | One blocker, kingside: friendly on column 5, opposing on column 6. Queenside: friendly on column 1, friendly on column 2, opposing on column 3. Black queenside blocker on column 1 | False for each | Yes | `CastlingRulesTest.rejectsOccupiedPath` |
| CL12 | `isLegalCastling` | Opposing rook attacks the White king on (7, 4) along the e-file; opposing bishop attacks the Black king | False | Yes | `CastlingRulesTest.rejectsCastlingOutOfCheck` |
| CL13 | `isLegalCastling` | Crossing square attacked: White f1 by a rook, White d1 by a rook, Black f8 by a bishop, White f1 by a Black pawn on (6, 6) | False. The pawn case attacks an empty square | Yes | `CastlingRulesTest.rejectsAttackedCrossingSquare` |
| CL14 | `isLegalCastling` | Landing square attacked: White g1 by a rook, White c1 by a rook, Black g8 by a rook, Black c8 by a rook | False | Yes | `CastlingRulesTest.rejectsAttackedLandingSquare` |
| CL15 | `isLegalCastling` | Queenside with the b-file square attacked by a rook; kingside with the h1 rook attacked; queenside with the a1 rook attacked; Black queenside with b8 attacked | True. These squares do not matter | Yes | `CastlingRulesTest.allowsAttackedRookAndBFileSquares` |
| CL16 | `isLegalCastling` | Opposing rook on the e-file with a friendly pawn between it and the king | True. A blocked line does not give check | Yes | `CastlingRulesTest.ignoresBlockedAttackers` |
| CL17 | `isLegalCastling` | One accepted and one rejected attempt on a `BoardStub`, with a copy of all 64 references taken first | Result as expected; all 64 references and all four rights unchanged | Yes | `CastlingRulesTest.leavesBoardAndRightsUnchanged` |
| CL18 | `isLegalCastling` | A Black king on (7, 4) with its rook on (0, 7), and a White king on (0, 4) with its rook on (7, 7), each moving two columns on that row | False. A king may castle only on its own color's home row | Yes | `CastlingRulesTest.rejectsKingOnTheOtherColorsHomeRow` |
