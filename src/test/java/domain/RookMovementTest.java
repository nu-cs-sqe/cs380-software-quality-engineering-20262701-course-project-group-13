package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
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

    @ParameterizedTest
    @CsvSource({
        "3, 3, 3, 5, 3, 4, WHITE",
        "3, 3, 3, 1, 3, 2, BLACK",
        "3, 3, 5, 3, 4, 3, WHITE",
        "3, 3, 1, 3, 2, 3, BLACK"
    })
    void rejectsRookWithSingleInterveningBlocker(int fromRow, int fromCol, int toRow, int toCol,
                                                 int blockerRow, int blockerCol, Color blockerColor) {
        assertBlocked(fromRow, fromCol, toRow, toCol, blockerRow, blockerCol, blockerColor);
    }

    @ParameterizedTest
    @CsvSource({
        "3, 3, 3, 6, 3, 5, BLACK",
        "3, 3, 3, 0, 3, 1, WHITE",
        "3, 3, 6, 3, 5, 3, WHITE",
        "3, 3, 0, 3, 1, 3, BLACK"
    })
    void rejectsRookBlockedBeforeDestination(int fromRow, int fromCol, int toRow, int toCol,
                                             int blockerRow, int blockerCol, Color blockerColor) {
        assertBlocked(fromRow, fromCol, toRow, toCol, blockerRow, blockerCol, blockerColor);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, 0, 7, 0, 1, WHITE",
        "0, 7, 0, 0, 0, 6, WHITE",
        "0, 0, 0, 7, 0, 1, BLACK",
        "0, 7, 0, 0, 0, 6, BLACK",
        "0, 0, 7, 0, 1, 0, WHITE",
        "7, 0, 0, 0, 6, 0, WHITE",
        "0, 0, 7, 0, 1, 0, BLACK",
        "7, 0, 0, 0, 6, 0, BLACK"
    })
    void rejectsRookBlockedAtFirstInterveningSquare(int fromRow, int fromCol, int toRow, int toCol,
                                                    int blockerRow, int blockerCol, Color blockerColor) {
        assertBlocked(fromRow, fromCol, toRow, toCol, blockerRow, blockerCol, blockerColor);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, 0, 7, 0, 3, WHITE",
        "0, 7, 0, 0, 0, 4, BLACK",
        "0, 0, 7, 0, 3, 0, WHITE",
        "7, 0, 0, 0, 4, 0, BLACK"
    })
    void rejectsRookBlockedAtMiddleSquare(int fromRow, int fromCol, int toRow, int toCol,
                                          int blockerRow, int blockerCol, Color blockerColor) {
        assertBlocked(fromRow, fromCol, toRow, toCol, blockerRow, blockerCol, blockerColor);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, 0, 7, 0, 6, BLACK",
        "0, 7, 0, 0, 0, 1, WHITE",
        "0, 0, 7, 0, 6, 0, BLACK",
        "7, 0, 0, 0, 1, 0, WHITE"
    })
    void rejectsRookBlockedAtLastInterveningSquare(int fromRow, int fromCol, int toRow, int toCol,
                                                   int blockerRow, int blockerCol, Color blockerColor) {
        assertBlocked(fromRow, fromCol, toRow, toCol, blockerRow, blockerCol, blockerColor);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, 0, 7, 0, 2, 0, 5",
        "0, 7, 0, 0, 0, 5, 0, 2",
        "0, 0, 7, 0, 2, 0, 5, 0",
        "7, 0, 0, 0, 5, 0, 2, 0"
    })
    void rejectsRookWithMultipleBlockers(int fromRow, int fromCol, int toRow, int toCol,
                                         int whiteRow, int whiteCol, int blackRow, int blackCol) {
        BoardStub board = boardWithRook(Color.WHITE, fromRow, fromCol);
        board.place(whiteRow, whiteCol, new Piece(PieceType.PAWN, Color.WHITE));
        board.place(blackRow, blackCol, new Piece(PieceType.PAWN, Color.BLACK));

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @Test
    void acceptsRookWithOccupiedSquaresOutsideIncreasingColumnPath() {
        BoardStub board = boardWithRook(Color.WHITE, 3, 3);
        placePawn(board, Color.WHITE, 3, 2);
        placePawn(board, Color.BLACK, 3, 7);
        placePawn(board, Color.WHITE, 4, 4);
        placePawn(board, Color.BLACK, 2, 5);

        assertTrue(validator.isValidMovement(board, 3, 3, 3, 6));
    }

    @Test
    void acceptsRookWithOccupiedSquaresOutsideDecreasingColumnPath() {
        BoardStub board = boardWithRook(Color.WHITE, 3, 3);
        placePawn(board, Color.WHITE, 3, 4);
        placePawn(board, Color.BLACK, 3, 0);
        placePawn(board, Color.WHITE, 4, 2);
        placePawn(board, Color.BLACK, 2, 2);

        assertTrue(validator.isValidMovement(board, 3, 3, 3, 1));
    }

    @Test
    void acceptsRookWithOccupiedSquaresOutsideIncreasingRowPath() {
        BoardStub board = boardWithRook(Color.WHITE, 3, 3);
        placePawn(board, Color.WHITE, 2, 3);
        placePawn(board, Color.BLACK, 7, 3);
        placePawn(board, Color.WHITE, 4, 4);
        placePawn(board, Color.BLACK, 5, 2);

        assertTrue(validator.isValidMovement(board, 3, 3, 6, 3));
    }

    @Test
    void acceptsRookWithOccupiedSquaresOutsideDecreasingRowPath() {
        BoardStub board = boardWithRook(Color.WHITE, 3, 3);
        placePawn(board, Color.WHITE, 4, 3);
        placePawn(board, Color.BLACK, 0, 3);
        placePawn(board, Color.WHITE, 2, 2);
        placePawn(board, Color.BLACK, 2, 4);

        assertTrue(validator.isValidMovement(board, 3, 3, 1, 3));
    }

    @ParameterizedTest
    @EnumSource(Color.class)
    void acceptsRookToEmptyDestinationForBothColors(Color rookColor) {
        BoardStub board = boardWithRook(rookColor, 3, 3);

        assertTrue(validator.isValidMovement(board, 3, 3, 3, 6));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, WHITE, PAWN, 3, 6",
        "BLACK, BLACK, PAWN, 3, 6",
        "WHITE, WHITE, PAWN, 3, 4",
        "BLACK, BLACK, PAWN, 4, 3",
        "BLACK, BLACK, ROOK, 0, 3"
    })
    void rejectsRookFriendlyDestination(Color rookColor, Color targetColor, PieceType targetType,
                                        int toRow, int toCol) {
        BoardStub board = boardWithRook(rookColor, 3, 3);
        board.place(toRow, toCol, new Piece(targetType, targetColor));

        assertFalse(validator.isValidMovement(board, 3, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, BLACK, PAWN, 3, 3, 3, 6",
        "BLACK, WHITE, PAWN, 3, 3, 3, 6",
        "WHITE, BLACK, PAWN, 3, 3, 2, 3",
        "BLACK, WHITE, PAWN, 3, 3, 3, 2",
        "WHITE, BLACK, ROOK, 3, 3, 6, 3",
        "WHITE, BLACK, PAWN, 0, 0, 0, 7"
    })
    void acceptsRookCapturableDestination(Color rookColor, Color targetColor, PieceType targetType,
                                          int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithRook(rookColor, fromRow, fromCol);
        board.place(toRow, toCol, new Piece(targetType, targetColor));

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "3, 6, 3, 4, WHITE",
        "3, 6, 3, 5, BLACK",
        "0, 3, 2, 3, WHITE"
    })
    void rejectsRookBlockedOpposingDestination(int toRow, int toCol, int blockerRow, int blockerCol,
                                               Color blockerColor) {
        BoardStub board = boardWithRook(Color.WHITE, 3, 3);
        placePawn(board, Color.BLACK, toRow, toCol);
        placePawn(board, blockerColor, blockerRow, blockerCol);

        assertFalse(validator.isValidMovement(board, 3, 3, toRow, toCol));
    }

    @Test
    void acceptsRookMoveWithoutChangingBoard() {
        BoardStub board = boardWithRook(Color.WHITE, 3, 3);
        Piece[][] before = snapshot(board);

        assertTrue(validator.isValidMovement(board, 3, 3, 3, 6));
        assertBoardUnchanged(board, before);
    }

    @Test
    void acceptsRookCaptureWithoutChangingBoard() {
        BoardStub board = boardWithRook(Color.WHITE, 3, 3);
        placePawn(board, Color.BLACK, 3, 6);
        Piece[][] before = snapshot(board);

        assertTrue(validator.isValidMovement(board, 3, 3, 3, 6));
        assertBoardUnchanged(board, before);
    }

    private Piece[][] snapshot(BoardStub board) {
        Piece[][] pieces = new Piece[8][8];
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                pieces[row][col] = board.getPieceAt(row, col);
            }
        }
        return pieces;
    }

    private void assertBoardUnchanged(BoardStub board, Piece[][] before) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                assertSame(before[row][col], board.getPieceAt(row, col), "Changed square (" + row + ", " + col + ")");
            }
        }
    }

    private void placePawn(BoardStub board, Color color, int row, int col) {
        board.place(row, col, new Piece(PieceType.PAWN, color));
    }

    private void assertBlocked(int fromRow, int fromCol, int toRow, int toCol,
                               int blockerRow, int blockerCol, Color blockerColor) {
        BoardStub board = boardWithRook(Color.WHITE, fromRow, fromCol);
        board.place(blockerRow, blockerCol, new Piece(PieceType.PAWN, blockerColor));

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    private BoardStub boardWithRook(Color color, int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.ROOK, color));

        return board;
    }
}
