package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MovementValidatorTest {
    private final MovementValidator validator = new MovementValidator();

    @ParameterizedTest
    @CsvSource({
        "-1, 3, 1, 4",
        "8, 3, 6, 4",
        "3, -1, 4, 1",
        "3, 8, 4, 6"
    })
    void rejectsOutOfBoundsSource(int fromRow, int fromCol, int toRow, int toCol) {
        assertFalse(validator.isValidMovement(new BoardStub(), fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "0, 0, 1, 2",
        "1, 2, 0, 0",
        "7, 7, 6, 5",
        "6, 5, 7, 7",
        "2, 0, 0, 1",
        "0, 1, 2, 0",
        "5, 7, 7, 6",
        "7, 6, 5, 7"
    })
    void acceptsInBoundsEdgeAndCornerMoves(int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithWhiteKnight(fromRow, fromCol);

        assertTrue(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "5, 4",
        "5, 2",
        "1, 4",
        "1, 2",
        "4, 5",
        "4, 1",
        "2, 5",
        "2, 1"
    })
    void acceptsKnightDirections(int toRow, int toCol) {
        assertTrue(validator.isValidMovement(boardWithWhiteKnight(3, 3), 3, 3, toRow, toCol));
    }

    @ParameterizedTest
    @CsvSource({
        "3, 3",
        "5, 3",
        "3, 5",
        "4, 4",
        "5, 5",
        "6, 4",
        "4, 6",
        "4, 3",
        "3, 4"
    })
    void rejectsInvalidDisplacement(int toRow, int toCol) {
        assertFalse(validator.isValidMovement(boardWithWhiteKnight(3, 3), 3, 3, toRow, toCol));
    }

    @Test
    void rejectsFriendlyDestination() {
        BoardStub board = boardWithWhiteKnight(3, 3);
        board.place(5, 4, new Piece(PieceType.PAWN, Color.WHITE));

        assertFalse(validator.isValidMovement(board, 3, 3, 5, 4));
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, BLACK",
        "BLACK, WHITE"
    })
    void acceptsOpposingDestination(Color knightColor, Color targetColor) {
        BoardStub board = new BoardStub();
        Piece knight = new Piece(PieceType.KNIGHT, knightColor);
        Piece target = new Piece(PieceType.PAWN, targetColor);
        board.place(3, 3, knight);
        board.place(5, 4, target);

        assertTrue(validator.isValidMovement(board, 3, 3, 5, 4));
        assertSame(knight, board.getPieceAt(3, 3));
        assertSame(target, board.getPieceAt(5, 4));
    }

    @Test
    void acceptsBlackKnightOnEmptyDestination() {
        BoardStub board = new BoardStub();
        board.place(3, 3, new Piece(PieceType.KNIGHT, Color.BLACK));

        assertTrue(validator.isValidMovement(board, 3, 3, 5, 4));
    }

    @ParameterizedTest
    @EnumSource(value = PieceType.class, names = "PAWN")
    void rejectsUnsupportedPieceTypes(PieceType type) {
        BoardStub board = new BoardStub();
        board.place(3, 3, new Piece(type, Color.WHITE));

        assertFalse(validator.isValidMovement(board, 3, 3, 5, 4));
    }

    @ParameterizedTest
    @EnumSource(value = PieceType.class, names = "PAWN")
    void rejectsUnsupportedPiecesOnRookGeometry(PieceType type) {
        BoardStub board = new BoardStub();
        board.place(3, 3, new Piece(type, Color.WHITE));

        assertFalse(validator.isValidMovement(board, 3, 3, 3, 6));
    }

    @ParameterizedTest
    @EnumSource(value = PieceType.class, names = "PAWN")
    void rejectsUnsupportedPiecesOnBishopGeometry(PieceType type) {
        BoardStub board = new BoardStub();
        board.place(3, 3, new Piece(type, Color.WHITE));

        assertFalse(validator.isValidMovement(board, 3, 3, 5, 5));
    }

    @ParameterizedTest
    @CsvSource({
        "4, 3",
        "4, 4"
    })
    void rejectsUnsupportedPieceOnKingGeometry(int toRow, int toCol) {
        BoardStub board = new BoardStub();
        board.place(3, 3, new Piece(PieceType.PAWN, Color.WHITE));

        assertFalse(validator.isValidMovement(board, 3, 3, toRow, toCol));
    }

    @Test
    void acceptsKnightSurroundedByPieces() {
        BoardStub board = boardWithWhiteKnight(3, 3);
        for (int row = 2; row <= 4; row++) {
            for (int col = 2; col <= 4; col++) {
                if (row != 3 || col != 3) {
                    board.place(row, col, new Piece(PieceType.PAWN, Color.BLACK));
                }
            }
        }

        assertTrue(validator.isValidMovement(board, 3, 3, 5, 4));
    }

    @ParameterizedTest
    @CsvSource({
        "3, 6",
        "6, 3"
    })
    void rejectsKnightStraightLineMoves(int toRow, int toCol) {
        assertFalse(validator.isValidMovement(boardWithWhiteKnight(3, 3), 3, 3, toRow, toCol));
    }

    private BoardStub boardWithWhiteKnight(int row, int col) {
        BoardStub board = new BoardStub();
        board.place(row, col, new Piece(PieceType.KNIGHT, Color.WHITE));

        return board;
    }

    @ParameterizedTest
    @CsvSource({
        "1, 3, -1, 4",
        "6, 3, 8, 4",
        "3, 1, 4, -1",
        "3, 6, 4, 8"
    })
    void rejectsOutOfBoundsDestination(int fromRow, int fromCol, int toRow, int toCol) {
        BoardStub board = boardWithWhiteKnight(fromRow, fromCol);

        assertFalse(validator.isValidMovement(board, fromRow, fromCol, toRow, toCol));
    }

    @Test
    void rejectsEmptySource() {
        assertFalse(validator.isValidMovement(new BoardStub(), 3, 3, 5, 4));
    }
}
