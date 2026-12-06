package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameCastlingTest {
    private static final String KINGSIDE_OPENING = "e2e4 e7e5 g1f3 b8c6 f1c4 f8c5";

    @Test
    void whiteCastlesKingside() {
        Game game = new Game();
        play(game, KINGSIDE_OPENING);
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertTrue(game.tryMove(7, 4, 7, 6));

        assertSame(board, game.getBoard());
        assertSame(before[7][4], board.getPieceAt(7, 6));
        assertSame(before[7][7], board.getPieceAt(7, 5));
        assertNull(board.getPieceAt(7, 4));
        assertNull(board.getPieceAt(7, 7));
        assertEquals(Color.BLACK, game.getActiveColor());
        assertUnchangedExcept(board, before, 7, 4, 7, 5, 7, 6, 7, 7);
    }

    @Test
    void whiteCastlesQueenside() {
        Game game = new Game();
        play(game, "d2d4 d7d5 b1c3 b8c6 c1f4 c8f5 d1d2 d8d7");
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertTrue(game.tryMove(7, 4, 7, 2));

        assertSame(before[7][4], board.getPieceAt(7, 2));
        assertSame(before[7][0], board.getPieceAt(7, 3));
        assertNull(board.getPieceAt(7, 4));
        assertNull(board.getPieceAt(7, 0));
        assertEquals(Color.BLACK, game.getActiveColor());
        assertUnchangedExcept(board, before, 7, 0, 7, 2, 7, 3, 7, 4);
    }

    @Test
    void blackCastlesKingside() {
        Game game = new Game();
        play(game, "e2e4 e7e5 g1f3 g8f6 f1c4 f8c5 e1g1");
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertTrue(game.tryMove(0, 4, 0, 6));

        assertSame(before[0][4], board.getPieceAt(0, 6));
        assertSame(before[0][7], board.getPieceAt(0, 5));
        assertNull(board.getPieceAt(0, 4));
        assertNull(board.getPieceAt(0, 7));
        assertEquals(Color.WHITE, game.getActiveColor());
        assertUnchangedExcept(board, before, 0, 4, 0, 5, 0, 6, 0, 7);
    }

    @Test
    void blackCastlesQueenside() {
        Game game = new Game();
        play(game, "a2a3 d7d6 h2h3 b8c6 a3a4 c8e6 h3h4 d8d7 b2b3");
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertTrue(game.tryMove(0, 4, 0, 2));

        assertSame(before[0][4], board.getPieceAt(0, 2));
        assertSame(before[0][0], board.getPieceAt(0, 3));
        assertNull(board.getPieceAt(0, 4));
        assertNull(board.getPieceAt(0, 0));
        assertEquals(Color.WHITE, game.getActiveColor());
        assertUnchangedExcept(board, before, 0, 0, 0, 2, 0, 3, 0, 4);
    }

    @Test
    void bothSidesCanCastleInOneGame() {
        Game game = new Game();
        play(game, "e2e4 e7e5 g1f3 g8f6 f1c4 f8c5 e1g1 e8g8");
        Board board = game.getBoard();

        assertEquals(PieceType.KING, board.getPieceAt(7, 6).getType());
        assertEquals(Color.WHITE, board.getPieceAt(7, 6).getColor());
        assertEquals(PieceType.ROOK, board.getPieceAt(7, 5).getType());
        assertEquals(PieceType.KING, board.getPieceAt(0, 6).getType());
        assertEquals(Color.BLACK, board.getPieceAt(0, 6).getColor());
        assertEquals(PieceType.ROOK, board.getPieceAt(0, 5).getType());
        assertEquals(Color.WHITE, game.getActiveColor());
    }

    @Test
    void refusesCastlingOutOfCheck() {
        Game game = ready(true);
        Board board = game.getBoard();
        board.movePiece(0, 0, 6, 4);
        Piece[][] before = snapshot(board);

        assertTrue(game.isInCheck());
        assertFalse(game.tryMove(7, 4, 7, 6));

        assertUnchangedExcept(board, before);
        assertEquals(Color.WHITE, game.getActiveColor());
        board.movePiece(6, 4, 2, 0);
        assertTrue(game.tryMove(7, 4, 7, 6));
    }

    @ParameterizedTest
    @CsvSource({
        "true, 5",
        "false, 3"
    })
    void refusesCastlingThroughAttackedSquare(boolean kingside, int attackedCol) {
        assertRefusedWhenRookAttacks(kingside, attackedCol);
    }

    @ParameterizedTest
    @CsvSource({
        "true, 6",
        "false, 2"
    })
    void refusesCastlingOntoAttackedSquare(boolean kingside, int attackedCol) {
        assertRefusedWhenRookAttacks(kingside, attackedCol);
    }

    @Test
    void allowsCastlingWhenOnlyBFileIsAttacked() {
        Game game = ready(false);
        game.getBoard().movePiece(0, 0, 6, 1);

        assertTrue(game.tryMove(7, 4, 7, 2));
        assertEquals(PieceType.KING, game.getBoard().getPieceAt(7, 2).getType());
        assertEquals(PieceType.ROOK, game.getBoard().getPieceAt(7, 3).getType());
    }

    @Test
    void refusesCastlingAfterKingMoved() {
        Game game = new Game();
        play(game, KINGSIDE_OPENING + " e1e2 e8e7 e2e1 e7e8");

        assertCastleRefused(game, 7, 6);
    }

    @Test
    void refusesCastlingAfterKingsideRookMoved() {
        Game game = new Game();
        play(game, KINGSIDE_OPENING + " h1g1 g8f6 g1h1 d7d6");

        assertCastleRefused(game, 7, 6);
    }

    @Test
    void refusesCastlingAfterQueensideRookMoved() {
        Game game = new Game();
        play(game, "d2d4 d7d5 b1c3 b8c6 c1f4 c8f5 d1d2 d8d7 a2a3 a7a6 a1a2 a6a5 a2a1 h7h6");

        assertCastleRefused(game, 7, 2);
    }

    @Test
    void castlingNeverNeedsPromotion() {
        Game game = new Game();
        play(game, KINGSIDE_OPENING);
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertFalse(game.requiresPromotion(7, 4, 7, 6));
        assertFalse(game.tryMove(7, 4, 7, 6, PieceType.QUEEN));

        assertUnchangedExcept(board, before);
        assertEquals(Color.WHITE, game.getActiveColor());
        assertTrue(game.tryMove(7, 4, 7, 6));
    }

    @Test
    void newGameRestoresCastlingRights() {
        Game game = new Game();
        play(game, KINGSIDE_OPENING + " e1g1");

        game.startNewGame();
        play(game, KINGSIDE_OPENING);

        assertTrue(game.tryMove(7, 4, 7, 6));
    }

    @Test
    void castledRookCanGiveCheck() {
        Game game = ready(true);
        Board board = game.getBoard();
        board.movePiece(5, 5, 5, 6);
        board.movePiece(6, 5, 4, 0);
        board.movePiece(1, 5, 3, 0);
        board.movePiece(0, 4, 0, 5);

        assertTrue(game.tryMove(7, 4, 7, 6));

        assertEquals(Color.BLACK, game.getActiveColor());
        assertTrue(game.isInCheck());
    }

    @Test
    void castlingRevokesBothRights() {
        Game game = new Game();
        Board board = game.getBoard();
        board.movePiece(7, 1, 5, 2);
        board.movePiece(7, 2, 4, 1);
        board.movePiece(7, 3, 4, 3);
        board.movePiece(7, 6, 5, 5);
        board.movePiece(7, 5, 4, 2);
        assertTrue(game.tryMove(7, 4, 7, 6));
        assertTrue(game.tryMove(1, 0, 2, 0));
        board.movePiece(7, 6, 7, 4);

        assertCastleRefused(game, 7, 2);
    }

    private void assertRefusedWhenRookAttacks(boolean kingside, int attackedCol) {
        Game game = ready(kingside);
        Board board = game.getBoard();
        board.movePiece(0, 0, 6, attackedCol);
        Piece[][] before = snapshot(board);

        assertFalse(game.tryMove(7, 4, 7, kingside ? 6 : 2));

        assertUnchangedExcept(board, before);
        assertEquals(Color.WHITE, game.getActiveColor());
    }

    private void assertCastleRefused(Game game, int toRow, int toCol) {
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertFalse(game.tryMove(7, 4, toRow, toCol));

        assertUnchangedExcept(board, before);
        assertEquals(Color.WHITE, game.getActiveColor());
    }

    private Game ready(boolean kingside) {
        Game game = new Game();
        Board board = game.getBoard();
        if (kingside) {
            board.movePiece(7, 6, 5, 5);
            board.movePiece(7, 5, 4, 2);
        } else {
            board.movePiece(7, 1, 5, 2);
            board.movePiece(7, 2, 4, 1);
            board.movePiece(7, 3, 4, 3);
        }

        return game;
    }

    private void play(Game game, String moves) {
        for (String move : moves.split(" ")) {
            assertTrue(game.tryMove(8 - (move.charAt(1) - '0'), move.charAt(0) - 'a',
                8 - (move.charAt(3) - '0'), move.charAt(2) - 'a'), move);
        }
    }

    private Piece[][] snapshot(Board board) {
        Piece[][] copy = new Piece[8][8];
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                copy[row][col] = board.getPieceAt(row, col);
            }
        }

        return copy;
    }

    private void assertUnchangedExcept(Board board, Piece[][] before, int... changedSquares) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (!isChanged(row, col, changedSquares)) {
                    assertSame(before[row][col], board.getPieceAt(row, col));
                }
            }
        }
    }

    private boolean isChanged(int row, int col, int[] changedSquares) {
        for (int i = 0; i < changedSquares.length; i += 2) {
            if (changedSquares[i] == row && changedSquares[i + 1] == col) {
                return true;
            }
        }

        return false;
    }
}
