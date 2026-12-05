package domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;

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

    private BoardStub boardWithQueen(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.QUEEN, color));
        return board;
    }
}
