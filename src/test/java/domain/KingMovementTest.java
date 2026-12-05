package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KingMovementTest {
    private static final int BOARD_SIZE = 8;

    private final MovementValidator validator = new MovementValidator();

    @ParameterizedTest
    @CsvSource({
        "3, 3",
        "3, 5",
        "5, 3",
        "5, 5",
        "4, 5",
        "5, 4",
        "3, 6",
        "6, 3",
        "6, 6",
        "5, 6"
    })
    void rejectsInvalidKingDisplacement(int toRow, int toCol) {
        BoardStub board = boardWithKing(Color.WHITE, 3, 3);

        assertFalse(validator.isValidMovement(board, 3, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 4, 3",
        "BLACK, 2, 3",
        "WHITE, 3, 4",
        "BLACK, 3, 2",
        "WHITE, 4, 4",
        "BLACK, 4, 2",
        "WHITE, 2, 4",
        "BLACK, 2, 2"
    })
    void acceptsAdjacentKingMoves(Color color, int toRow, int toCol) {
        BoardStub board = boardWithKing(color, 3, 3);

        assertTrue(validator.isValidMovement(board, 3, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 0, 0, 0, 1",
        "BLACK, 0, 7, 1, 6",
        "WHITE, 7, 0, 6, 0",
        "BLACK, 7, 7, 6, 6",
        "BLACK, 0, 3, 1, 3",
        "WHITE, 6, 4, 7, 4"
    })
    void acceptsKingEdgeAndCornerMoves(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithKing(color, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "-1, 3, 0, 3",
        "6, 8, 5, 7"
    })
    void rejectsOutOfBoundsKingSource(int fromRow, int fromCol, int toRow, int toCol) {
        assertFalse(validator.isValidMovement(new BoardStub(), fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "BLACK, 0, 3, -1, 3",
        "WHITE, 6, 7, 7, 8"
    })
    void rejectsOutOfBoundsKingDestination(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithKing(color, fromRow, fromCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @Test
    void rejectsEmptyKingSource() {
        assertFalse(validator.isValidMovement(new BoardStub(), 3, 3, 4, 4));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 4, 3",
        "BLACK, 2, 2"
    })
    void acceptsKingMoveWithoutChangingBoard(Color color, int toRow, int toCol) {
        BoardStub board = boardWithKing(color, 3, 3);
        Piece[][] before = snapshot(board);

        assertTrue(validator.isValidMovement(board, 3, 3, toRow, toCol));
        assertBoardUnchanged(board, before);
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 3, 4",
        "BLACK, 4, 2"
    })
    void rejectsKingFriendlyDestination(Color color, int toRow, int toCol) {
        BoardStub board = boardWithKing(color, 3, 3);
        board.place(toRow, toCol, new Piece(PieceType.PAWN, color));
        Piece[][] before = snapshot(board);

        assertFalse(validator.isValidMovement(board, 3, 3, toRow, toCol));
        assertBoardUnchanged(board, before);
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, BLACK, 4, 4",
        "BLACK, WHITE, 2, 3"
    })
    void acceptsKingOpposingDestination(Color kingColor, Color targetColor, int toRow, int toCol) {
        BoardStub board = boardWithKing(kingColor, 3, 3);
        board.place(toRow, toCol, new Piece(PieceType.PAWN, targetColor));
        Piece[][] before = snapshot(board);

        assertTrue(validator.isValidMovement(board, 3, 3, toRow, toCol));
        assertBoardUnchanged(board, before);
    }

    private Piece[][] snapshot(BoardStub board) {
        Piece[][] pieces = new Piece[BOARD_SIZE][BOARD_SIZE];
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                pieces[row][col] = board.getPieceAt(row, col);
            }
        }
        return pieces;
    }

    private void assertBoardUnchanged(BoardStub board, Piece[][] before) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                assertSame(before[row][col], board.getPieceAt(row, col), "Changed square (" + row + ", " + col + ")");
            }
        }
    }

    private BoardStub boardWithKing(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.KING, color));
        return board;
    }
}
