package domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    private BoardStub boardWithKing(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.KING, color));
        return board;
    }
}
