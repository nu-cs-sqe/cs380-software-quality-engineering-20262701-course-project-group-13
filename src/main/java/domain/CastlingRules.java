package domain;

import java.util.Objects;

final class CastlingRules {
    private static final int BOARD_SIZE = 8;
    private static final int WHITE_HOME_ROW = 7;
    private static final int BLACK_HOME_ROW = 0;
    private static final int KING_COLUMN = 4;
    private static final int QUEENSIDE_ROOK_COLUMN = 0;
    private static final int KINGSIDE_ROOK_COLUMN = 7;
    private static final int KINGSIDE_LANDING_COLUMN = 6;
    private static final int QUEENSIDE_LANDING_COLUMN = 2;

    private final AttackDetector attackDetector = new AttackDetector();

    boolean isLegalCastling(Board board, CastlingRights rights, int fromRow, int fromCol, int toRow, int toCol) {
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(rights, "rights");
        if (!isInBounds(fromRow, fromCol) || !isInBounds(toRow, toCol)) {
            return false;
        }
        Piece king = board.getPieceAt(fromRow, fromCol);
        if (king == null || king.getType() != PieceType.KING) {
            return false;
        }
        Color color = king.getColor();
        if (fromRow != homeRow(color) || fromCol != KING_COLUMN || toRow != fromRow || !isLandingColumn(toCol)) {
            return false;
        }
        boolean kingside = toCol == KINGSIDE_LANDING_COLUMN;
        boolean hasRight = kingside ? rights.canCastleKingside(color) : rights.canCastleQueenside(color);
        return hasRight && hasRook(board, color, kingside) && isPathEmpty(board, color, kingside)
            && isKingRouteSafe(board, color, toCol);
    }

    private boolean isKingRouteSafe(Board board, Color color, int landingColumn) {
        int row = homeRow(color);
        int crossingColumn = (KING_COLUMN + landingColumn) / 2;
        Color opponent = color == Color.WHITE ? Color.BLACK : Color.WHITE;
        return !attackDetector.isSquareAttacked(board, row, KING_COLUMN, opponent)
            && !attackDetector.isSquareAttacked(board, row, crossingColumn, opponent)
            && !attackDetector.isSquareAttacked(board, row, landingColumn, opponent);
    }

    private boolean isPathEmpty(Board board, Color color, boolean kingside) {
        int row = homeRow(color);
        int first = kingside ? KING_COLUMN + 1 : QUEENSIDE_ROOK_COLUMN + 1;
        int last = kingside ? KINGSIDE_ROOK_COLUMN - 1 : KING_COLUMN - 1;
        for (int col = first; col <= last; col++) {
            if (board.getPieceAt(row, col) != null) {
                return false;
            }
        }
        return true;
    }

    private boolean hasRook(Board board, Color color, boolean kingside) {
        int rookColumn = kingside ? KINGSIDE_ROOK_COLUMN : QUEENSIDE_ROOK_COLUMN;
        Piece rook = board.getPieceAt(homeRow(color), rookColumn);
        return rook != null && rook.getType() == PieceType.ROOK && rook.getColor() == color;
    }

    private boolean isInBounds(int row, int col) {
        return row >= 0 && row < BOARD_SIZE && col >= 0 && col < BOARD_SIZE;
    }

    private int homeRow(Color color) {
        return color == Color.WHITE ? WHITE_HOME_ROW : BLACK_HOME_ROW;
    }

    private boolean isLandingColumn(int col) {
        return col == KINGSIDE_LANDING_COLUMN || col == QUEENSIDE_LANDING_COLUMN;
    }
}
