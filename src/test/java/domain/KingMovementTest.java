package domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;

class KingMovementTest {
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

    private BoardStub boardWithKing(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.KING, color));
        return board;
    }
}
