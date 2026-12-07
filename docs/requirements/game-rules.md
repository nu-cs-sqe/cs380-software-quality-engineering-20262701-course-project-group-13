# Game Rules

This is a two-player game of standard chess played on one computer, with one
optional variant, Super Knights. White moves first and players alternate turns.

## Board and Pieces

The board is 8 × 8. Each player starts with 16 pieces: one king, one queen, two
rooks, two bishops, two knights, and eight pawns. White starts on ranks 1 and 2,
Black on ranks 7 and 8. Each back rank is rook, knight, bishop, queen, king,
bishop, knight, rook, with the queen on her own color.

## How Pieces Move

A piece may not move onto a square holding a piece of its own color. Moving onto
an opposing piece captures it. Only knights can jump over other pieces.

| Piece | Movement |
| --- | --- |
| King | One square in any direction |
| Queen | Any number of squares in a straight line or diagonal |
| Rook | Any number of squares along a rank or file |
| Bishop | Any number of squares along a diagonal |
| Knight | An L-shaped jump of 2 squares one way and 1 square the other |
| Pawn | One square forward onto an empty square, or two squares forward from its starting rank if both squares are empty. It captures one square diagonally forward. |

## Special Moves

- **Castling.** The king moves two squares toward a rook and that rook moves to
  the square the king crossed. It is allowed only if the king and that rook have
  never moved, every square between them is empty, and the king is not in check,
  does not cross an attacked square, and does not land on an attacked square.
  A rook that was captured on its starting square also ends castling on that side.
- **En passant.** If a pawn advances two squares and lands beside an opposing
  pawn, that pawn may capture it as if it had advanced one square. The option
  lasts only for the next turn.
- **Promotion.** A pawn that reaches the far rank becomes a queen, rook, bishop,
  or knight of the same color, chosen by the player. A pawn cannot stay a pawn
  or become a king.

## Check and Game End

A king is in check when an opposing piece attacks its square. A player must
get out of check on the next move by moving the king, capturing the attacker,
or blocking the line. A move that leaves or places its own king in check is
illegal, including by a pinned piece. A king can never be captured.

- **Checkmate.** The player to move is in check and has no legal move. The
  other player wins.
- **Stalemate.** The player to move is not in check and has no legal move. The
  game is a draw.

- **Repetition.** The player to move may claim a draw when the same position
  occurs three times. The game draws automatically on the fifth occurrence.
  The pieces, side to move, castling rights, and available en passant capture
  must match. The occurrences can be separated by other positions.
- **Move count.** A player may claim a draw after 50 moves by each side without
  a pawn move or capture. After 75 moves by each side, the draw is automatic.
  A pawn move or capture resets the count. Checkmate takes priority if it
  occurs on the last move.
- **Insufficient material.** The game draws automatically with two bare kings,
  one bishop or knight against a bare king, or kings and bishops that all stay
  on the same square color. Both players can agree to a draw for other dead
  positions.
- **Agreement.** Click **Offer draw** and let the other player accept or
  cancel. Accepting ends the game on the current position.

To claim repetition or move count on the current position, click **Claim
draw**. To claim based on an intended move, select the piece, click **Claim
draw**, and choose the destination. If the declared move qualifies, the game
ends before it is played. If the claim fails, the board and turn stay in place.

## Super Knights Variant

Super Knights is chosen on the setup screen before the game starts, with a
checkbox. It applies to both players for the whole game. New Game keeps the
choice made at setup. Without it, the game is standard chess.

In this mode every knight, including one created by promotion, can make either
jump:

- the standard jump of **2 × 1** squares, or
- a longer jump of **3 × 2** squares, meaning three squares one way and two the
  other, in either orientation.

Both jumps go over any pieces in the way. Everything else is unchanged. A long
jump captures like any other move and cannot land on a friendly piece. A knight
also gives check, and attacks squares, with the long jump. A king cannot move
onto a square an opposing knight reaches with a long jump, and cannot castle
out of, through, or into one.

## Interface

Click a piece of the player to move, then click its destination. An illegal
destination shows a message and keeps the piece selected. The game shows whose
turn it is, when a player is in check, and the result when the game ends. The
game is available in English and Spanish.
