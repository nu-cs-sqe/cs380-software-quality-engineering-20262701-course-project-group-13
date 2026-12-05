package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BishopMovementTest {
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

    private BoardStub boardWithBishop(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.BISHOP, color));

        return board;
    }
}
