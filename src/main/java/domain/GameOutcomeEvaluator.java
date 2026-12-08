package domain;

import java.util.function.BiPredicate;

final class GameOutcomeEvaluator {
    private final BiPredicate<Board, Color> inCheck;

    GameOutcomeEvaluator() {
        this(new AttackDetector()::isInCheck);
    }

    GameOutcomeEvaluator(BiPredicate<Board, Color> inCheck) {
        this.inCheck = inCheck;
    }

    // The caller binds the non-mutating legality check to the position and queried color.
    @FunctionalInterface
    interface MoveProbe {
        boolean isLegal(int fromRow, int fromCol, int toRow, int toCol);
    }

    GameOutcome evaluate(Board board, Color activeColor, MoveProbe probe) {
        if (hasLegalMove(board, activeColor, probe)) {
            return GameOutcome.ONGOING;
        }
        if (!inCheck.test(board, activeColor)) {
            return GameOutcome.STALEMATE;
        }
        return activeColor == Color.WHITE ? GameOutcome.BLACK_WINS : GameOutcome.WHITE_WINS;
    }

    boolean hasLegalMove(Board board, Color color, MoveProbe probe) {
        for (int fromRow = 0; fromRow < Board.SIZE; fromRow++) {
            for (int fromCol = 0; fromCol < Board.SIZE; fromCol++) {
                Piece source = board.getPieceAt(fromRow, fromCol);
                if (source != null && source.getColor() == color && hasLegalDestination(fromRow, fromCol, probe)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean hasLegalDestination(int fromRow, int fromCol, MoveProbe probe) {
        for (int toRow = 0; toRow < Board.SIZE; toRow++) {
            for (int toCol = 0; toCol < Board.SIZE; toCol++) {
                if (probe.isLegal(fromRow, fromCol, toRow, toCol)) {
                    return true;
                }
            }
        }
        return false;
    }
}
