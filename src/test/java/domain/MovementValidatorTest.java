package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MovementValidatorTest {
    private final MovementValidator validator = new MovementValidator();

    @ParameterizedTest
    @CsvSource({
        "-1, 3, 1, 4",
        "8, 3, 6, 4",
        "3, -1, 4, 1",
        "3, 8, 4, 6"
    })
    void rejectsOutOfBoundsSource(int fromRow, int fromCol, int toRow, int toCol) {
        assertFalse(validator.isValidMovement(new BoardStub(), fromRow, fromCol, toRow, toCol));
    }

    @Test
    void acceptsKnightDirections() {
        BoardStub board = new BoardStub();
        board.place(3, 3, new Piece(PieceType.KNIGHT, Color.WHITE));

        assertTrue(validator.isValidMovement(board, 3, 3, 5, 4));
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, 1, 2",
        "7, 7, 6, 5"
    })
    void acceptsInBoundsEdgeAndCornerMoves(int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = new BoardStub();
        board.place(fromRow, fromCol, new Piece(PieceType.KNIGHT, Color.WHITE));

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "1, 3, -1, 4",
        "6, 3, 8, 4",
        "3, 1, 4, -1",
        "3, 6, 4, 8"
    })
    void rejectsOutOfBoundsDestination(int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = new BoardStub();
        board.place(fromRow, fromCol, new Piece(PieceType.KNIGHT, Color.WHITE));

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @Test
    void rejectsEmptySource() {
        assertFalse(validator.isValidMovement(new BoardStub(), 3, 3, 5, 4));
    }

    private static final class BoardStub extends Board {
        private final Piece[][] pieces = new Piece[8][8];

        private void place(int row, int col, Piece piece) {
            pieces[row][col] = piece;
        }

        @Override
        public Piece getPieceAt(int row, int col) {
            return pieces[row][col];
        }

        @Override
        public void setupStartingPosition() {
            throw new AssertionError("Validation must not set up the board");
        }
    }
}
