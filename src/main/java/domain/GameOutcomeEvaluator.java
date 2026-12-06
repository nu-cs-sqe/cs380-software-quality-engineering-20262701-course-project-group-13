package domain;

final class GameOutcomeEvaluator {
    @FunctionalInterface
    interface MoveProbe {
        boolean isLegal(int fromRow, int fromCol, int toRow, int toCol);
    }

    boolean hasLegalMove(Board board, Color color, MoveProbe probe) {
        return false;
    }
}
