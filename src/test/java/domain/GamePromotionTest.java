package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GamePromotionTest {
    @ParameterizedTest
    @CsvSource({
        "WHITE, false, QUEEN", "WHITE, false, ROOK", "WHITE, false, BISHOP", "WHITE, false, KNIGHT",
        "WHITE, true, QUEEN", "WHITE, true, ROOK", "WHITE, true, BISHOP", "WHITE, true, KNIGHT",
        "BLACK, false, QUEEN", "BLACK, false, ROOK", "BLACK, false, BISHOP", "BLACK, false, KNIGHT",
        "BLACK, true, QUEEN", "BLACK, true, ROOK", "BLACK, true, BISHOP", "BLACK, true, KNIGHT"
    })
    void promotesOnAdvanceOrCapture(Color color, boolean capture, PieceType choice) {
        Game game = readyToPromote(color);
        int source = color == Color.WHITE ? 1 : 6;
        int destination = color == Color.WHITE ? 0 : 7;
        int file = capture ? 0 : 1;
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertTrue(game.requiresPromotion(source, 1, destination, file));
        assertUnchangedExcept(board, before, -1, -1, -1, -1);
        assertEquals(color, game.getActiveColor());

        assertTrue(game.tryMove(source, 1, destination, file, choice));
        assertSame(board, game.getBoard());
        assertNull(board.getPieceAt(source, 1));
        assertEquals(choice, board.getPieceAt(destination, file).getType());
        assertEquals(color, board.getPieceAt(destination, file).getColor());
        assertEquals(color == Color.WHITE ? Color.BLACK : Color.WHITE, game.getActiveColor());
        assertUnchangedExcept(board, before, source, 1, destination, file);
    }

    @ParameterizedTest
    @NullSource
    @EnumSource(value = PieceType.class, names = {"PAWN", "KING"})
    void rejectsMissingAndInvalidChoices(PieceType choice) {
        Game game = readyToPromote(Color.WHITE);
        assertTrue(game.requiresPromotion(1, 1, 0, 1));
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertFalse(game.tryMove(1, 1, 0, 1));
        assertFalse(game.tryMove(1, 1, 0, 1, choice));
        assertEquals(Color.WHITE, game.getActiveColor());
        assertUnchangedExcept(board, before, -1, -1, -1, -1);
    }

    @ParameterizedTest
    @CsvSource({"6, 4, 5, 4", "7, 1, 5, 2"})
    void rejectsChoicesForOrdinaryMoves(int fromRow, int fromCol, int toRow, int toCol) {
        assertCannotPromote(new Game(), fromRow, fromCol, toRow, toCol);
    }

    @Test
    void movesNonPawnOntoLastRankWithoutChoice() {
        Game game = new Game();
        Board board = game.getBoard();
        board.movePiece(7, 1, 2, 0);
        Piece knight = board.getPieceAt(2, 0);

        assertCannotPromote(game, 2, 0, 0, 1);
        assertTrue(game.tryMove(2, 0, 0, 1));
        assertSame(knight, board.getPieceAt(0, 1));
    }

    @ParameterizedTest
    @CsvSource({"1, 1, -1, 1", "1, 1, 0, 1", "6, 7, 7, 6"})
    void rejectsIllegalPromotionMoves(int fromRow, int fromCol, int toRow, int toCol) {
        Game game = new Game();
        game.getBoard().movePiece(6, 1, 1, 1);
        game.getBoard().movePiece(1, 7, 6, 7);

        assertCannotPromote(game, fromRow, fromCol, toRow, toCol);
    }

    @Test
    void rejectsPromotionThatExposesOwnKing() {
        Game game = readyToPromote(Color.WHITE);
        game.getBoard().movePiece(7, 4, 2, 0);

        assertFalse(game.isInCheck());
        assertCannotPromote(game, 1, 1, 0, 1);
    }

    @Test
    void promotedPieceCanGiveCheck() {
        Game game = readyToPromote(Color.WHITE);
        Board board = game.getBoard();
        board.movePiece(0, 2, 2, 1);
        board.movePiece(0, 3, 2, 2);

        assertTrue(game.tryMove(1, 1, 0, 1, PieceType.ROOK));
        assertEquals(Color.BLACK, game.getActiveColor());
        assertTrue(game.isInCheck());
    }

    private static Game readyToPromote(Color color) {
        Game game = new Game();
        Board board = game.getBoard();
        if (color == Color.WHITE) {
            board.movePiece(6, 1, 1, 1);
            board.movePiece(0, 1, 2, 2);
        } else {
            assertTrue(game.tryMove(7, 1, 5, 2));
            board.movePiece(1, 1, 6, 1);
        }
        return game;
    }

    private static void assertCannotPromote(Game game, int fromRow, int fromCol, int toRow, int toCol) {
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);
        Color color = game.getActiveColor();

        assertFalse(game.requiresPromotion(fromRow, fromCol, toRow, toCol));
        assertFalse(game.tryMove(fromRow, fromCol, toRow, toCol, PieceType.QUEEN));
        assertSame(board, game.getBoard());
        assertEquals(color, game.getActiveColor());
        assertUnchangedExcept(board, before, -1, -1, -1, -1);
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
}
