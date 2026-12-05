package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QueenMovementTest {
    private final MovementValidator validator = new MovementValidator();

    @ParameterizedTest
    @CsvSource({
        "3, 3",
        "4, 5",
        "5, 4",
        "5, 6",
        "6, 5"
    })
    void rejectsInvalidQueenDisplacement(int toRow, int toCol) {
        BoardStub board = boardWithQueen(Color.WHITE, 3, 3);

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
    void acceptsAdjacentQueenMoves(Color color, int toRow, int toCol) {
        BoardStub board = boardWithQueen(color, 3, 3);

        assertTrue(validator.isValidMovement(board, 3, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 1, 1, 1, 3",
        "BLACK, 1, 1, 3, 3",
        "WHITE, 3, 4, 0, 4",
        "BLACK, 5, 1, 1, 5",
        "WHITE, 2, 6, 2, 1",
        "BLACK, 0, 1, 6, 7"
    })
    void acceptsIntermediateQueenMoves(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithQueen(color, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 0, 3, 7, 3",
        "BLACK, 7, 3, 0, 3",
        "WHITE, 3, 0, 3, 7",
        "BLACK, 3, 7, 3, 0",
        "WHITE, 0, 0, 7, 7",
        "BLACK, 0, 7, 7, 0",
        "WHITE, 7, 0, 0, 7",
        "BLACK, 7, 7, 0, 0"
    })
    void acceptsFullBoardQueenMoves(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithQueen(color, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "-1, 3, 1, 3",
        "6, 8, 5, 7"
    })
    void rejectsOutOfBoundsQueenSource(int fromRow, int fromCol, int toRow, int toCol) {
        assertFalse(validator.isValidMovement(new BoardStub(), fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 3, 1, 3, -1",
        "BLACK, 6, 5, 8, 7"
    })
    void rejectsOutOfBoundsQueenDestination(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithQueen(color, fromRow, fromCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @Test
    void rejectsEmptyQueenSource() {
        assertFalse(validator.isValidMovement(new BoardStub(), 3, 3, 4, 4));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 1, 3, 3, 3, WHITE, 2, 3",
        "WHITE, 7, 3, 0, 3, BLACK, 6, 3",
        "WHITE, 3, 0, 3, 7, BLACK, 3, 3",
        "BLACK, 1, 1, 3, 3, WHITE, 2, 2",
        "WHITE, 7, 7, 0, 0, WHITE, 4, 4"
    })
    void rejectsQueenWithSingleBlocker(Color queenColor, int fromRow, int fromCol, int toRow, int toCol,
                                       Color blockerColor, int blockerRow, int blockerCol) {
        BoardStub board = boardWithQueen(queenColor, fromRow, fromCol);
        placePawn(board, blockerColor, blockerRow, blockerCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 3, 6, 3, 2, BLACK, 3, 3",
        "BLACK, 6, 1, 3, 4, WHITE, 4, 3"
    })
    void rejectsQueenBlockedOpposingDestination(Color queenColor, int fromRow, int fromCol, int toRow, int toCol,
                                                Color targetColor, int blockerRow, int blockerCol) {
        BoardStub board = boardWithQueen(queenColor, fromRow, fromCol);
        placePawn(board, Color.WHITE, blockerRow, blockerCol);
        placePawn(board, targetColor, toRow, toCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @Test
    void rejectsQueenWithMultipleBlockers() {
        BoardStub board = boardWithQueen(Color.WHITE, 0, 7);
        placePawn(board, Color.WHITE, 1, 6);
        placePawn(board, Color.BLACK, 4, 3);

        assertFalse(validator.isValidMovement(board, 0, 7, 7, 0));
    }

    private void placePawn(BoardStub board, Color color, int row, int col) {
        board.place(row, col, new Piece(PieceType.PAWN, color));
    }

    private BoardStub boardWithQueen(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.QUEEN, color));
        return board;
    }
}
