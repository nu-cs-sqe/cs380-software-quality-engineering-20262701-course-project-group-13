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
        for (Color color : Color.values()) {
            available.put(color, EnumSet.allOf(Side.class));
        }
    }

    boolean canCastleKingside(Color color) {
        return available.get(Objects.requireNonNull(color, "color")).contains(Side.KINGSIDE);
    }

    boolean canCastleQueenside(Color color) {
        return available.get(Objects.requireNonNull(color, "color")).contains(Side.QUEENSIDE);
    }

    void recordMove(int fromRow, int fromCol, int toRow, int toCol) {
    }

    void reset() {
    }
}
