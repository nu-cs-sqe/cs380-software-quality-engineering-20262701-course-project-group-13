package domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
