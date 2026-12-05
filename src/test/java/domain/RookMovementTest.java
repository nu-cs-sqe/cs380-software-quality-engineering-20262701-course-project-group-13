package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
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

    @ParameterizedTest
    @CsvSource({
        "0, 0, 7, 0",
        "7, 0, 0, 0",
        "0, 0, 0, 7",
        "0, 7, 0, 0",
        "7, 7, 0, 7",
        "0, 7, 7, 7",
        "7, 7, 7, 0",
        "7, 0, 7, 7",
        "3, 0, 3, 7",
        "3, 7, 3, 0",
        "0, 3, 7, 3",
        "7, 3, 0, 3"
    })
    void acceptsFullBoardRookMoves(int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithRook(Color.WHITE, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "-1, 3, 3, 3",
        "8, 3, 3, 3",
        "3, -1, 3, 3",
        "3, 8, 3, 3"
    })
    void rejectsRookOutOfBoundsSource(int fromRow, int fromCol, int toRow, int toCol) {
        assertFalse(validator.isValidMovement(new BoardStub(), fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "0, 3, -1, 3",
        "7, 3, 8, 3",
        "3, 0, 3, -1",
        "3, 7, 3, 8"
    })
    void rejectsRookOutOfBoundsDestination(int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithRook(Color.WHITE, fromRow, fromCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @Test
    void rejectsRookSameSquare() {
        BoardStub board = boardWithRook(Color.WHITE, 3, 3);

        assertFalse(validator.isValidMovement(board, 3, 3, 3, 3));
    }

    @ParameterizedTest
    @CsvSource({
        "3, 3, 4, 4",
        "3, 3, 2, 2",
        "3, 3, 5, 5",
        "3, 3, 6, 0",
        "0, 0, 7, 7"
    })
    void rejectsRookDiagonalMoves(int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithRook(Color.WHITE, fromRow, fromCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "5, 4",
        "4, 5",
        "1, 2",
        "2, 1"
    })
    void rejectsRookKnightDisplacements(int toRow, int toCol) {
        BoardStub board = boardWithRook(Color.WHITE, 3, 3);

        assertFalse(validator.isValidMovement(board, 3, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "6, 4",
        "7, 0"
    })
    void rejectsRookOtherNonStraightMoves(int toRow, int toCol) {
        BoardStub board = boardWithRook(Color.WHITE, 3, 3);

        assertFalse(validator.isValidMovement(board, 3, 3, toRow, toCol));
    }

    private BoardStub boardWithRook(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.ROOK, color));

        return board;
    }
}
