package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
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

    @ParameterizedTest
    @CsvSource({
        "-1, 4, 7, 6",
        "8, 4, 7, 6",
        "7, -1, 7, 6",
        "7, 8, 7, 6",
        "7, 4, -1, 6",
        "7, 4, 8, 6",
        "7, 4, 7, -1",
        "7, 4, 7, 8",
        "-1, 4, -1, 6",
        "8, 4, 8, 6"
    })
    void rejectsOutOfBoundsCoordinates(int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = whiteKingWithBothRooks();

        assertFalse(rules.isLegalCastling(board, rights, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({"0", "1", "3", "5", "7"})
    void rejectsOtherDestinationColumns(int toCol) {
        assertFalse(rules.isLegalCastling(whiteKingWithBothRooks(), rights, 7, 4, 7, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "6, 6",
        "6, 2",
        "5, 6"
    })
    void rejectsOtherDestinationRows(int toRow, int toCol) {
        assertFalse(rules.isLegalCastling(whiteKingWithBothRooks(), rights, 7, 4, toRow, toCol));
    }

    @Test
    void rejectsBlackOtherDestinationRow() {
        BoardStub board = boardWithKingAndRook(Color.BLACK, 7);

        assertFalse(rules.isLegalCastling(board, rights, 0, 4, 1, 6));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7, 3, 7, 5",
        "WHITE, 7, 5, 7, 7",
        "WHITE, 6, 4, 6, 6",
        "BLACK, 0, 3, 0, 5"
    })
    void rejectsKingOffItsStartingSquare(Color color, int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = new BoardStub();
        board.place(fromRow, fromCol, new Piece(PieceType.KING, color));
        board.place(homeRow(color), 7, new Piece(PieceType.ROOK, color));
        board.place(homeRow(color), 0, new Piece(PieceType.ROOK, color));

        assertFalse(rules.isLegalCastling(board, rights, fromRow, fromCol, toRow, toCol));
    }

    @Test
    void rejectsEmptySource() {
        BoardStub board = new BoardStub();
        board.place(7, 7, new Piece(PieceType.ROOK, Color.WHITE));

        assertFalse(rules.isLegalCastling(board, rights, 7, 4, 7, 6));
    }

    @ParameterizedTest
    @EnumSource(value = PieceType.class, names = {"QUEEN", "ROOK", "PAWN", "KNIGHT", "BISHOP"})
    void rejectsNonKingSource(PieceType type) {
        BoardStub board = new BoardStub();
        board.place(7, 4, new Piece(type, Color.WHITE));
        board.place(7, 7, new Piece(PieceType.ROOK, Color.WHITE));

        assertFalse(rules.isLegalCastling(board, rights, 7, 4, 7, 6));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7, 6, ,",
        "WHITE, 7, 6, BISHOP, WHITE",
        "WHITE, 7, 6, ROOK, BLACK",
        "BLACK, 0, 2, ,"
    })
    void rejectsMissingOrWrongRook(Color color, int rookCol, int kingToCol, PieceType cornerType,
                                   Color cornerColor) {
        BoardStub board = new BoardStub();
        int row = homeRow(color);
        board.place(row, 4, new Piece(PieceType.KING, color));
        if (cornerType != null) {
            board.place(row, rookCol, new Piece(cornerType, cornerColor));
        }

        assertFalse(rules.isLegalCastling(board, rights, row, 4, row, kingToCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7, 6, 7, 7, 5, 7",
        "WHITE, 7, 2, 7, 0, 5, 0",
        "BLACK, 0, 6, 0, 7, 2, 7",
        "BLACK, 0, 2, 0, 0, 2, 0"
    })
    void rejectsCastlingWithoutRights(Color color, int row, int kingToCol, int rookRow, int rookCol,
                                      int rookToRow, int rookToCol) {
        BoardStub board = boardWithKingAndRook(color, rookCol);
        rights.recordMove(rookRow, rookCol, rookToRow, rookToCol);

        assertFalse(rules.isLegalCastling(board, rights, row, 4, row, kingToCol));
    }

    @Test
    void ignoresUnrelatedRights() {
        BoardStub whiteBoard = whiteKingWithBothRooks();
        rights.recordMove(7, 7, 5, 7);
        rights.recordMove(0, 4, 1, 4);

        assertTrue(rules.isLegalCastling(whiteBoard, rights, 7, 4, 7, 2));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7, 6, 5, WHITE",
        "WHITE, 7, 6, 6, BLACK",
        "WHITE, 0, 2, 1, WHITE",
        "WHITE, 0, 2, 2, WHITE",
        "WHITE, 0, 2, 3, BLACK",
        "BLACK, 0, 2, 1, WHITE",
        "BLACK, 7, 6, 5, BLACK"
    })
    void rejectsOccupiedPath(Color color, int rookCol, int kingToCol, int blockerCol, Color blockerColor) {
        BoardStub board = boardWithKingAndRook(color, rookCol);
        int row = homeRow(color);
        board.place(row, blockerCol, new Piece(PieceType.KNIGHT, blockerColor));

        assertFalse(rules.isLegalCastling(board, rights, row, 4, row, kingToCol));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7, 6, ROOK, 3, 4",
        "WHITE, 0, 2, ROOK, 3, 4",
        "BLACK, 7, 6, BISHOP, 3, 7"
    })
    void rejectsCastlingOutOfCheck(Color color, int rookCol, int kingToCol, PieceType attacker,
                                   int attackerRow, int attackerCol) {
        assertAttackPreventsCastling(color, rookCol, kingToCol, attacker, attackerRow, attackerCol);
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7, 6, ROOK, 3, 5",
        "WHITE, 0, 2, ROOK, 3, 3",
        "BLACK, 7, 6, BISHOP, 3, 2",
        "WHITE, 7, 6, PAWN, 6, 6"
    })
    void rejectsAttackedCrossingSquare(Color color, int rookCol, int kingToCol, PieceType attacker,
                                       int attackerRow, int attackerCol) {
        assertAttackPreventsCastling(color, rookCol, kingToCol, attacker, attackerRow, attackerCol);
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7, 6, ROOK, 3, 6",
        "WHITE, 0, 2, ROOK, 3, 2",
        "BLACK, 7, 6, ROOK, 3, 6",
        "BLACK, 0, 2, ROOK, 3, 2"
    })
    void rejectsAttackedLandingSquare(Color color, int rookCol, int kingToCol, PieceType attacker,
                                      int attackerRow, int attackerCol) {
        assertAttackPreventsCastling(color, rookCol, kingToCol, attacker, attackerRow, attackerCol);
    }

    private void assertAttackPreventsCastling(Color color, int rookCol, int kingToCol, PieceType attacker,
                                              int attackerRow, int attackerCol) {
        BoardStub board = boardWithKingAndRook(color, rookCol);
        board.place(attackerRow, attackerCol, new Piece(attacker, opponentOf(color)));
        int row = homeRow(color);

        assertFalse(rules.isLegalCastling(board, rights, row, 4, row, kingToCol));
    }

    private Color opponentOf(Color color) {
        return color == Color.WHITE ? Color.BLACK : Color.WHITE;
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 0, 2, 3, 1",
        "WHITE, 7, 6, 3, 7",
        "WHITE, 0, 2, 3, 0",
        "BLACK, 0, 2, 3, 1"
    })
    void allowsAttackedRookAndBFileSquares(Color color, int rookCol, int kingToCol, int attackerRow,
                                           int attackerCol) {
        BoardStub board = boardWithKingAndRook(color, rookCol);
        board.place(attackerRow, attackerCol, new Piece(PieceType.ROOK, opponentOf(color)));
        int row = homeRow(color);

        assertTrue(rules.isLegalCastling(board, rights, row, 4, row, kingToCol));
    }

    @Test
    void ignoresBlockedAttackers() {
        BoardStub board = boardWithKingAndRook(Color.WHITE, 7);
        board.place(0, 4, new Piece(PieceType.ROOK, Color.BLACK));
        board.place(5, 4, new Piece(PieceType.PAWN, Color.WHITE));

        assertTrue(rules.isLegalCastling(board, rights, 7, 4, 7, 6));
    }

    @Test
    void leavesBoardAndRightsUnchanged() {
        BoardStub board = whiteKingWithBothRooks();
        Piece[][] before = snapshot(board);

        assertTrue(rules.isLegalCastling(board, rights, 7, 4, 7, 6));
        assertFalse(rules.isLegalCastling(board, rights, 7, 4, 7, 5));

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                assertSame(before[row][col], board.getPieceAt(row, col));
            }
        }
        assertTrue(rights.canCastleKingside(Color.WHITE));
        assertTrue(rights.canCastleQueenside(Color.WHITE));
        assertTrue(rights.canCastleKingside(Color.BLACK));
        assertTrue(rights.canCastleQueenside(Color.BLACK));
    }

    private Piece[][] snapshot(Board board) {
        Piece[][] copy = new Piece[8][8];
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                copy[row][col] = board.getPieceAt(row, col);
            }
        }

        return copy;
    }

    @ParameterizedTest
    @CsvSource({
        "BLACK, 7",
        "WHITE, 0"
    })
    void rejectsKingOnTheOtherColorsHomeRow(Color kingColor, int row) {
        BoardStub board = boardWithKingAndRook(kingColor, 7);
        Piece king = board.getPieceAt(homeRow(kingColor), 4);
        board.place(homeRow(kingColor), 4, null);
        board.place(row, 4, king);

        assertFalse(rules.isLegalCastling(board, rights, row, 4, row, 6));
    }

    private BoardStub whiteKingWithBothRooks() {
        BoardStub board = boardWithKingAndRook(Color.WHITE, 7);
        board.place(7, 0, new Piece(PieceType.ROOK, Color.WHITE));

        return board;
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
