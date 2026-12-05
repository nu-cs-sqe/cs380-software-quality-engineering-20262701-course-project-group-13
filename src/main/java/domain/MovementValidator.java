package domain;

public class MovementValidator {
    private static final int BOARD_SIZE = 8;

    public boolean isValidMovement(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        if (!isInBounds(fromRow, fromCol) || !isInBounds(toRow, toCol)) {
            return false;
        }

        return board.getPieceAt(fromRow, fromCol) != null;
    }

    private boolean isInBounds(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }
}
