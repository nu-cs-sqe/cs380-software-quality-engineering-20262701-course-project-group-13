package domain;

final class GameOutcomeEvaluator {
    private static final int BOARD_SIZE = 8;
    private final AttackDetector attackDetector = new AttackDetector();

    // The caller binds the non-mutating legality check to the position and queried color.
    @FunctionalInterface
    interface MoveProbe {
        boolean isLegal(int fromRow, int fromCol, int toRow, int toCol);
    }

    GameOutcome evaluate(Board board, Color activeColor, MoveProbe probe) {
        if (hasLegalMove(board, activeColor, probe)) {
            return GameOutcome.ONGOING;
        }
        if (!attackDetector.isInCheck(board, activeColor)) {
            return GameOutcome.STALEMATE;
        }
        return activeColor == Color.WHITE ? GameOutcome.BLACK_WINS : GameOutcome.WHITE_WINS;
    }

    boolean hasLegalMove(Board board, Color color, MoveProbe probe) {
        for (int fromRow = 0; fromRow < BOARD_SIZE; fromRow++) {
            for (int fromCol = 0; fromCol < BOARD_SIZE; fromCol++) {
                Piece source = board.getPieceAt(fromRow, fromCol);
                if (source != null && source.getColor() == color && hasLegalDestination(fromRow, fromCol, probe)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasLegalDestination(int fromRow, int fromCol, MoveProbe probe) {
        for (int toRow = 0; toRow < BOARD_SIZE; toRow++) {
            for (int toCol = 0; toCol < BOARD_SIZE; toCol++) {
                if (probe.isLegal(fromRow, fromCol, toRow, toCol)) {
                    return true;
                }
            }
        }
        return false;
    }
}
