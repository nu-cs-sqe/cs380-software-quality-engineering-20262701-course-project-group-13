# Draw Rules Boundary Value Analysis

Checkmate and stalemate are evaluated first. Repetition and move-count claims
can be made on the current turn or with a specified legal move. A successful
claim with a move ends the game on the current board. An invalid claim leaves
the game in progress. Both players must agree to an offered draw.

| ID | Case | Expected result | Implemented? |
| --- | --- | --- | --- |
| DR01 | Same position visited once, twice, three times, four times, or five times | A claim is available from the third occurrence. The fifth occurrence ends the game automatically | No |
| DR02 | Identical pieces but different side to move, castling rights, or legally available en passant | Positions count separately. An en passant target with no legal capture does not change the repetition key | No |
| DR03 | Half-move counter at 99, 100, 149, or 150 with both sides still having legal moves | Claim is available from 100 half-moves. A draw is automatic at 150. A pawn move or capture restarts the count | No |
| DR04 | Claim with a legal move that would or would not create the third occurrence or the 100th half-move; out-of-bounds or invalid promotion choice | A qualifying move enables the claim before the piece moves. A nonqualifying or illegal declaration leaves board and turn unchanged | No |
| DR05 | Bare kings, lone bishop or knight against a bare king, or bishops confined to the same square color | Automatic draw by insufficient material | No |
| DR06 | Two knights, opposite-color bishops, or a pawn, rook, or queen remains | These material sets do not trigger an automatic material draw | No |
| DR07 | Confirm or decline a draw offer; attempt a move or another draw action after the game ends | Confirmation ends the game on the current board. Declining preserves play. The final board rejects moves and further claims | No |
| DR08 | New Game after a claim or an automatic draw; game-result text in English or Spanish | Board, history, and move counter restart. Result and controls match the selected language | No |
