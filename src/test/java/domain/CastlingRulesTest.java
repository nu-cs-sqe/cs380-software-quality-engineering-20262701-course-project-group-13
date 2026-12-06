package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CastlingRulesTest {
    private final CastlingRules rules = new CastlingRules();
    private final CastlingRights rights = new CastlingRights();

    @Test
    void rejectsNullInputs() {
        BoardStub board = boardWithKingAndRook(Color.WHITE, 7);

        assertThrows(NullPointerException.class, () -> rules.isLegalCastling(null, rights, 7, 4, 7, 6));
        assertThrows(NullPointerException.class, () -> rules.isLegalCastling(board, null, 7, 4, 7, 6));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7, 6",
        "WHITE, 0, 2",
        "BLACK, 7, 6",
        "BLACK, 0, 2"
    })
    void acceptsCastlingForBothColorsAndSides(Color color, int rookCol, int kingToCol) {
        BoardStub board = boardWithKingAndRook(color, rookCol);
        int row = homeRow(color);

        assertTrue(rules.isLegalCastling(board, rights, row, 4, row, kingToCol));
    }

    private BoardStub boardWithKingAndRook(Color color, int rookCol) {
        BoardStub board = new BoardStub();
        int row = homeRow(color);
        board.place(row, 4, new Piece(PieceType.KING, color));
        board.place(row, rookCol, new Piece(PieceType.ROOK, color));

        return board;
    }

    private int homeRow(Color color) {
        return color == Color.WHITE ? 7 : 0;
    }
}
