# Draw Rules Boundary Value Analysis

Checkmate and stalemate are evaluated first. Repetition and move-count claims
can be made on the current turn or with a specified legal move. A successful
claim with a move ends the game on the current board. An invalid claim leaves
the game in progress. Both players must agree to an offered draw.

| ID | Method or flow | Case | Expected result | Automated test | Implemented? |
| --- | --- | --- | --- | --- | --- |
| DR01 | `record`, `currentClaimOutcome`, `automaticDraw` | Same position visited once, twice, three times, four times, or five times | A claim is available from the third occurrence. The fifth occurrence ends the game automatically | `DrawHistoryTest.claimsAtThreeOccurrencesAndAutomaticallyEndsAtFive`, `GameDrawTest.fifthOccurrenceIsAutomatic` | Yes |
| DR02 | `positionKey`, `Game.claimDraw` | Identical pieces but different side to move, castling rights, or legally available en passant | Positions count separately. An en passant target with no legal capture does not change the repetition key | `DrawHistoryTest.positionKeyIncludesSideRightsTargetAndPieceLayout`, `GameDrawTest.repetitionCountsOnlyLegalEnPassant` | Yes |
| DR03 | `record`, `currentClaimOutcome`, `intendedClaimOutcome`, `automaticDraw` | Half-move counter at 99, 100, 149, or 150 with both sides still having legal moves | Claim is available from 100 half-moves. A draw is automatic at 150. A pawn move or capture restarts the count | `DrawHistoryTest.moveCountHasClaimAutomaticAndResetBoundaries`, `GameDrawTest.moveCountClaimDistinguishesQuietMovesFromResets`, `GameDrawTest.declaresTheQualifyingHundredthHalfMove`, `GameDrawTest.oneHundredFiftyQuietHalfMovesEndTheGame` | Yes |
| DR04 | `Game.claimDraw` with a move | Declared move would or would not create a qualifying position, or the declaration is illegal | A qualifying move enables the claim before the piece moves. A nonqualifying or illegal declaration leaves board and turn unchanged | `GameDrawTest.claimWithMovePreservesTheFinalBoard`, `DrawViewTest.claimsWithAnIntendedMove` | Yes |
| DR05 | `automaticDraw` | Bare kings, lone bishop or knight against a bare king, or bishops confined to the same square color | Automatic draw by insufficient material | `DrawHistoryTest.checksInsufficientMaterial`, `GameDrawTest.captureCanLeaveInsufficientMaterial` | Yes |
| DR06 | `automaticDraw` | Two knights, opposite-color bishops, or a pawn, rook, or queen remains | These material sets do not trigger an automatic material draw | `DrawHistoryTest.checksInsufficientMaterial` | Yes |
| DR07 | `Game.agreeDraw`, board offer control | Confirm or decline an offer, then attempt a move or another draw action after the game ends | Confirmation ends the game on the current board. Declining preserves play. The final board rejects moves and further claims | `GameDrawTest.acceptsDrawAgreementOnce`, `DrawViewTest.acceptsOrDeclinesAnOfferAndResets` | Yes |
| DR08 | `reset`, board New Game control | New Game after a claim or agreement, in English or Spanish | Board, history, and move counter restart. Result and controls match the selected language | `GameDrawTest.claimsCurrentRepetitionAndResets`, `DrawViewTest.acceptsOrDeclinesAnOfferAndResets` | Yes |
