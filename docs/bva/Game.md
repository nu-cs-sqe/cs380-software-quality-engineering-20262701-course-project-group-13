# Game Boundary Value Analysis

## Methods under test

- `Game()` constructs a game that is already started: it delegates to
  `startNewGame()`, so `getBoard()` and `getActiveColor()` never return `null`.
- `startNewGame()` replaces the board with a new `Board`, calls
  `setupStartingPosition()` on it, and sets the active color to `WHITE`.
- `getBoard()` returns the current board for public inspection. Board setup and execution are domain-only.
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

## Basic piece turns

`canSelectPiece(row, col)` accepts any in-bounds piece of the active color.
`tryMove(fromRow, fromCol, toRow, toCol)` returns false without changing any
square or the turn when selection or MovementValidator rejects the move.
Otherwise it transfers the same piece, clears the source, replaces an opposing
destination piece if present, and switches the active color once. The current
Board instance is retained. The safety gate applies to each supported piece.

Coordinates have boundaries -1, 0, 1, 6, 7, 8. Tests inspect all 64 references
when checking rejection or preservation outside the two changed squares.
Test names below refer to `GameMovementTest`.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| G07 | `canSelectPiece` | Active White or Black knight, including columns 1 and 6 and rows 0 and 7 | true | Yes | `selectsActiveKnights` |
| G08 | `canSelectPiece` | Empty square or inactive piece, including an opponent's pawn | false | Yes | `rejectsUnselectableSquares` |
| G09 | `canSelectPiece` | Row or column -1 or 8 | false without throwing | Yes | `rejectsOutOfBoundsSelection` |
| G10 | `tryMove` | White b1-c3, then Black b8-c6 | true; each transfer changes exactly source/destination, keeps board identity, and alternates turns | Yes | `movesBothColorsAndAlternatesTurns` |
| G11 | `tryMove` | Any endpoint outside the board | false; all squares and active player unchanged | Yes | `rejectsOutOfBoundsMoves` |
| G12 | `tryMove` | Inactive knight, empty source, same square, invalid displacement, or friendly destination | false; all squares and active player unchanged | Yes | `rejectsMovesWithoutChangingState` |
| G13 | `tryMove` | White or Black knight captures an opposing pawn after real alternating turns | Same knight replaces target, source empty, exactly one piece removed, turn switches | Yes | `capturesOpposingPieceForBothColors` |
| G14 | `startNewGame` | Game after turns and a capture | Fresh standard board, 32 pieces, White active | Yes | `resetAfterPlayRestoresStartingPosition` |
| G15 | `canSelectPiece` | Active knight moved onto column 0 or 7 through real turns | true on both file boundaries | Yes | `selectsKnightOnFileBoundary` |
| G16 | `canSelectPiece` | Starting board, each rook/bishop file, both colors on their respective turns | Only the active color can select its rooks and bishops | Yes | `selectsActiveSlidingPieces` |
| G17 | `tryMove` | White a1-b1 after the b1 knight moves and Black completes a turn | Rook moves, source clears, other squares stay unchanged, Black active | Yes | `movesRookAfterKnightClearsPath` |
| G18 | `tryMove` | After White captures on e7 with a knight, Black plays bishop f8-e7 | Bishop replaces opponent, source clears, other squares stay unchanged, White active | Yes | `bishopCapturesAfterKnightOpensDiagonal` |
| G19 | `tryMove` | White a1-a3 through its pawn or c1-e3 through its pawn | False, board/turn unchanged | Yes | `rejectsBlockedSlidingMoves` |
| G20 | `tryMove` | Black bishop f8-d6 through the opposing knight on e7 | False, board/turn unchanged | Yes | `bishopCapturesAfterKnightOpensDiagonal` |

## Queen turns

Queen geometry and path checks are covered in [MovementValidator.md](MovementValidator.md).
These cases exercise game state and turn order through the public move API.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| G21 | `canSelectPiece` | Queens on d1 and d8 at startup and after White plays b1-a3 | Only the active player's queen can be selected | Yes | `selectsOnlyActiveQueen` |
| G22 | `tryMove` | White attempts d1-d3 from the starting board with d2 occupied | False; board and active player unchanged | Yes | `rejectsBlockedQueenMove` |
| G23 | `tryMove` | Black knight captures on e2 after alternating turns; White queen captures it from d1, then advances e2-e3 after Black moves | Same queen transfers each time; source clears, capture removes the opponent, other squares stay unchanged, and each success switches turns | Yes | `queenCapturesAndMovesOnClearPaths` |

## King safety

`isInCheck()` reports whether the active king is attacked. After basic move
validation, `tryMove` rejects a king capture and checks the moving player's
king on a preview of the resulting position. Only accepted moves are applied
to the live board and pass the turn. Check may be resolved by moving the king
or by another piece removing or blocking the threat.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| G24 | `isInCheck`, `tryMove` | Starting position; White knight then checks Black from c7; Black queen captures it | False at startup, true on Black's checked turn, then false on White's turn after the defense | Yes | `KingSafetyTest.reportsCheckAndAllowsDefense` |
| G25 | `tryMove` | Black in check and tries to move an unrelated knight | False; same board, all 64 references, and active color | Yes | `KingSafetyTest.rejectsMoveThatLeavesKingInCheck` |
| G26 | `tryMove` | Black bishop on e7 shields Black's king from the White queen on e2; bishop attempts e7-f6 | False; king remains shielded, with every square and the turn unchanged | Yes | `KingSafetyTest.rejectsMoveThatExposesOwnKing` |
| G27 | `canSelectPiece`, `tryMove` | Both kings on starting squares, then Black can capture an undefended knight on e7 | Only the active king is selectable; the safe king capture transfers the piece and passes the turn | Yes | `KingSafetyTest.selectsKingsAndAllowsSafeKingCapture` |
| G28 | `tryMove` | Black king attempts e8-e7 to capture a knight defended by a second White knight | False; the source and captured-piece candidate remain in place, and the turn stays Black | Yes | `KingSafetyTest.rejectsKingCaptureOntoAttackedSquare` |
| G29 | `tryMove` | Fixture places the opposing king at the destination of a knight move | False; kings, board, and active color remain unchanged | Yes | `KingSafetyTest.rejectsCapturingOpposingKing` |

## Ordinary pawn turns

[MovementValidator.md](MovementValidator.md) covers pawn geometry and blocked paths.
These cases cover selection, board and turn updates, and king safety through
the public game API and the Swing board. The cases cover single and double
advances and ordinary diagonal captures. Promotion and en passant have
separate rules.

| ID | Method or flow | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| G30 | `canSelectPiece` | White and Black starting pawns on the first and last files, before and after White's first move | Only the active side's pawns can be selected | Yes | `GameMovementTest.selectsOnlyActivePawnsOnFileBoundaries` |
| G31 | `tryMove` | From the starting position, a2-a3, e7-e5, d2-d4, e5xd4 | Both colors can advance; Black takes White's pawn, only the move's source and destination change, and each success passes the turn | Yes | `GameMovementTest.playsOrdinaryPawnMovesAndBlackCapture` |
| G32 | `tryMove` | White attempts d2-e3 with e3 empty | False; the board and active color are unchanged | Yes | `GameMovementTest.rejectsMovesWithoutChangingState` |
| G33 | `tryMove` | Black bishop on b4 is blocked by White's d2 pawn along the diagonal to e1; White attempts d2-d3 | False; the pawn stays on d2, every square is unchanged, and White remains active | Yes | `GameMovementTest.rejectsPawnMoveThatExposesOwnKing` |
| G34 | Swing board | In English and Spanish, select e2, attempt e2-f3 onto an empty square, then play e2-e4, d7-d5, e4xd5, and e7-e6 | Selection and turn indicator follow the active player; the invalid attempt preserves the board and selection; the White pawn replaces the Black pawn on d5 | Yes | `KnightTurnViewTest.playsPawnTurnsThroughSquareButtons` |

## Pawn promotion

White promotes on row 0 and Black on row 7. `requiresPromotion` reports
whether a legal move needs a choice without changing the board or turn.
`tryMove` accepts a promotion choice only for that kind of move. A missing
or invalid choice leaves the position and active player unchanged.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| G35 | `requiresPromotion`, `tryMove` | Both colors: one step from the last rank, advance to an empty square or capture, with each of queen, rook, bishop, and knight | The query leaves the position unchanged; a valid choice clears the source, replaces the destination with the requested piece of the mover's color, and switches sides | Yes | `GamePromotionTest.promotesOnAdvanceOrCapture` |
| G36 | `requiresPromotion`, `tryMove` | A legal last-rank advance with no choice, pawn, or king | A choice is required; each attempt is refused with the source, destination, and turn unchanged | Yes | `GamePromotionTest.rejectsMissingAndInvalidChoices` |
| G37 | `requiresPromotion`, `tryMove` | Ordinary pawn advance or knight move, including a knight landing on the last rank | No promotion prompt; an extraneous choice is refused; the knight can reach the last rank unchanged | Yes | `GamePromotionTest.rejectsChoicesForOrdinaryMoves`, `GamePromotionTest.movesNonPawnOntoLastRankWithoutChoice` |
| G38 | `requiresPromotion`, `tryMove` | Last-rank attempt off the board, onto an occupied forward square, by the inactive side, or exposing the mover's king | No promotion prompt or legal move; all pieces and the active side are preserved | Yes | `GamePromotionTest.rejectsIllegalPromotionMoves`, `GamePromotionTest.rejectsPromotionThatExposesOwnKing` |
| G39 | `isInCheck` | White promotes to a rook on a clear line to the Black king | Black becomes active and is in check from the new rook | Yes | `GamePromotionTest.promotedPieceCanGiveCheck` |

## Castling

`tryMove` accepts castling as a king move of two squares along its starting
row, so no new method and no new prompt or text is needed. A castle moves the
king to column 6 or 2 and the rook to the square the king crossed, column 5 or
3, then switches the active color once. The same king and rook objects are
moved and the Board instance is retained. `CastlingRights` is updated after
every completed move, including castles, and `startNewGame` resets it.
`requiresPromotion` is false for a castle and a promotion choice is refused.
Castling follows the rules in `CastlingRules.md`. A refused castle leaves every
square, the rights, and the active color unchanged.

Real sequences use only moves allowed by the rules. Prepared positions are
built with the package-private `Board.movePiece` before the first `tryMove`,
so no right is revoked by the preparation.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| G40 | `tryMove` | White kingside castle after 1. e4 e5 2. Nf3 Nc6 3. Bc4 Bc5 | True; king on g1, rook on f1, e1 and h1 empty, same piece objects; Black active; other squares unchanged | Yes | `GameCastlingTest.whiteCastlesKingside` |
| G41 | `tryMove` | White queenside castle after 1. d4 d5 2. Nc3 Nc6 3. Bf4 Bf5 4. Qd2 Qd7 | True; king on c1, rook on d1, e1 and a1 empty; Black active | Yes | `GameCastlingTest.whiteCastlesQueenside` |
| G42 | `tryMove` | Black kingside castle after 1. e4 e5 2. Nf3 Nf6 3. Bc4 Bc5 4. O-O | True; king on g8, rook on f8, e8 and h8 empty; White active | Yes | `GameCastlingTest.blackCastlesKingside` |
| G43 | `tryMove` | Black queenside castle after 1. a3 d6 2. h3 Nc6 3. a4 Be6 4. h4 Qd7 5. b3 | True; king on c8, rook on d8, e8 and a8 empty; White active | Yes | `GameCastlingTest.blackCastlesQueenside` |
| G44 | `tryMove` | White then Black castle kingside in the same game | Both true; each color's rights are independent | Yes | `GameCastlingTest.bothSidesCanCastleInOneGame` |
| G45 | `tryMove` | Prepared position: White king in check from a rook on the e-file, otherwise ready to castle kingside | False; all 64 references, rights, and active color unchanged | Yes | `GameCastlingTest.refusesCastlingOutOfCheck` |
| G46 | `tryMove` | Prepared positions: rook attacks f1 for kingside, rook attacks d1 for queenside | False for each; state unchanged | Yes | `GameCastlingTest.refusesCastlingThroughAttackedSquare` |
| G47 | `tryMove` | Prepared positions: rook attacks g1 for kingside, rook attacks c1 for queenside | False for each; state unchanged | Yes | `GameCastlingTest.refusesCastlingOntoAttackedSquare` |
| G48 | `tryMove` | Prepared position: rook attacks b1, king and rook ready to castle queenside | True. The b-file square may be attacked | Yes | `GameCastlingTest.allowsCastlingWhenOnlyBFileIsAttacked` |
| G49 | `tryMove` | King leaves e1 and returns, then castles kingside: 1. e4 e5 2. Nf3 Nc6 3. Bc4 Bc5 4. Ke2 Ke7 5. Ke1 Ke8 6. O-O | Step 6 is False; state unchanged | Yes | `GameCastlingTest.refusesCastlingAfterKingMoved` |
| G50 | `tryMove` | Kingside rook leaves h1 and returns: 1. e4 e5 2. Nf3 Nc6 3. Bc4 Bc5 4. Rg1 Nf6 5. Rh1 d6 6. O-O | Step 6 is False; state unchanged | Yes | `GameCastlingTest.refusesCastlingAfterKingsideRookMoved` |
| G51 | `tryMove` | Queenside rook leaves a1 and returns: 1. d4 d5 2. Nc3 Nc6 3. Bf4 Bf5 4. Qd2 Qd7 5. a3 a6 6. Ra2 a5 7. Ra1 h6 8. O-O-O | Step 8 is False; state unchanged | Yes | `GameCastlingTest.refusesCastlingAfterQueensideRookMoved` |
| G52 | `requiresPromotion`, `tryMove` | A legal castle, then the same castle with a promotion choice | No promotion prompt; the call with a choice is False and the position unchanged | Yes | `GameCastlingTest.castlingNeverNeedsPromotion` |
| G53 | `startNewGame`, `tryMove` | Castle, reset, then repeat the G40 sequence | The castle succeeds again; rights were restored | Yes | `GameCastlingTest.newGameRestoresCastlingRights` |
| G54 | `tryMove`, `isInCheck` | Prepared position: castling puts the rook on f1 with an open f-file to the Black king on f8 | True; Black is active and in check from the castled rook | Yes | `GameCastlingTest.castledRookCanGiveCheck` |
| G55 | `tryMove` | Prepared position with both sides clear: White castles kingside, Black replies, the king is put back on e1, then White tries to castle queenside | The kingside castle itself revoked both rights, so the queenside attempt is False and the state is unchanged | Yes | `GameCastlingTest.castlingRevokesBothRights` |

## En passant

Only a completed two-square pawn advance opens an en passant capture on its
file. White captures from row 3 to row 2, and Black captures from row 4 to
row 5. The capturer must be a neighboring pawn and its destination must be
empty. Another legal move consumes the opportunity. A rejected move keeps it
available, and New Game clears it. The king-safety preview removes the
captured pawn before checking whether the mover's king is safe.

| ID | Method | State/input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| G56 | `tryMove` | Either color captures immediately after a two-square advance to either neighboring file | The same pawn moves diagonally, both original squares clear, the other 61 squares are unchanged, and the turn passes | Yes | `GameEnPassantTest.capturesAfterDoubleAdvance` |
| G57 | `tryMove` | An adjacent pawn arrives by a single advance, or the capturer waits through one reply | False; board and turn are unchanged | Yes | `GameEnPassantTest.rejectsAfterSingleAdvance`, `GameEnPassantTest.expiresAfterAnotherTurn` |
| G58 | `tryMove` | A later double advance is made on a different neighboring file | The earlier capture is refused; the new one is legal | Yes | `GameEnPassantTest.replacesOpportunityWithNewDoubleAdvance` |
| G59 | `tryMove` | A diagonal attempt has the wrong rank or file distance, or the destination is outside the board | False; a subsequent legal attempt can still capture | Yes | `GameEnPassantTest.rejectsWrongGeometryWithoutConsumingOpportunity` |
| G60 | `tryMove` | A bishop moves to the target, or a pawn captures an enemy already occupying the target in a fixture | Ordinary move or capture; the adjacent pawn remains on its square | Yes | `GameEnPassantTest.leavesAdjacentPawnDuringOrdinaryMoveOrCapture` |
| G61 | `tryMove`, `isInCheck` | Removing both pawns would expose a rook attack, or the double-advance pawn itself checks the king | Reject the exposed king move; allow the capture that removes the check | Yes | `GameEnPassantTest.rejectsExposingOwnKing`, `GameEnPassantTest.removesPawnThatGivesCheck` |
| G62 | `startNewGame`, `tryMove` | Reset with a capture available, then set up neighboring pawns without a previous double advance | No capture is available in the new game | Yes | `GameEnPassantTest.resetClearsOpportunity` |
| G63 | `tryMove` | White castles immediately after Black’s double advance while Black has a pawn on c4 | Castling passes the turn and clears the opportunity. Black cannot play c4-d3 en passant | Yes | `GameEnPassantTest.castlingClearsOpportunity` |

## Draws

`claimDraw()`, `claimDraw` with a move, and `agreeDraw()` take effect only
in an active game and return true only when the draw takes effect. See
[draw boundary cases DR01–DR08](DrawRules.md) for thresholds, position
identity, material cases, invalid declarations, and restart.

## Public board inspection

| ID | Method | State/input | Expected result | Implemented? | Automated test |
| --- | --- | --- | --- | --- | --- |
| G64 | `getBoard()` | Application client obtains the board, plays e2–e4 and attempts to invoke a public starting-position mutator if available | No public setup mutator can restore the pawn on e2. The pawn remains on e4, Black stays active and the game remains ongoing. | Yes | `GameBoardAccessTest.publicBoardAccessCannotRestoreStartingPiecesDuringPlay` |
