package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameMovementTest {
    @Test
    void selectsActiveKnights() {
        Game game = new Game();

        assertTrue(game.canSelectPiece(7, 1));
        assertTrue(game.canSelectPiece(7, 6));
        assertTrue(game.tryMove(7, 1, 5, 2));
        assertTrue(game.canSelectPiece(0, 1));
        assertTrue(game.canSelectPiece(0, 6));
        assertFalse(game.canSelectPiece(5, 2));
    }

    @ParameterizedTest
    @CsvSource({"3, 3", "0, 1", "0, 6", "1, 0"})
    void rejectsUnselectableSquares(int row, int col) {
        assertFalse(new Game().canSelectPiece(row, col));
    }

    @ParameterizedTest
    @CsvSource({"-1, 3", "8, 3", "3, -1", "3, 8"})
    void rejectsOutOfBoundsSelection(int row, int col) {
        assertFalse(new Game().canSelectPiece(row, col));
    }

    @ParameterizedTest
    @CsvSource({"1, 0", "6, 7"})
    void selectsKnightOnFileBoundary(int fromCol, int toCol) {
        Game game = new Game();
        assertTrue(game.tryMove(7, fromCol, 5, toCol));
        assertTrue(game.tryMove(0, 1, 2, 2));

        assertTrue(game.canSelectPiece(5, toCol));
    }

    @Test
    void movesBothColorsAndAlternatesTurns() {
        Game game = new Game();

        assertTransfer(game, 7, 1, 5, 2, Color.BLACK);
        assertTransfer(game, 0, 1, 2, 2, Color.WHITE);
    }

    @ParameterizedTest
    @CsvSource({
        "-1, 1, 1, 2", "8, 1, 6, 2", "7, -1, 5, 0", "7, 8, 5, 7",
        "7, 1, -1, 2", "7, 1, 8, 3", "7, 1, 6, -1", "7, 6, 6, 8"
    })
    void rejectsOutOfBoundsMoves(int fromRow, int fromCol, int toRow, int toCol) {
        assertRejected(new Game(), fromRow, fromCol, toRow, toCol);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 1, 2, 2", "3, 3, 5, 4", "6, 3, 5, 4", "7, 1, 7, 1",
        "7, 1, 5, 1", "7, 1, 6, 3", "7, 1, 4, 2", "7, 1, 6, 2",
        "7, 0, 5, 1", "7, 2, 5, 3", "7, 3, 5, 4", "7, 4, 5, 5"
    })
    void rejectsMovesWithoutChangingState(int fromRow, int fromCol, int toRow, int toCol) {
        assertRejected(new Game(), fromRow, fromCol, toRow, toCol);
    }

    @ParameterizedTest
    @CsvSource({"WHITE, 3, 3, 1, 2", "BLACK, 4, 3, 6, 2"})
    void capturesOpposingPieceForBothColors(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        Game game = prepareCapture(color);
        Piece target = game.getBoard().getPieceAt(toRow, toCol);
        assertNotNull(target);
        assertNotSame(color, target.getColor());

        assertTransfer(game, fromRow, fromCol, toRow, toCol, color == Color.WHITE ? Color.BLACK : Color.WHITE);

        assertEquals(31, countPieces(game.getBoard()));
    }

    @Test
    void resetAfterPlayRestoresStartingPosition() {
        Game game = new Game();
        Board initial = game.getBoard();
        Piece[][] starting = snapshot(initial);
        play(game, new int[][] {{7, 1, 5, 2}, {0, 1, 2, 2}, {5, 2, 3, 3}, {2, 2, 0, 1}, {3, 3, 1, 2}});
        assertEquals(31, countPieces(game.getBoard()));
        assertEquals(Color.BLACK, game.getActiveColor());

        game.startNewGame();

        assertNotSame(initial, game.getBoard());
        assertEquals(Color.WHITE, game.getActiveColor());
        assertEquals(32, countPieces(game.getBoard()));
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece actual = game.getBoard().getPieceAt(row, col);
                if (starting[row][col] == null) {
                    assertNull(actual);
                } else {
                    assertNotNull(actual);
                    assertEquals(starting[row][col].getType(), actual.getType());
                    assertEquals(starting[row][col].getColor(), actual.getColor());
                }
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"0", "2", "5", "7"})
    void selectsActiveSlidingPieces(int col) {
        Game game = new Game();

        assertTrue(game.canSelectPiece(7, col));
        assertFalse(game.canSelectPiece(0, col));
        assertTrue(game.tryMove(7, 1, 5, 2));
        assertTrue(game.canSelectPiece(0, col));
        assertFalse(game.canSelectPiece(7, col));
    }

    @Test
    void movesRookAfterKnightClearsPath() {
        Game game = new Game();
        play(game, new int[][] {{7, 1, 5, 2}, {0, 1, 2, 2}});

        assertTransfer(game, 7, 0, 7, 1, Color.BLACK);
    }

    @Test
    void bishopCapturesAfterKnightOpensDiagonal() {
        Game game = new Game();
        play(game, new int[][] {{7, 1, 5, 2}, {0, 1, 2, 2}, {5, 2, 3, 3}, {2, 2, 0, 1}, {3, 3, 1, 4}});
        assertRejected(game, 0, 5, 2, 3);

        assertTransfer(game, 0, 5, 1, 4, Color.WHITE);

        assertEquals(30, countPieces(game.getBoard()));
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "2, 4"})
    void rejectsBlockedSlidingMoves(int fromCol, int toCol) {
        assertRejected(new Game(), 7, fromCol, 5, toCol);
    }

    @Test
    void selectsOnlyActiveQueen() {
        Game game = new Game();

        assertTrue(game.canSelectPiece(7, 3));
        assertFalse(game.canSelectPiece(0, 3));
        assertTrue(game.tryMove(7, 1, 5, 0));
        assertTrue(game.canSelectPiece(0, 3));
        assertFalse(game.canSelectPiece(7, 3));
    }

    @Test
    void rejectsBlockedQueenMove() {
        assertRejected(new Game(), 7, 3, 5, 3);
    }

    @Test
    void queenCapturesAndMovesOnClearPaths() {
        Game game = new Game();
        play(game, new int[][] {
            {7, 1, 5, 0}, {0, 1, 2, 2},
            {5, 0, 3, 1}, {2, 2, 4, 3},
            {3, 1, 5, 0}, {4, 3, 6, 4}
        });
        Piece target = game.getBoard().getPieceAt(6, 4);
        assertNotNull(target);
        assertEquals(PieceType.KNIGHT, target.getType());
        assertEquals(Color.BLACK, target.getColor());

        assertTransfer(game, 7, 3, 6, 4, Color.BLACK);

        assertEquals(30, countPieces(game.getBoard()));
        assertTrue(game.tryMove(0, 6, 2, 5));
        assertTransfer(game, 6, 4, 5, 4, Color.BLACK);
        assertEquals(30, countPieces(game.getBoard()));
    }

    @ParameterizedTest
    @CsvSource({"0", "7"})
    void selectsOnlyActivePawnsOnFileBoundaries(int col) {
        Game game = new Game();
        assertTrue(game.canSelectPiece(6, col));
        assertFalse(game.canSelectPiece(1, col));

        assertTrue(game.tryMove(6, 3, 5, 3));

        assertTrue(game.canSelectPiece(1, col));
        assertFalse(game.canSelectPiece(6, col));
    }

    @Test
    void playsOrdinaryPawnMovesAndBlackCapture() {
        Game game = new Game();
        assertTransfer(game, 6, 0, 5, 0, Color.BLACK);
        assertTransfer(game, 1, 4, 3, 4, Color.WHITE);
        assertTransfer(game, 6, 3, 4, 3, Color.BLACK);
        assertTransfer(game, 3, 4, 4, 3, Color.WHITE);

        assertEquals(31, countPieces(game.getBoard()));
    }

    @Test
    void rejectsPawnMoveThatExposesOwnKing() {
        Game game = new Game();
        play(game, new int[][] {{6, 0, 5, 0}, {1, 4, 2, 4}, {5, 0, 4, 0}, {0, 5, 4, 1}});

        assertFalse(game.isInCheck());
        assertTrue(game.canSelectPiece(6, 3));
        assertTrue(new MovementValidator().isValidMovement(game.getBoard(), 6, 3, 5, 3));
        assertRejected(game, 6, 3, 5, 3);
    }

    private static Game prepareCapture(Color color) {
        Game game = new Game();
        if (color == Color.WHITE) {
            play(game, new int[][] {{7, 1, 5, 2}, {0, 1, 2, 2}, {5, 2, 3, 3}, {2, 2, 0, 1}});
        } else {
            play(game, new int[][] {{7, 1, 5, 2}, {0, 1, 2, 2}, {5, 2, 7, 1}, {2, 2, 4, 3}, {7, 1, 5, 2}});
        }
        return game;
    }

    private static void play(Game game, int[][] moves) {
        for (int[] move : moves) {
            assertTrue(game.tryMove(move[0], move[1], move[2], move[3]));
        }
    }

    private static void assertRejected(Game game, int fromRow, int fromCol, int toRow, int toCol) {
        Piece[][] before = snapshot(game.getBoard());
        Color active = game.getActiveColor();
        Board board = game.getBoard();

        assertFalse(game.tryMove(fromRow, fromCol, toRow, toCol));

        assertSame(board, game.getBoard());
        assertEquals(active, game.getActiveColor());
        assertUnchangedExcept(game.getBoard(), before, -1, -1, -1, -1);
    }

    private static void assertTransfer(Game game, int fromRow, int fromCol, int toRow, int toCol, Color next) {
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertTrue(game.tryMove(fromRow, fromCol, toRow, toCol));

        assertSame(board, game.getBoard());
        assertNull(board.getPieceAt(fromRow, fromCol));
        assertSame(before[fromRow][fromCol], board.getPieceAt(toRow, toCol));
        assertEquals(next, game.getActiveColor());
        assertUnchangedExcept(board, before, fromRow, fromCol, toRow, toCol);
    }

    private static void assertUnchangedExcept(Board board, Piece[][] before,
                                             int fromRow, int fromCol, int toRow, int toCol) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if ((row != fromRow || col != fromCol) && (row != toRow || col != toCol)) {
                    assertSame(before[row][col], board.getPieceAt(row, col));
                }
            }
        }
    }

    private static Piece[][] snapshot(Board board) {
        Piece[][] pieces = new Piece[8][8];
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                pieces[row][col] = board.getPieceAt(row, col);
            }
        }
        return pieces;
    }

    private static int countPieces(Board board) {
        int count = 0;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (board.getPieceAt(row, col) != null) {
                    count++;
                }
            }
        }
        return count;
    }
}
