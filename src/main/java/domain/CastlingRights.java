package domain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

final class CastlingRights {

    private enum Side { KINGSIDE, QUEENSIDE }

    private final Map<Color, Set<Side>> available = new EnumMap<>(Color.class);

    CastlingRights() {
        reset();
    }

    boolean hasKingsideRight(Color color) {
        return available.get(Objects.requireNonNull(color, "color")).contains(Side.KINGSIDE);
    }

    boolean hasQueensideRight(Color color) {
        return available.get(Objects.requireNonNull(color, "color")).contains(Side.QUEENSIDE);
    }

    void recordMove(int fromRow, int fromCol, int toRow, int toCol) {
        revokeRightsAt(fromRow, fromCol);
        revokeRightsAt(toRow, toCol);
    }

    void reset() {
        for (Color color : Color.values()) {
            available.put(color, EnumSet.allOf(Side.class));
        }
    }

    CastlingRights afterMove(int fromRow, int fromCol, int toRow, int toCol) {
        CastlingRights copy = new CastlingRights();
        for (Color color : Color.values()) {
            copy.available.put(color, EnumSet.copyOf(available.get(color)));
        }
        copy.recordMove(fromRow, fromCol, toRow, toCol);
        return copy;
    }

    private void revokeRightsAt(int row, int col) {
        Color color = colorWithHomeRow(row);
        if (color == null) {
            return;
        }
        if (col == CastlingRules.KING_COLUMN) {
            available.get(color).clear();
        } else if (col == CastlingRules.KINGSIDE_ROOK_COLUMN) {
            available.get(color).remove(Side.KINGSIDE);
        } else if (col == CastlingRules.QUEENSIDE_ROOK_COLUMN) {
            available.get(color).remove(Side.QUEENSIDE);
        }
    }

    private Color colorWithHomeRow(int row) {
        if (row == CastlingRules.WHITE_HOME_ROW) {
            return Color.WHITE;
        }
        return row == CastlingRules.BLACK_HOME_ROW ? Color.BLACK : null;
    }
}
