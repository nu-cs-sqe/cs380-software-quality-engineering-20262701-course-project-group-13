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

    @ParameterizedTest
    @CsvSource(nullValues = "NONE", value = {
        "WHITE, 6, 4, WHITE, NONE",
        "WHITE, 6, 4, BLACK, NONE",
        "WHITE, 6, 4, NONE, WHITE",
        "WHITE, 6, 4, NONE, BLACK",
        "WHITE, 6, 4, WHITE, WHITE",
        "WHITE, 6, 4, WHITE, BLACK",
        "WHITE, 6, 4, BLACK, WHITE",
        "WHITE, 6, 4, BLACK, BLACK",
        "BLACK, 1, 3, BLACK, NONE",
        "BLACK, 1, 3, WHITE, NONE",
        "BLACK, 1, 3, NONE, BLACK",
        "BLACK, 1, 3, NONE, WHITE",
        "BLACK, 1, 3, BLACK, BLACK"
    })
    void rejectsBlockedPawnDoubleAdvance(Color pawnColor, int fromRow, int toRow,
                                         Color intermediateColor, Color destinationColor) {
        BoardStub board = boardWithPawn(pawnColor, fromRow, 3);
        if (intermediateColor != null) {
            board.place((fromRow + toRow) / 2, 3, new Piece(PieceType.PAWN, intermediateColor));
        }
        if (destinationColor != null) {
            board.place(toRow, 3, new Piece(PieceType.PAWN, destinationColor));
        }

        assertFalse(validator.isValidMovement(board, fromRow, 3, toRow, 3));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, BLACK, PAWN, 4, 3, 3, 2",
        "WHITE, BLACK, PAWN, 4, 3, 3, 4",
        "BLACK, WHITE, PAWN, 4, 3, 5, 2",
        "BLACK, WHITE, PAWN, 4, 3, 5, 4",
        "WHITE, BLACK, PAWN, 6, 3, 5, 2",
        "BLACK, WHITE, PAWN, 1, 3, 2, 4",
        "WHITE, BLACK, QUEEN, 4, 3, 3, 4",
        "BLACK, WHITE, KNIGHT, 4, 3, 5, 2",
        "WHITE, BLACK, KING, 4, 3, 3, 2"
    })
    void acceptsPawnDiagonalCapture(Color pawnColor, Color targetColor, PieceType targetType,
                                    int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(pawnColor, fromRow, fromCol);
        board.place(toRow, toCol, new Piece(targetType, targetColor));

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 3, 2",
        "WHITE, 3, 4",
        "BLACK, 5, 2",
        "BLACK, 5, 4"
    })
    void rejectsPawnDiagonalOntoEmptySquare(Color color, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, 4, 3);

        assertFalse(validator.isValidMovement(board, 4, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 3, 2",
        "WHITE, 3, 4",
        "BLACK, 5, 2",
        "BLACK, 5, 4"
    })
    void rejectsPawnDiagonalOntoFriendlyPiece(Color color, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, 4, 3);
        board.place(toRow, toCol, new Piece(PieceType.PAWN, color));

        assertFalse(validator.isValidMovement(board, 4, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, BLACK, 5, 2",
        "WHITE, BLACK, 5, 4",
        "BLACK, WHITE, 3, 2",
        "BLACK, WHITE, 3, 4"
    })
    void rejectsPawnBackwardDiagonalCapture(Color pawnColor, Color targetColor, int toRow, int toCol) {
        BoardStub board = boardWithPawn(pawnColor, 4, 3);
        board.place(toRow, toCol, new Piece(PieceType.PAWN, targetColor));

        assertFalse(validator.isValidMovement(board, 4, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, BLACK, 3, 5",
        "WHITE, BLACK, 3, 1",
        "BLACK, WHITE, 5, 1",
        "BLACK, WHITE, 5, 5"
    })
    void rejectsPawnWideDiagonalCapture(Color pawnColor, Color targetColor, int toRow, int toCol) {
        BoardStub board = boardWithPawn(pawnColor, 4, 3);
        board.place(toRow, toCol, new Piece(PieceType.PAWN, targetColor));

        assertFalse(validator.isValidMovement(board, 4, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, BLACK, 6, 3, 4, 4",
        "WHITE, BLACK, 6, 3, 4, 2",
        "BLACK, WHITE, 1, 3, 3, 2",
        "BLACK, WHITE, 1, 3, 3, 4",
        "WHITE, BLACK, 6, 3, 4, 5",
        "BLACK, WHITE, 1, 3, 3, 1"
    })
    void rejectsPawnTwoRowDiagonalMoves(Color pawnColor, Color targetColor,
                                        int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(pawnColor, fromRow, fromCol);
        board.place(toRow, toCol, new Piece(PieceType.PAWN, targetColor));

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 4, 0, 3, 0",
        "WHITE, 4, 7, 3, 7",
        "BLACK, 4, 0, 5, 0",
        "BLACK, 4, 7, 5, 7"
    })
    void acceptsPawnForwardMovesOnEdgeColumns(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 6, 0, 4, 0",
        "BLACK, 1, 7, 3, 7"
    })
    void acceptsPawnDoubleAdvanceOnEdgeColumns(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, BLACK, 4, 0, 3, 1",
        "WHITE, BLACK, 4, 7, 3, 6",
        "BLACK, WHITE, 4, 0, 5, 1",
        "BLACK, WHITE, 4, 7, 5, 6"
    })
    void acceptsPawnInwardEdgeCaptures(Color pawnColor, Color targetColor,
                                       int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(pawnColor, fromRow, fromCol);
        board.place(toRow, toCol, new Piece(PieceType.PAWN, targetColor));

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 4, 0, 3, -1",
        "WHITE, 4, 7, 3, 8",
        "BLACK, 4, 0, 5, -1",
        "BLACK, 4, 7, 5, 8"
    })
    void rejectsPawnOutwardEdgeCaptures(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, fromRow, fromCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "8, 3, 7, 3",
        "-1, 3, 0, 3",
        "3, -1, 2, 0",
        "3, 8, 4, 7"
    })
    void rejectsPawnOutOfBoundsSource(int fromRow, int fromCol, int toRow, int toCol) {
        assertFalse(validator.isValidMovement(new BoardStub(), fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 1, 3, 0, 3",
        "BLACK, 6, 3, 7, 3"
    })
    void acceptsPawnMovesOntoPromotionRank(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, BLACK, 1, 3, 0, 4",
        "WHITE, BLACK, 1, 3, 0, 2",
        "BLACK, WHITE, 6, 3, 7, 2",
        "BLACK, WHITE, 6, 3, 7, 4"
    })
    void acceptsPawnCapturesOntoPromotionRank(Color pawnColor, Color targetColor,
                                              int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(pawnColor, fromRow, fromCol);
        board.place(toRow, toCol, new Piece(PieceType.PAWN, targetColor));

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, BLACK, 1, 3, 0, 3",
        "WHITE, WHITE, 1, 3, 0, 3",
        "BLACK, WHITE, 6, 3, 7, 3",
        "BLACK, BLACK, 6, 3, 7, 3"
    })
    void rejectsPawnForwardOntoOccupiedPromotionSquare(Color pawnColor, Color targetColor,
                                                       int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(pawnColor, fromRow, fromCol);
        board.place(toRow, toCol, new Piece(PieceType.PAWN, targetColor));

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 1, 3, 0, 4",
        "BLACK, 6, 3, 7, 2"
    })
    void rejectsPawnEmptyDiagonalOntoPromotionRank(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, fromRow, fromCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 0, 3, -1, 3",
        "BLACK, 7, 3, 8, 3",
        "WHITE, 1, 3, -1, 3",
        "BLACK, 6, 3, 8, 3"
    })
    void rejectsPawnMovesBeyondFinalRank(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithPawn(color, fromRow, fromCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    private BoardStub boardWithPawn(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.PAWN, color));

        return board;
    }
}
