package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MovementValidatorIntegrationTest {
    private static final int BOARD_SIZE = 8;

    private final Board board = new Board();
    private final MovementValidator validator = new MovementValidator();

    @BeforeEach
    void setUpBoard() {
        board.setupStartingPosition();
    }

    @Test
    void acceptsJumpWithoutChangingBoard() {
        Piece[][] before = snapshot();

        assertTrue(validator.isValidMovement(board, 0, 1, 2, 2));
        assertBoardUnchanged(before);
    }

    @Test
    void rejectsFriendlyMoveWithoutChangingBoard() {
        Piece[][] before = snapshot();

        assertFalse(validator.isValidMovement(board, 0, 1, 1, 3));
        assertBoardUnchanged(before);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, 3, 0",
        "7, 0, 0, 0"
    })
    void rejectsBlockedRookMoveWithoutChangingBoard(int fromRow, int fromCol, int toRow, int toCol) {
        Piece[][] before = snapshot();

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
        assertBoardUnchanged(before);
    }

    @Test
    void rejectsFriendlyRookMoveWithoutChangingBoard() {
        Piece[][] before = snapshot();

        assertFalse(validator.isValidMovement(board, 7, 7, 6, 7));
        assertBoardUnchanged(before);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 2, 2, 4",
        "7, 2, 5, 4"
    })
    void rejectsBlockedBishopMoveWithoutChangingBoard(int fromRow, int fromCol, int toRow, int toCol) {
        Piece[][] before = snapshot();

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
        assertBoardUnchanged(before);
    }

    @Test
    void rejectsFriendlyBishopMoveWithoutChangingBoard() {
        Piece[][] before = snapshot();

        assertFalse(validator.isValidMovement(board, 0, 2, 1, 3));
        assertBoardUnchanged(before);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 3, 2, 3",
        "7, 3, 5, 5"
    })
    void rejectsBlockedQueenMoveWithoutChangingBoard(int fromRow, int fromCol, int toRow, int toCol) {
        Piece[][] before = snapshot();

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
        assertBoardUnchanged(before);
    }

    @Test
    void rejectsFriendlyQueenMoveWithoutChangingBoard() {
        Piece[][] before = snapshot();

        assertFalse(validator.isValidMovement(board, 0, 3, 0, 4));
        assertBoardUnchanged(before);
    }

    @ParameterizedTest
    @CsvSource({
        "6, 3, 5, 3",
        "6, 3, 4, 3",
        "1, 3, 2, 3",
        "1, 3, 3, 3"
    })
    void acceptsStartingPawnAdvancesWithoutChangingBoard(int fromRow, int fromCol, int toRow, int toCol) {
        Piece[][] before = snapshot();

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
        assertBoardUnchanged(before);
    }

    @ParameterizedTest
    @CsvSource({
        "6, 3, 7, 3",
        "1, 3, 0, 3",
        "6, 3, 5, 4",
        "1, 3, 2, 4"
    })
    void rejectsStartingPawnMovesWithoutChangingBoard(int fromRow, int fromCol, int toRow, int toCol) {
        Piece[][] before = snapshot();

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
        assertBoardUnchanged(before);
    }

    @ParameterizedTest
    @CsvSource({
        "1, 3, 5, 3, 6, 3, 5, 3",
        "1, 3, 5, 3, 6, 3, 4, 3",
        "1, 3, 4, 3, 6, 3, 4, 3"
    })
    void rejectsBlockedStartingPawnWithoutChangingBoard(int blockerFromRow, int blockerFromCol, int blockerToRow,
                                                        int blockerToCol, int fromRow, int fromCol,
                                                        int toRow, int toCol) {
        board.movePiece(blockerFromRow, blockerFromCol, blockerToRow, blockerToCol);
        Piece[][] before = snapshot();

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
        assertBoardUnchanged(before);
    }

    @Test
    void acceptsPawnCaptureWithoutChangingBoard() {
        board.movePiece(1, 4, 5, 4);
        Piece[][] before = snapshot();

        assertTrue(validator.isValidMovement(board, 6, 3, 5, 4));
        assertBoardUnchanged(before);
    }

    @Test
    void acceptsPawnPromotionRankMoveWithoutChangingBoard() {
        board.movePiece(0, 3, 3, 3);
        board.movePiece(6, 3, 1, 3);
        Piece[][] before = snapshot();

        assertTrue(validator.isValidMovement(board, 1, 3, 0, 3));
        assertBoardUnchanged(before);
    }

    @ParameterizedTest
    @CsvSource({
        "0, 1",
        "7, 6"
    })
    void rejectsFriendlyKingMoveWithoutChangingBoard(int fromRow, int toRow) {
        Piece[][] before = snapshot();

        assertFalse(validator.isValidMovement(board, fromRow, 4, toRow, 4));
        assertBoardUnchanged(before);
    }

    @Test
    void acceptsKingMoveWithoutChangingBoard() {
        board.movePiece(1, 4, 2, 4);
        Piece[][] before = snapshot();

        assertTrue(validator.isValidMovement(board, 0, 4, 1, 4));
        assertBoardUnchanged(before);
    }

    @Test
    void acceptsKingOpposingDestinationWithoutChangingBoard() {
        board.movePiece(1, 5, 2, 5);
        board.movePiece(6, 5, 1, 5);
        Piece[][] before = snapshot();

        assertTrue(validator.isValidMovement(board, 0, 4, 1, 5));
        assertBoardUnchanged(before);
    }

    private Piece[][] snapshot() {
        Piece[][] pieces = new Piece[BOARD_SIZE][BOARD_SIZE];
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                pieces[row][col] = board.getPieceAt(row, col);
            }
        }
        return pieces;
    }

    private void assertBoardUnchanged(Piece[][] before) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                assertSame(before[row][col], board.getPieceAt(row, col), "Changed square (" + row + ", " + col + ")");
            }
        }
    }
}
