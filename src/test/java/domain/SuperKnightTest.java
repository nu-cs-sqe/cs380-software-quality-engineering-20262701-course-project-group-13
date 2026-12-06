package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuperKnightTest {
    private final MovementValidator validator = new MovementValidator();
    private final AttackDetector detector = new AttackDetector();

    @ParameterizedTest
    @CsvSource({"1, 1", "1, 5", "7, 1", "7, 5", "2, 0", "2, 6", "6, 0", "6, 6"})
    void longJumpsDependOnMode(int row, int col) {
        assertJumpAndAttack(knightAtD4(KnightMovement.SUPER), row, col, true);
        assertJumpAndAttack(knightAtD4(KnightMovement.STANDARD), row, col, false);
    }

    @ParameterizedTest
    @CsvSource({"2, 2, true", "3, 1, true", "1, 2, false", "2, 1, false",
        "1, 0, false", "3, 3, false", "4, 3, false"})
    void checksShortJumpAndNearMissBoundaries(int row, int col, boolean valid) {
        assertJumpAndAttack(knightAtD4(KnightMovement.SUPER), row, col, valid);
    }

    @ParameterizedTest
    @CsvSource({"-1, 1", "8, 1", "2, -1", "2, 8"})
    void rejectsOffBoardTargets(int row, int col) {
        assertJumpAndAttack(knightAtD4(KnightMovement.SUPER), row, col, false);
    }

    @Test
    void defendsFriendlyDestinationWithoutMovingOntoIt() {
        BoardStub board = knightAtD4(KnightMovement.SUPER);
        board.place(1, 1, new Piece(PieceType.PAWN, Color.WHITE));

        assertFalse(validator.isValidMovement(board, 4, 3, 1, 1));
        assertTrue(detector.isSquareAttacked(board, 1, 1, Color.WHITE));
    }

    @Test
    void capturesWithLongJump() {
        Game game = new Game(true);
        Board board = game.getBoard();
        board.movePiece(1, 3, 4, 3);
        Piece knight = board.getPieceAt(7, 1);
        Piece jumpedPawn = board.getPieceAt(6, 2);

        assertTrue(game.tryMove(7, 1, 4, 3));

        assertSame(knight, board.getPieceAt(4, 3));
        assertSame(jumpedPawn, board.getPieceAt(6, 2));
        assertNull(board.getPieceAt(7, 1));
        assertEquals(Color.BLACK, game.getActiveColor());
    }

    @Test
    void longJumpCanGiveCheck() {
        Game game = new Game(true);
        game.getBoard().movePiece(7, 1, 6, 4);

        assertTrue(game.tryMove(6, 4, 3, 2));
        assertEquals(Color.BLACK, game.getActiveColor());
        assertTrue(game.isInCheck());
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void kingSafetyUsesModeInPreview(boolean superKnights) {
        Game game = new Game(superKnights);
        Board board = game.getBoard();
        board.movePiece(0, 1, 3, 1);
        board.movePiece(7, 4, 5, 5);
        Piece king = board.getPieceAt(5, 5);

        assertFalse(game.isInCheck());
        assertEquals(!superKnights, game.tryMove(5, 5, 5, 4));

        if (superKnights) {
            assertSame(king, board.getPieceAt(5, 5));
            assertNull(board.getPieceAt(5, 4));
            assertEquals(Color.WHITE, game.getActiveColor());
        } else {
            assertSame(king, board.getPieceAt(5, 4));
            assertNull(board.getPieceAt(5, 5));
            assertEquals(Color.BLACK, game.getActiveColor());
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void castlingChecksLongJumpAttacks(boolean superKnights) {
        Game game = new Game(superKnights);
        Board board = game.getBoard();
        board.movePiece(7, 5, 6, 4);
        board.movePiece(7, 6, 5, 5);
        // From d4, the knight attacks the crossing square f1 only in Super Knights mode.
        board.movePiece(0, 1, 4, 3);
        Piece king = board.getPieceAt(7, 4);
        Piece rook = board.getPieceAt(7, 7);

        assertFalse(game.isInCheck());
        assertEquals(!superKnights, game.tryMove(7, 4, 7, 6));
        assertSame(king, board.getPieceAt(7, superKnights ? 4 : 6));
        assertSame(rook, board.getPieceAt(7, superKnights ? 7 : 5));
        assertEquals(superKnights ? Color.WHITE : Color.BLACK, game.getActiveColor());
    }

    private static BoardStub knightAtD4(KnightMovement movement) {
        BoardStub board = new BoardStub(movement);
        board.place(4, 3, new Piece(PieceType.KNIGHT, Color.WHITE));
        return board;
    }

    private void assertJumpAndAttack(Board board, int row, int col, boolean expected) {
        assertEquals(expected, validator.isValidMovement(board, 4, 3, row, col));
        assertEquals(expected, detector.isSquareAttacked(board, row, col, Color.WHITE));
    }
}
