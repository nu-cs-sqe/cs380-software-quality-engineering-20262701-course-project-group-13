package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameDrawTest {
    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void claimsCurrentRepetitionAndResets(boolean superKnights) {
        Game game = new Game(superKnights);
        assertFalse(game.claimDraw());
        repeatStartingPosition(game);
        assertFalse(game.claimDraw());
        repeatStartingPosition(game);
        assertEquals(GameOutcome.ONGOING, game.getOutcome());
        assertTrue(game.claimDraw());
        assertEquals(GameOutcome.REPETITION_DRAW, game.getOutcome());
        assertFalse(game.tryMove(6, 4, 4, 4));
        assertFalse(game.claimDraw());
        assertFalse(game.agreeDraw());

        game.startNewGame();
        repeatStartingPosition(game);
        assertFalse(game.claimDraw());
        assertEquals(GameOutcome.ONGOING, game.getOutcome());
    }

    @Test
    void claimWithMovePreservesTheFinalBoard() {
        Game game = new Game();
        repeatStartingPosition(game);
        assertTrue(game.tryMove(7, 6, 5, 5));
        assertTrue(game.tryMove(0, 6, 2, 5));
        assertTrue(game.tryMove(5, 5, 7, 6));
        Board board = game.getBoard();
        Piece knight = board.getPieceAt(2, 5);

        assertFalse(game.claimDraw(2, 5, -1, 6, null));
        assertFalse(game.claimDraw(2, 5, 0, 6, PieceType.QUEEN));
        assertFalse(game.claimDraw(1, 4, 3, 4, null));
        assertTrue(game.claimDraw(2, 5, 0, 6, null));
        assertEquals(GameOutcome.REPETITION_DRAW, game.getOutcome());
        assertSame(board, game.getBoard());
        assertSame(knight, board.getPieceAt(2, 5));
        assertEquals(Color.BLACK, game.getActiveColor());
        assertFalse(game.claimDraw(2, 5, 0, 6, null));
    }

    @Test
    void fifthOccurrenceIsAutomatic() {
        Game game = new Game();
        for (int cycle = 0; cycle < 3; cycle++) {
            repeatStartingPosition(game);
            assertEquals(GameOutcome.ONGOING, game.getOutcome());
        }
        repeatStartingPosition(game);
        assertEquals(GameOutcome.REPETITION_DRAW, game.getOutcome());
    }

    @Test
    void captureCanLeaveInsufficientMaterial() {
        Game game = new Game();
        GameOutcomeBoards.arrange(game.getBoard(), "Ka1 Nc4 kh8 bd6");

        assertTrue(game.tryMove(4, 2, 2, 3));
        assertEquals(GameOutcome.INSUFFICIENT_MATERIAL, game.getOutcome());
        assertFalse(game.canSelectPiece(0, 7));
    }

    @Test
    void acceptsDrawAgreementOnce() {
        Game game = new Game();
        Board board = game.getBoard();

        assertTrue(game.agreeDraw());
        assertFalse(game.agreeDraw());
        assertFalse(game.tryMove(6, 4, 4, 4));
        assertEquals(GameOutcome.AGREED_DRAW, game.getOutcome());
        assertSame(board, game.getBoard());
        assertEquals(Color.WHITE, game.getActiveColor());
    }

    private static void repeatStartingPosition(Game game) {
        assertTrue(game.tryMove(7, 6, 5, 5));
        assertTrue(game.tryMove(0, 6, 2, 5));
        assertTrue(game.tryMove(5, 5, 7, 6));
        assertTrue(game.tryMove(2, 5, 0, 6));
    }
}
