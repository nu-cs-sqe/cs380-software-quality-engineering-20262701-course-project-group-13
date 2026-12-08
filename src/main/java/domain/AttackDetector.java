package domain;

import java.util.Objects;

public final class AttackDetector {

    public boolean isSquareAttacked(Board board, int row, int col, Color attackingColor) {
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(attackingColor, "attackingColor");
        if (row < 0 || row >= Board.SIZE || col < 0 || col >= Board.SIZE) {
            return false;
        }

        for (int fromRow = 0; fromRow < Board.SIZE; fromRow++) {
            for (int fromCol = 0; fromCol < Board.SIZE; fromCol++) {
                if (attacksFrom(board, attackingColor, fromRow, fromCol, row, col)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean isInCheck(Board board, Color kingColor) {
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(kingColor, "kingColor");
        Color opposingColor = kingColor == Color.WHITE ? Color.BLACK : Color.WHITE;

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece != null && piece.getType() == PieceType.KING && piece.getColor() == kingColor) {
                    return isSquareAttacked(board, row, col, opposingColor);
                }
            }
        }
        throw new IllegalArgumentException("Board has no " + kingColor + " king");
    }

    private boolean attacksFrom(Board board, Color attackingColor, int fromRow, int fromCol, int row, int col) {
        Piece piece = board.getPieceAt(fromRow, fromCol);
        if (piece == null || piece.getColor() != attackingColor) {
            return false;
        }

        int rowDelta = row - fromRow;
        int rowDistance = Math.abs(rowDelta);
        int colDistance = Math.abs(col - fromCol);

        switch (piece.getType()) {
            case PAWN:
                int forwardRow = attackingColor == Color.WHITE ? -1 : 1;
                return rowDelta == forwardRow && colDistance == 1;
            case KNIGHT:
                return board.knightMovement().allowsJump(rowDistance, colDistance);
            case KING:
                return Math.max(rowDistance, colDistance) == 1;
            default:
                return matchesSlidingAttack(piece.getType(), rowDistance, colDistance)
                        && board.isPathClear(fromRow, fromCol, row, col);
        }
    }

    private boolean matchesSlidingAttack(PieceType type, int rowDistance, int colDistance) {
        boolean straight = (rowDistance == 0) != (colDistance == 0);
        boolean diagonal = rowDistance == colDistance && rowDistance != 0;
        return ((type == PieceType.ROOK || type == PieceType.QUEEN) && straight)
                || ((type == PieceType.BISHOP || type == PieceType.QUEEN) && diagonal);
    }
}
