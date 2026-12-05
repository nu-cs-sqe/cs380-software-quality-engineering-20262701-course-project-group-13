package domain;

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

    private BoardStub boardWithBishop(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.BISHOP, color));

        return board;
    }
}
