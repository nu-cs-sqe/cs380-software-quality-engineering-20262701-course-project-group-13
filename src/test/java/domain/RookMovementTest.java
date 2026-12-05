package domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertTrue;

class RookMovementTest {
    private final MovementValidator validator = new MovementValidator();

    @ParameterizedTest
    @CsvSource({
        "3, 3, 4, 3",
        "3, 3, 2, 3",
        "3, 3, 3, 4",
        "3, 3, 3, 2",
        "0, 0, 0, 1",
        "7, 7, 6, 7"
    })
    void acceptsAdjacentRookMoves(int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithRook(Color.WHITE, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "3, 3, 5, 3",
        "3, 3, 3, 5",
        "3, 3, 6, 3",
        "3, 3, 0, 3",
        "3, 3, 3, 6",
        "3, 3, 3, 0",
        "0, 0, 6, 0",
        "7, 7, 7, 1"
    })
    void acceptsIntermediateDistanceRookMoves(int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithRook(Color.WHITE, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    private BoardStub boardWithRook(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.ROOK, color));

        return board;
    }
}
