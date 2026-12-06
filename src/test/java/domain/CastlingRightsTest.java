package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CastlingRightsTest {
    @Test
    void previewsRightsLossWithoutChangingOriginal() {
        CastlingRights rights = new CastlingRights();
        rights.recordMove(0, 0, 2, 0);

        CastlingRights next = rights.afterMove(7, 4, 6, 4);

        assertTrue(rights.canCastleKingside(Color.WHITE));
        assertTrue(rights.canCastleQueenside(Color.WHITE));
        assertFalse(next.canCastleKingside(Color.WHITE));
        assertFalse(next.canCastleQueenside(Color.WHITE));
        assertFalse(next.canCastleQueenside(Color.BLACK));
        assertTrue(next.canCastleKingside(Color.BLACK));
    }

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

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7, 6",
        "BLACK, 0, 1"
    })
    void kingMoveRevokesBothRights(Color color, int kingRow, int toRow) {
        rights.recordMove(kingRow, 4, toRow, 4);

        assertRights(color, false, false);
        assertRights(opponentOf(color), true, true);
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7, 7, 5, 7, false, true",
        "WHITE, 7, 0, 5, 0, true, false",
        "BLACK, 0, 7, 2, 7, false, true",
        "BLACK, 0, 0, 2, 0, true, false"
    })
    void rookMoveRevokesOneSide(Color color, int fromRow, int fromCol, int toRow, int toCol,
                                boolean kingsideAvailable, boolean queensideAvailable) {
        rights.recordMove(fromRow, fromCol, toRow, toCol);

        assertRights(color, kingsideAvailable, queensideAvailable);
        assertRights(opponentOf(color), true, true);
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7, 7, false, true",
        "WHITE, 7, 0, true, false",
        "BLACK, 0, 7, false, true",
        "BLACK, 0, 0, true, false"
    })
    void rookCaptureRevokesThatSide(Color color, int toRow, int toCol,
                                    boolean kingsideAvailable, boolean queensideAvailable) {
        rights.recordMove(3, 3, toRow, toCol);

        assertRights(color, kingsideAvailable, queensideAvailable);
        assertRights(opponentOf(color), true, true);
    }

    @Test
    void revokesBothSidesOfARookCapture() {
        rights.recordMove(0, 7, 7, 7);

        assertRights(Color.WHITE, false, true);
        assertRights(Color.BLACK, false, true);
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7",
        "BLACK, 0"
    })
    void kingSquareDestinationRevokesBothRights(Color color, int kingRow) {
        rights.recordMove(4, 4, kingRow, 4);

        assertRights(color, false, false);
        assertRights(opponentOf(color), true, true);
    }

    @Test
    void resetRestoresAllRights() {
        rights.recordMove(7, 4, 6, 4);
        rights.recordMove(0, 4, 1, 4);

        rights.reset();

        assertRights(Color.WHITE, true, true);
        assertRights(Color.BLACK, true, true);
    }

    @Test
    void resetOnNewRightsChangesNothing() {
        rights.reset();

        assertRights(Color.WHITE, true, true);
        assertRights(Color.BLACK, true, true);
    }

    @ParameterizedTest
    @CsvSource({
        "7, 1", "7, 3", "7, 5", "7, 6", "6, 0", "6, 4", "6, 7",
        "0, 1", "0, 3", "0, 5", "0, 6", "1, 0", "1, 4", "1, 7"
    })
    void ignoresSquaresNextToStartSquares(int row, int col) {
        rights.recordMove(row, col, 3, 3);
        rights.recordMove(3, 3, row, col);

        assertRights(Color.WHITE, true, true);
        assertRights(Color.BLACK, true, true);
    }

    @Test
    void ignoresInteriorMoves() {
        rights.recordMove(4, 3, 3, 3);

        assertRights(Color.WHITE, true, true);
        assertRights(Color.BLACK, true, true);
    }

    @Test
    void revokedRightsStayRevoked() {
        rights.recordMove(7, 7, 5, 7);
        rights.recordMove(4, 3, 3, 3);
        rights.recordMove(5, 7, 7, 7);

        assertRights(Color.WHITE, false, true);
        assertRights(Color.BLACK, true, true);
    }

    @Test
    void revokesRightsIndependently() {
        rights.recordMove(7, 7, 5, 7);
        assertRights(Color.WHITE, false, true);
        assertRights(Color.BLACK, true, true);

        rights.recordMove(7, 0, 5, 0);
        assertRights(Color.WHITE, false, false);
        assertRights(Color.BLACK, true, true);

        rights.recordMove(0, 7, 2, 7);
        assertRights(Color.WHITE, false, false);
        assertRights(Color.BLACK, false, true);

        rights.recordMove(0, 0, 2, 0);
        assertRights(Color.WHITE, false, false);
        assertRights(Color.BLACK, false, false);
    }

    private void assertRights(Color color, boolean kingside, boolean queenside) {
        assertEquals(kingside, rights.canCastleKingside(color));
        assertEquals(queenside, rights.canCastleQueenside(color));
    }

    private Color opponentOf(Color color) {
        return color == Color.WHITE ? Color.BLACK : Color.WHITE;
    }
}
