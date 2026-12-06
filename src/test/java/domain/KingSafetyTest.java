package domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KingSafetyTest {
    @Test
    void reportsCheckAndAllowsDefense() {
        assertFalse(new Game().isInCheck());

        Game game = blackInKnightCheck();
        assertEquals(Color.BLACK, game.getActiveColor());
        assertTrue(game.isInCheck());

        Piece queen = game.getBoard().getPieceAt(0, 3);
        assertTrue(game.tryMove(0, 3, 1, 2));
        assertSame(queen, game.getBoard().getPieceAt(1, 2));
        assertEquals(Color.WHITE, game.getActiveColor());
        assertFalse(game.isInCheck());
    }

    @Test
    void rejectsMoveThatLeavesKingInCheck() {
        Game game = blackInKnightCheck();

        assertRejected(game, 0, 1, 2, 0);

        assertTrue(game.isInCheck());
    }

    @Test
    void rejectsMoveThatExposesOwnKing() {
        Game game = new Game();
        play(game, new int[][] {
            {7, 1, 5, 2}, {0, 1, 2, 2}, {5, 2, 3, 3}, {2, 2, 4, 3},
            {3, 3, 1, 4}, {0, 5, 1, 4}, {7, 6, 5, 5}, {4, 3, 6, 4}, {7, 3, 6, 4}
        });
        assertFalse(game.isInCheck());

        assertRejected(game, 1, 4, 2, 5);

        assertFalse(game.isInCheck());
    }

    @Test
    void selectsKingsAndAllowsSafeKingCapture() {
        Game game = new Game();
        assertTrue(game.canSelectPiece(7, 4));
        assertFalse(game.canSelectPiece(0, 4));

        play(game, new int[][] {{7, 1, 5, 2}, {0, 1, 2, 2}, {5, 2, 3, 3}, {2, 2, 0, 1}, {3, 3, 1, 4}});
        assertTrue(game.canSelectPiece(0, 4));
        assertFalse(game.canSelectPiece(7, 4));
        Board board = game.getBoard();
        Piece king = board.getPieceAt(0, 4);

        assertTrue(game.tryMove(0, 4, 1, 4));

        assertSame(board, game.getBoard());
        assertSame(king, board.getPieceAt(1, 4));
        assertNull(board.getPieceAt(0, 4));
        assertEquals(Color.WHITE, game.getActiveColor());
    }

    @Test
    void rejectsKingCaptureOntoAttackedSquare() {
        Game game = new Game();
        play(game, new int[][] {
            {7, 1, 5, 2}, {0, 1, 2, 2}, {5, 2, 3, 3}, {2, 2, 0, 1},
            {7, 6, 5, 5}, {0, 1, 2, 2}, {5, 5, 4, 7}, {2, 2, 0, 1},
            {4, 7, 3, 5}, {0, 1, 2, 2}, {3, 3, 1, 4}
        });
        assertTrue(game.canSelectPiece(0, 4));
        assertFalse(game.isInCheck());

        assertRejected(game, 0, 4, 1, 4);
    }

    @Test
    void rejectsCapturingOpposingKing() {
        Game game = new Game();
        // Set up an intentionally invalid position where the active knight attacks the opposing king.
        game.getBoard().movePiece(0, 4, 5, 2);

        assertRejected(game, 7, 1, 5, 2);
    }

    private static Game blackInKnightCheck() {
        Game game = new Game();
        play(game, new int[][] {{7, 1, 5, 2}, {0, 1, 2, 2}, {5, 2, 3, 3}, {2, 2, 0, 1}, {3, 3, 1, 2}});
        return game;
    }

    private static void play(Game game, int[][] moves) {
        for (int[] move : moves) {
            assertTrue(game.tryMove(move[0], move[1], move[2], move[3]),
                    () -> java.util.Arrays.toString(move));
        }
    }

    private static void assertRejected(Game game, int fromRow, int fromCol, int toRow, int toCol) {
        Board board = game.getBoard();
        Color activeColor = game.getActiveColor();
        Piece[][] before = new Piece[8][8];
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                before[row][col] = board.getPieceAt(row, col);
            }
        }

        assertFalse(game.tryMove(fromRow, fromCol, toRow, toCol));

        assertSame(board, game.getBoard());
        assertEquals(activeColor, game.getActiveColor());
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                assertSame(before[row][col], board.getPieceAt(row, col));
            }
        }
    }
}
