package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BishopMovementTest {
    private static final int BOARD_SIZE = 8;
    private final MovementValidator validator = new MovementValidator();

    @ParameterizedTest
    @CsvSource({
        "3, 3",
        "3, 4",
        "4, 3",
        "3, 6",
        "6, 3",
        "4, 5",
        "5, 4",
        "5, 6",
        "6, 5"
    })
    void rejectsInvalidBishopDisplacement(int toRow, int toCol) {
        BoardStub board = boardWithBishop(Color.WHITE, 3, 3);

        assertFalse(validator.isValidMovement(board, 3, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 4, 4",
        "WHITE, 4, 2",
        "BLACK, 2, 4",
        "BLACK, 2, 2"
    })
    void acceptsAdjacentBishopMoves(Color color, int toRow, int toCol) {
        BoardStub board = boardWithBishop(color, 3, 3);

        assertTrue(validator.isValidMovement(board, 3, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 1, 1, 3, 3",
        "BLACK, 1, 6, 4, 3",
        "WHITE, 6, 1, 2, 5",
        "BLACK, 6, 6, 1, 1",
        "WHITE, 0, 1, 6, 7"
    })
    void acceptsIntermediateBishopMoves(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithBishop(color, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 0, 0, 7, 7",
        "BLACK, 0, 7, 7, 0",
        "WHITE, 7, 0, 0, 7",
        "BLACK, 7, 7, 0, 0"
    })
    void acceptsFullBoardBishopMoves(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithBishop(color, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "-1, 2, 0, 3",
        "6, 8, 5, 7"
    })
    void rejectsOutOfBoundsBishopSource(int fromRow, int fromCol, int toRow, int toCol) {
        assertFalse(validator.isValidMovement(new BoardStub(), fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 1, 2, -1, 0",
        "BLACK, 6, 6, 8, 8",
        "WHITE, 3, 1, 1, -1"
    })
    void rejectsOutOfBoundsBishopDestination(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithBishop(color, fromRow, fromCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @Test
    void rejectsEmptyBishopSource() {
        assertFalse(validator.isValidMovement(new BoardStub(), 3, 3, 4, 4));
    }

    @ParameterizedTest
    @CsvSource({
        "1, 1, 3, 3, 2, 2, WHITE",
        "1, 6, 4, 3, 2, 5, BLACK",
        "6, 1, 3, 4, 5, 2, WHITE",
        "6, 6, 3, 3, 4, 4, BLACK",
        "0, 0, 7, 7, 1, 1, BLACK",
        "0, 7, 7, 0, 3, 4, WHITE",
        "7, 0, 0, 7, 1, 6, BLACK"
    })
    void rejectsBishopWithSingleBlocker(int fromRow, int fromCol, int toRow, int toCol,
                                        int blockerRow, int blockerCol, Color blockerColor) {
        BoardStub board = boardWithBishop(Color.WHITE, fromRow, fromCol);
        placePawn(board, blockerColor, blockerRow, blockerCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @Test
    void rejectsBishopWithMultipleBlockers() {
        BoardStub board = boardWithBishop(Color.WHITE, 7, 7);
        placePawn(board, Color.WHITE, 5, 5);
        placePawn(board, Color.BLACK, 2, 2);

        assertFalse(validator.isValidMovement(board, 7, 7, 0, 0));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, BLACK, 1, 1, 4, 4, 2, 2",
        "BLACK, WHITE, 6, 6, 3, 3, 4, 4"
    })
    void rejectsBishopBlockedOpposingDestination(Color bishopColor, Color targetColor,
                                                 int fromRow, int fromCol, int toRow, int toCol,
                                                 int blockerRow, int blockerCol) {
        BoardStub board = boardWithBishop(bishopColor, fromRow, fromCol);
        placePawn(board, targetColor, toRow, toCol);
        placePawn(board, Color.WHITE, blockerRow, blockerCol);
        Piece[][] before = snapshot(board);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
        assertBoardUnchanged(board, before);
    }

    @Test
    void acceptsBishopWithPiecesOutsidePath() {
        BoardStub board = boardWithBishop(Color.WHITE, 1, 1);
        placePawn(board, Color.WHITE, 0, 0);
        placePawn(board, Color.BLACK, 5, 5);
        placePawn(board, Color.BLACK, 2, 3);

        assertTrue(validator.isValidMovement(board, 1, 1, 4, 4));
    }

    @Test
    void acceptsBishopWithPiecesBesideBothAxes() {
        BoardStub board = boardWithBishop(Color.BLACK, 5, 2);
        placePawn(board, Color.WHITE, 4, 2);
        placePawn(board, Color.WHITE, 5, 3);

        assertTrue(validator.isValidMovement(board, 5, 2, 2, 5));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 1, 1, 4, 4",
        "BLACK, 5, 5, 2, 2"
    })
    void acceptsBishopMoveWithoutChangingBoard(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithBishop(color, fromRow, fromCol);
        Piece[][] before = snapshot(board);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
        assertBoardUnchanged(board, before);
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 3, 3, 4, 4",
        "BLACK, 5, 5, 2, 2"
    })
    void rejectsBishopFriendlyDestination(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithBishop(color, fromRow, fromCol);
        placePawn(board, color, toRow, toCol);
        Piece[][] before = snapshot(board);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
        assertBoardUnchanged(board, before);
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, BLACK, 3, 3, 4, 2",
        "BLACK, WHITE, 7, 0, 0, 7"
    })
    void acceptsBishopOpposingDestination(Color bishopColor, Color targetColor,
                                         int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithBishop(bishopColor, fromRow, fromCol);
        placePawn(board, targetColor, toRow, toCol);
        Piece[][] before = snapshot(board);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
        assertBoardUnchanged(board, before);
    }

    private void placePawn(BoardStub board, Color color, int row, int col) {
        board.place(row, col, new Piece(PieceType.PAWN, color));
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

    private BoardStub boardWithBishop(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.BISHOP, color));

        return board;
    }
}
