package domain;

final class DrawHistory {
    void reset(String position) {
    }

    void record(String position, boolean resetsClock) {
    }

    GameOutcome claim() {
        return GameOutcome.ONGOING;
    }

    GameOutcome claimWithMove(String position, boolean resetsClock) {
        return GameOutcome.ONGOING;
    }

    GameOutcome automaticDraw(Board board) {
        return GameOutcome.ONGOING;
    }

    static String positionKey(Board board, Color active, CastlingRights rights, int enPassantFile) {
        return "";
    }
}
