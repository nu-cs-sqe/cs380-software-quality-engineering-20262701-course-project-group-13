package domain;

public class MovementValidator {
    private static final int BOARD_SIZE = 8;
    private static final int WHITE_PAWN_START_ROW = 6;
    private static final int BLACK_PAWN_START_ROW = 1;

    public boolean isValidMovement(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        if (!isInBounds(fromRow, fromCol) || !isInBounds(toRow, toCol)) {
            return false;
        }

        Piece source = board.getPieceAt(fromRow, fromCol);
        if (source == null) {
            return false;
        }

        PieceType type = source.getType();
        if (type == PieceType.PAWN) {
            return isValidPawnMove(board, source, fromRow, fromCol, toRow, toCol);
        }
        int rowDistance = Math.abs(toRow - fromRow);
        int colDistance = Math.abs(toCol - fromCol);
        if (!hasValidDisplacement(type, rowDistance, colDistance)) {
            return false;
        }

        if ((type == PieceType.ROOK || type == PieceType.BISHOP || type == PieceType.QUEEN)
                && !isPathClear(board, fromRow, fromCol, toRow, toCol)) {
            return false;
        }

        Piece destination = board.getPieceAt(toRow, toCol);
        return destination == null || destination.getColor() != source.getColor();
    }

    private boolean isValidPawnMove(Board board, Piece pawn, int fromRow, int fromCol, int toRow, int toCol) {
        Color color = pawn.getColor();
        int rowChange = toRow - fromRow;
        int colDistance = Math.abs(toCol - fromCol);
        Piece destination = board.getPieceAt(toRow, toCol);
        if (colDistance == 1) {
            return rowChange == forwardDirection(color) && destination != null && destination.getColor() != color;
        }
        if (colDistance != 0 || destination != null) {
            return false;
        }
        return rowChange == forwardDirection(color) || isClearDoubleAdvance(board, color, fromRow, fromCol, toRow);
    }

    private boolean isClearDoubleAdvance(Board board, Color color, int fromRow, int fromCol, int toRow) {
        int intermediateRow = fromRow + forwardDirection(color);
        return toRow == intermediateRow + forwardDirection(color)
                && fromRow == pawnStartRow(color)
                && board.getPieceAt(intermediateRow, fromCol) == null;
    }

    private int forwardDirection(Color color) {
        return color == Color.WHITE ? -1 : 1;
    }

    private int pawnStartRow(Color color) {
        return color == Color.WHITE ? WHITE_PAWN_START_ROW : BLACK_PAWN_START_ROW;
    }

    private boolean hasValidDisplacement(PieceType type, int rowDistance, int colDistance) {
        switch (type) {
            case KNIGHT:
                return isKnightDisplacement(rowDistance, colDistance);
            case ROOK:
                return isRookDisplacement(rowDistance, colDistance);
            case BISHOP:
                return isBishopDisplacement(rowDistance, colDistance);
            case QUEEN:
                return isRookDisplacement(rowDistance, colDistance) || isBishopDisplacement(rowDistance, colDistance);
            default: // KING. Pawns are validated before this switch.
                return isKingDisplacement(rowDistance, colDistance);
        }
    }

    private boolean isKingDisplacement(int rowDistance, int colDistance) {
        return Math.max(rowDistance, colDistance) == 1;
    }

    private boolean isKnightDisplacement(int rowDistance, int colDistance) {
        return (rowDistance == 2 && colDistance == 1) || (rowDistance == 1 && colDistance == 2);
    }

    private boolean isRookDisplacement(int rowDistance, int colDistance) {
        return (rowDistance == 0) != (colDistance == 0);
    }

    private boolean isBishopDisplacement(int rowDistance, int colDistance) {
        return rowDistance == colDistance && rowDistance != 0;
    }

    private boolean isPathClear(Board board, int fromRow, int fromCol, int toRow, int toCol) {
        int rowStep = Integer.signum(toRow - fromRow);
        int colStep = Integer.signum(toCol - fromCol);
        int row = fromRow + rowStep;
        int col = fromCol + colStep;
        while (row != toRow || col != toCol) {
            if (board.getPieceAt(row, col) != null) {
                return false;
            }
            row += rowStep;
            col += colStep;
        }
        return true;
    }

    private boolean isInBounds(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }
}
