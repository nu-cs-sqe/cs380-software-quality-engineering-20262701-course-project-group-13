package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEnPassantTest {
    @ParameterizedTest
    @CsvSource({"WHITE, 4, 3", "WHITE, 4, 5", "WHITE, 1, 0", "BLACK, 4, 3", "BLACK, 4, 5", "BLACK, 6, 7"})
    void capturesAfterDoubleAdvance(Color color, int pawnFile, int capturedFile) {
        Game game = readyToCapture(color, pawnFile, capturedFile);
        int sourceRank = color == Color.WHITE ? 3 : 4;
        int targetRank = color == Color.WHITE ? 2 : 5;

        assertCapture(game, sourceRank, pawnFile, targetRank, capturedFile);
    }

    @Test
    void rejectsAfterSingleAdvance() {
        Game game = new Game();
        play(game, new int[][] {{6, 4, 4, 4}, {1, 3, 2, 3}, {4, 4, 3, 4}, {2, 3, 3, 3}});

        assertRejected(game, 3, 4, 2, 3);
    }

    @Test
    void expiresAfterAnotherTurn() {
        Game game = readyToCapture(Color.WHITE, 4, 3);
        play(game, new int[][] {{7, 6, 5, 5}, {0, 1, 2, 2}});

        assertRejected(game, 3, 4, 2, 3);
    }

    @Test
    void castlingClearsOpportunity() {
        Game game = new Game();
        play(game, new int[][] {
            {7, 6, 5, 5}, {1, 2, 3, 2}, {6, 4, 4, 4}, {3, 2, 4, 2},
            {7, 5, 6, 4}, {1, 7, 2, 7}, {4, 4, 3, 4}, {1, 3, 3, 3}
        });

        assertTrue(game.tryMove(7, 4, 7, 6));
        assertEquals(Color.BLACK, game.getActiveColor());
        assertRejected(game, 4, 2, 5, 3);
    }

    @Test
    void replacesOpportunityWithNewDoubleAdvance() {
        Game game = readyToCapture(Color.WHITE, 4, 3);
        play(game, new int[][] {{7, 6, 5, 5}, {1, 5, 3, 5}});

        assertRejected(game, 3, 4, 2, 3);
        assertCapture(game, 3, 4, 2, 5);
    }

    @Test
    void rejectsWrongGeometryWithoutConsumingOpportunity() {
        Game game = readyToCapture(Color.WHITE, 4, 3);
        Board board = game.getBoard();
        board.movePiece(6, 1, 3, 1);
        board.movePiece(6, 2, 4, 2);

        assertRejected(game, 4, 2, 2, 3);
        assertRejected(game, 3, 4, 1, 3);
        assertRejected(game, 3, 1, 2, 3);
        assertRejected(game, 3, 4, 2, -1);
        assertCapture(game, 3, 4, 2, 3);
    }

    @ParameterizedTest
    @CsvSource({"7, 5, 3, 4", "0, 1, 2, 3"})
    void leavesAdjacentPawnDuringOrdinaryMoveOrCapture(int fromRow, int fromCol, int toRow, int toCol) {
        Game game = readyToCapture(Color.WHITE, 4, 3);
        Board board = game.getBoard();
        board.movePiece(fromRow, fromCol, toRow, toCol);
        Piece adjacentPawn = board.getPieceAt(3, 3);
        Piece mover = board.getPieceAt(3, 4);

        assertTrue(game.tryMove(3, 4, 2, 3));
        assertSame(mover, board.getPieceAt(2, 3));
        assertSame(adjacentPawn, board.getPieceAt(3, 3));
        assertNull(board.getPieceAt(3, 4));
        assertEquals(Color.BLACK, game.getActiveColor());
    }

    @Test
    void rejectsExposingOwnKing() {
        Game game = readyToCapture(Color.WHITE, 4, 3);
        Board board = game.getBoard();
        // The pawns on d5 and e5 both sit between the rook on a5 and king on h5.
        board.movePiece(0, 0, 3, 0);
        board.movePiece(7, 4, 3, 7);

        assertFalse(game.isInCheck());
        assertRejected(game, 3, 4, 2, 3);
    }

    @Test
    void removesPawnThatGivesCheck() {
        Game game = readyToCapture(Color.WHITE, 4, 3);
        game.getBoard().movePiece(7, 4, 4, 4);

        assertTrue(game.isInCheck());
        assertCapture(game, 3, 4, 2, 3);
    }

    @Test
    void resetClearsOpportunity() {
        Game game = readyToCapture(Color.WHITE, 4, 3);
        game.startNewGame();
        Board board = game.getBoard();
        board.movePiece(6, 4, 3, 4);
        board.movePiece(1, 3, 3, 3);
        board.movePiece(6, 0, 3, 0);

        assertRejected(game, 3, 4, 2, 3);
        assertRejected(game, 3, 0, 2, -1);
    }

    private static Game readyToCapture(Color color, int pawnFile, int capturedFile) {
        Game game = new Game();
        if (color == Color.WHITE) {
            play(game, new int[][] {{6, pawnFile, 4, pawnFile}, {1, 7, 2, 7},
                {4, pawnFile, 3, pawnFile}, {1, capturedFile, 3, capturedFile}});
        } else {
            play(game, new int[][] {{6, 0, 5, 0}, {1, pawnFile, 3, pawnFile}, {5, 0, 4, 0},
                {3, pawnFile, 4, pawnFile}, {6, capturedFile, 4, capturedFile}});
        }
        return game;
    }

    private static void play(Game game, int[][] moves) {
        for (int[] move : moves) {
            assertTrue(game.tryMove(move[0], move[1], move[2], move[3]));
        }
    }

    private static void assertCapture(Game game, int fromRow, int fromCol, int toRow, int toCol) {
        Board board = game.getBoard();
        Color mover = game.getActiveColor();
        Piece[][] before = snapshot(board);
        assertEquals(PieceType.PAWN, before[fromRow][toCol].getType());
        assertNull(before[toRow][toCol]);

        assertTrue(game.tryMove(fromRow, fromCol, toRow, toCol));

        assertSame(board, game.getBoard());
        assertSame(before[fromRow][fromCol], board.getPieceAt(toRow, toCol));
        assertNull(board.getPieceAt(fromRow, fromCol));
        assertNull(board.getPieceAt(fromRow, toCol));
        assertEquals(mover == Color.WHITE ? Color.BLACK : Color.WHITE, game.getActiveColor());
        assertUnchangedOutsideCapture(board, before, fromRow, fromCol, toRow, toCol);
    }

    private static void assertRejected(Game game, int fromRow, int fromCol, int toRow, int toCol) {
        Board board = game.getBoard();
        Color mover = game.getActiveColor();
        Piece[][] before = snapshot(board);

        assertFalse(game.tryMove(fromRow, fromCol, toRow, toCol));

        assertSame(board, game.getBoard());
        assertEquals(mover, game.getActiveColor());
        assertUnchangedOutsideCapture(board, before, -1, -1, -1, -1);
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

    private static void assertUnchangedOutsideCapture(Board board, Piece[][] before,
                                                      int fromRow, int fromCol, int toRow, int toCol) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                boolean sourceOrCaptured = row == fromRow && (col == fromCol || col == toCol);
                if (!sourceOrCaptured && (row != toRow || col != toCol)) {
                    assertSame(before[row][col], board.getPieceAt(row, col));
                }
            }
        }
    }
}
