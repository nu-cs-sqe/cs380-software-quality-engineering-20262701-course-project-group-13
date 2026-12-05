package domain;

public class MovementValidator {
    private static final int BOARD_SIZE = 8;

    public boolean isValidMovement(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        if (!isInBounds(fromRow, fromCol) || !isInBounds(toRow, toCol)) {
            return false;
        }

        Piece source = board.getPieceAt(fromRow, fromCol);
        if (source == null || source.getType() != PieceType.KNIGHT) {
            return false;
        }

        int rowDistance = Math.abs(toRow - fromRow);
        int colDistance = Math.abs(toCol - fromCol);
        boolean knightDisplacement = (rowDistance == 2 && colDistance == 1)
                || (rowDistance == 1 && colDistance == 2);
        if (!knightDisplacement) {
            return false;
        }

        Piece destination = board.getPieceAt(toRow, toCol);
        return destination == null || destination.getColor() != source.getColor();
    }

    private boolean isInBounds(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }
}
