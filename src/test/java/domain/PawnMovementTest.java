package domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PawnMovementTest {
    private final MovementValidator validator = new MovementValidator();

    @ParameterizedTest
    @CsvSource({
        "WHITE, 6, 3, 5, 3",
        "WHITE, 4, 3, 3, 3",
        "BLACK, 1, 3, 2, 3",
        "BLACK, 4, 3, 5, 3"
    })
    void acceptsSingleSquareForwardMoves(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 4, 3, 5, 3",
        "BLACK, 4, 3, 3, 3",
        "WHITE, 4, 3, 6, 3",
        "BLACK, 4, 3, 2, 3"
    })
    void rejectsBackwardPawnMoves(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, fromRow, fromCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE",
        "BLACK"
    })
    void rejectsPawnSameSquare(Color color) {
        BoardStub board = boardWithPawn(color, 4, 3);

        assertFalse(validator.isValidMovement(board, 4, 3, 4, 3));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 4, 4",
        "BLACK, 4, 2"
    })
    void rejectsHorizontalPawnMoves(Color color, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, 4, 3);

        assertFalse(validator.isValidMovement(board, 4, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 6, 3, 3, 3",
        "BLACK, 1, 3, 4, 3"
    })
    void rejectsPawnThreeSquareAdvance(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, fromRow, fromCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 2, 4",
        "BLACK, 6, 2"
    })
    void rejectsPawnKnightDisplacements(Color color, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, 4, 3);

        assertFalse(validator.isValidMovement(board, 4, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, WHITE, PAWN, 6, 3, 5, 3",
        "WHITE, BLACK, PAWN, 6, 3, 5, 3",
        "BLACK, BLACK, PAWN, 1, 3, 2, 3",
        "BLACK, WHITE, PAWN, 1, 3, 2, 3",
        "WHITE, WHITE, PAWN, 4, 3, 3, 3",
        "WHITE, BLACK, PAWN, 4, 3, 3, 3",
        "BLACK, BLACK, PAWN, 4, 3, 5, 3",
        "BLACK, WHITE, PAWN, 4, 3, 5, 3",
        "WHITE, BLACK, KING, 4, 3, 3, 3",
        "BLACK, WHITE, ROOK, 4, 3, 5, 3"
    })
    void rejectsPawnForwardOntoPiece(Color pawnColor, Color targetColor, PieceType targetType,
                                     int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(pawnColor, fromRow, fromCol);
        board.place(toRow, toCol, new Piece(targetType, targetColor));

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 6, 3, 4, 3",
        "BLACK, 1, 3, 3, 3"
    })
    void acceptsPawnDoubleAdvanceFromStartingRow(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 5, 3, 3, 3",
        "WHITE, 7, 3, 5, 3",
        "BLACK, 0, 3, 2, 3",
        "BLACK, 2, 3, 4, 3",
        "WHITE, 1, 3, 3, 3",
        "BLACK, 6, 3, 4, 3"
    })
    void rejectsPawnDoubleAdvanceOutsideStartingRow(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, fromRow, fromCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    private BoardStub boardWithPawn(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.PAWN, color));

        return board;
    }
}
