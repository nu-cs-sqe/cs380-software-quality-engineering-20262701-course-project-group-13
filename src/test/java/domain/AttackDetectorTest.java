package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AttackDetectorTest {
    private final AttackDetector detector = new AttackDetector();

    @Test
    void rejectsNullInputs() {
        Board board = new Board();
        assertThrows(NullPointerException.class, () -> detector.isSquareAttacked(null, 3, 3, Color.WHITE));
        assertThrows(NullPointerException.class, () -> detector.isSquareAttacked(board, 3, 3, null));
        assertThrows(NullPointerException.class, () -> detector.isInCheck(null, Color.WHITE));
        assertThrows(NullPointerException.class, () -> detector.isInCheck(board, null));
    }

    @ParameterizedTest
    @CsvSource({"-1, 3", "8, 3", "3, -1", "3, 8"})
    void rejectsOutOfBoundsTargets(int row, int col) {
        BoardStub board = positionWith(3, 3, PieceType.QUEEN, Color.WHITE);
        assertFalse(detector.isSquareAttacked(board, row, col, Color.WHITE));
    }

    @ParameterizedTest
    @CsvSource({
        "2, 1, 0, 0", "2, 6, 0, 7", "5, 1, 7, 0", "5, 6, 7, 7",
        "3, 2, 1, 1", "3, 5, 1, 6", "4, 2, 6, 1", "4, 5, 6, 6",
        "0, 0, 2, 1", "0, 7, 2, 6", "7, 0, 5, 1", "7, 7, 5, 6"
    })
    void detectsAttacksAtBoardBoundaries(int fromRow, int fromCol, int row, int col) {
        BoardStub board = positionWith(fromRow, fromCol, PieceType.KNIGHT, Color.WHITE);
        assertTrue(detector.isSquareAttacked(board, row, col, Color.WHITE));
    }

    @Test
    void ignoresMissingOrWrongColorAttackers() {
        BoardStub empty = new BoardStub();
        BoardStub blackRook = positionWith(3, 3, PieceType.ROOK, Color.BLACK);

        assertFalse(detector.isSquareAttacked(empty, 3, 6, Color.WHITE));
        assertFalse(detector.isSquareAttacked(blackRook, 3, 6, Color.WHITE));
        assertTrue(detector.isSquareAttacked(blackRook, 3, 6, Color.BLACK));
    }

    @ParameterizedTest
    @EnumSource(PieceType.class)
    void piecesDoNotAttackTheirOwnSquare(PieceType type) {
        BoardStub board = positionWith(3, 3, type, Color.WHITE);
        assertFalse(detector.isSquareAttacked(board, 3, 3, Color.WHITE));
    }

    @ParameterizedTest
    @CsvSource({
        "ROOK, 3, 0, true", "ROOK, 3, 7, true", "ROOK, 0, 3, true", "ROOK, 7, 3, true",
        "ROOK, 1, 1, false", "ROOK, 2, 5, false",
        "BISHOP, 0, 0, true", "BISHOP, 0, 6, true", "BISHOP, 6, 0, true", "BISHOP, 7, 7, true",
        "BISHOP, 3, 6, false", "BISHOP, 6, 3, false", "BISHOP, 2, 5, false",
        "QUEEN, 3, 7, true", "QUEEN, 7, 3, true", "QUEEN, 0, 0, true", "QUEEN, 7, 7, true",
        "QUEEN, 2, 5, false"
    })
    void recognizesSlidingPatterns(PieceType type, int row, int col, boolean expected) {
        BoardStub board = positionWith(3, 3, type, Color.WHITE);
        assertEquals(expected, detector.isSquareAttacked(board, row, col, Color.WHITE));
    }

    @ParameterizedTest
    @CsvSource({
        "ROOK, 3, 4, 3, 6", "ROOK, 2, 3, 0, 3",
        "BISHOP, 4, 4, 6, 6", "BISHOP, 2, 4, 0, 6",
        "QUEEN, 4, 3, 6, 3", "QUEEN, 4, 2, 6, 0"
    })
    void slidingAttacksStopAtFirstBlocker(PieceType type, int blockRow, int blockCol, int row, int col) {
        BoardStub board = positionWith(3, 3, type, Color.WHITE);
        board.place(blockRow, blockCol, new Piece(PieceType.PAWN, Color.BLACK));

        assertTrue(detector.isSquareAttacked(board, blockRow, blockCol, Color.WHITE));
        assertFalse(detector.isSquareAttacked(board, row, col, Color.WHITE));
    }

    @ParameterizedTest
    @CsvSource({"1, 2", "1, 4", "2, 1", "2, 5", "4, 1", "4, 5", "5, 2", "5, 4"})
    void knightsJumpInEveryDirection(int row, int col) {
        BoardStub board = positionWith(3, 3, PieceType.KNIGHT, Color.WHITE);
        board.place(2, 3, new Piece(PieceType.PAWN, Color.BLACK));
        board.place(4, 3, new Piece(PieceType.PAWN, Color.BLACK));
        board.place(3, 2, new Piece(PieceType.PAWN, Color.BLACK));
        board.place(3, 4, new Piece(PieceType.PAWN, Color.BLACK));

        assertTrue(detector.isSquareAttacked(board, row, col, Color.WHITE));
    }

    @ParameterizedTest
    @CsvSource({"3, 4", "4, 3", "4, 4", "5, 3", "3, 5", "5, 5", "6, 4", "4, 6"})
    void rejectsNonKnightPatterns(int row, int col) {
        BoardStub board = positionWith(3, 3, PieceType.KNIGHT, Color.WHITE);
        assertFalse(detector.isSquareAttacked(board, row, col, Color.WHITE));
    }

    @ParameterizedTest
    @CsvSource({
        "2, 2, true", "2, 3, true", "2, 4, true", "3, 2, true", "3, 4, true",
        "4, 2, true", "4, 3, true", "4, 4, true", "1, 3, false", "3, 5, false", "5, 5, false"
    })
    void recognizesAdjacentKingAttacks(int row, int col, boolean expected) {
        BoardStub board = positionWith(3, 3, PieceType.KING, Color.WHITE);
        assertEquals(expected, detector.isSquareAttacked(board, row, col, Color.WHITE));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 2, 2, true", "WHITE, 2, 4, true", "WHITE, 2, 3, false", "WHITE, 1, 3, false",
        "WHITE, 4, 2, false", "WHITE, 4, 4, false", "WHITE, 3, 4, false",
        "WHITE, 2, 5, false", "WHITE, 1, 4, false",
        "BLACK, 4, 2, true", "BLACK, 4, 4, true", "BLACK, 4, 3, false", "BLACK, 5, 3, false",
        "BLACK, 2, 2, false", "BLACK, 2, 4, false", "BLACK, 3, 2, false",
        "BLACK, 4, 1, false", "BLACK, 5, 2, false"
    })
    void pawnsAttackOnlyOneForwardDiagonal(Color color, int row, int col, boolean expected) {
        BoardStub board = positionWith(3, 3, PieceType.PAWN, color);
        assertEquals(expected, detector.isSquareAttacked(board, row, col, color));
    }

    @ParameterizedTest
    @CsvSource({"ROOK, 3, 6", "KNIGHT, 5, 4", "PAWN, 2, 4", "KING, 4, 4"})
    void targetOccupancyDoesNotChangeAttacks(PieceType type, int row, int col) {
        BoardStub board = positionWith(3, 3, type, Color.WHITE);
        assertTrue(detector.isSquareAttacked(board, row, col, Color.WHITE));

        board.place(row, col, new Piece(PieceType.PAWN, Color.WHITE));
        assertTrue(detector.isSquareAttacked(board, row, col, Color.WHITE));

        board.place(row, col, new Piece(PieceType.PAWN, Color.BLACK));
        assertTrue(detector.isSquareAttacked(board, row, col, Color.WHITE));
    }

    @Test
    void pinnedPieceStillAttacks() {
        BoardStub board = positionWith(6, 4, PieceType.KNIGHT, Color.WHITE);
        board.place(7, 4, new Piece(PieceType.KING, Color.WHITE));
        board.place(0, 4, new Piece(PieceType.ROOK, Color.BLACK));
        board.place(0, 7, new Piece(PieceType.KING, Color.BLACK));

        assertFalse(detector.isInCheck(board, Color.WHITE));
        assertTrue(detector.isSquareAttacked(board, 4, 5, Color.WHITE));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, 7, 4, BLACK, 2, 4, ROOK", "BLACK, 0, 4, WHITE, 1, 3, PAWN",
        "WHITE, 7, 4, BLACK, 5, 5, KNIGHT", "BLACK, 0, 4, WHITE, 5, 1, BISHOP"
    })
    void detectsCheckAgainstEitherKing(Color kingColor, int row, int col,
                                      Color attacker, int attackerRow, int attackerCol, PieceType type) {
        BoardStub board = positionWith(row, col, PieceType.KING, kingColor);
        board.place(attackerRow, attackerCol, new Piece(type, attacker));

        assertTrue(detector.isInCheck(board, kingColor));
    }

    @Test
    void startingKingsAreNotInCheck() {
        Game game = new Game();

        assertFalse(detector.isInCheck(game.getBoard(), Color.WHITE));
        assertFalse(detector.isInCheck(game.getBoard(), Color.BLACK));
    }

    @Test
    void friendlyAttacksDoNotPutKingInCheck() {
        BoardStub board = positionWith(7, 4, PieceType.KING, Color.WHITE);
        board.place(3, 4, new Piece(PieceType.ROOK, Color.WHITE));

        assertTrue(detector.isSquareAttacked(board, 7, 4, Color.WHITE));
        assertFalse(detector.isInCheck(board, Color.WHITE));
    }

    @Test
    void rejectsPositionWithoutQueriedKing() {
        BoardStub board = positionWith(0, 4, PieceType.KING, Color.BLACK);
        assertThrows(IllegalArgumentException.class, () -> detector.isInCheck(board, Color.WHITE));
    }

    @Test
    void queriesPreserveBoard() {
        BoardStub board = positionWith(7, 4, PieceType.KING, Color.WHITE);
        board.place(0, 4, new Piece(PieceType.ROOK, Color.BLACK));
        board.place(2, 5, new Piece(PieceType.PAWN, Color.WHITE));
        Piece[][] before = snapshot(board);

        assertTrue(detector.isSquareAttacked(board, 7, 4, Color.BLACK));
        assertTrue(detector.isInCheck(board, Color.WHITE));

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                assertSame(before[row][col], board.getPieceAt(row, col));
            }
        }
    }

    private static BoardStub positionWith(int row, int col, PieceType type, Color color) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(type, color));
        return board;
    }

    private static Piece[][] snapshot(Board board) {
        Piece[][] pieces = new Piece[8][8];
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                pieces[row][col] = board.getPieceAt(row, col);
            }
        }
        return pieces;
    }
}
