package domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertFalse;

class MovementValidatorTest {
    private final MovementValidator validator = new MovementValidator();

    @ParameterizedTest
    @CsvSource({
        "-1, 3, 1, 4",
        "8, 3, 6, 4",
        "3, -1, 4, 1",
        "3, 8, 4, 6"
    })
    void rejectsOutOfBoundsSource(int fromRow, int fromCol, int toRow, int toCol) {
        assertFalse(validator.isValidMovement(new BoardStub(), fromRow, fromCol, toRow, toCol));
    }

    private static final class BoardStub extends Board {
        private final Piece[][] pieces = new Piece[8][8];

        @Override
        public Piece getPieceAt(int row, int col) {
            return pieces[row][col];
        }

        @Override
        public void setupStartingPosition() {
            throw new AssertionError("Validation must not set up the board");
        }
    }
}
