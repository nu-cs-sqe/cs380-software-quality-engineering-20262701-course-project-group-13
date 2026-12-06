package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CastlingRightsTest {
    private final CastlingRights rights = new CastlingRights();

    @Test
    void rejectsNullColor() {
        assertThrows(NullPointerException.class, () -> rights.canCastleKingside(null));
        assertThrows(NullPointerException.class, () -> rights.canCastleQueenside(null));
    }

    @ParameterizedTest
    @EnumSource(Color.class)
    void startsWithAllRights(Color color) {
        assertTrue(rights.canCastleKingside(color));
        assertTrue(rights.canCastleQueenside(color));
    }
}
