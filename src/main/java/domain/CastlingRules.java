package domain;

import java.util.Objects;

final class CastlingRules {
    boolean isLegalCastling(Board board, CastlingRights rights, int fromRow, int fromCol, int toRow, int toCol) {
        Objects.requireNonNull(board, "board");
        Objects.requireNonNull(rights, "rights");
        return true;
    }
}
