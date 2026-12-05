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
        boolean white = pawn.getColor() == Color.WHITE;
        int forward = white ? -1 : 1;
        int startRow = white ? WHITE_PAWN_START_ROW : BLACK_PAWN_START_ROW;
        int rowChange = toRow - fromRow;
        int colDistance = Math.abs(toCol - fromCol);
        if (rowChange == forward && colDistance == 1) {
            Piece target = board.getPieceAt(toRow, toCol);
            return target != null && target.getColor() != pawn.getColor();
        }
        if (colDistance != 0 || board.getPieceAt(toRow, toCol) != null) {
            return false;
        }
        return rowChange == forward
                || (rowChange == 2 * forward && fromRow == startRow && board.getPieceAt(fromRow + forward, fromCol) == null);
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
            default:
                return false;
        }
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
