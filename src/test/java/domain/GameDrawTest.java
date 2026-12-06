package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameDrawTest {
    private static final int[][] WHITE_KNIGHT_CYCLE = {
        {1, 0}, {2, 2}, {4, 3}, {5, 1}, {6, 3}, {4, 2}, {5, 0}, {3, 1}
    };
    private static final int[][] BLACK_KNIGHT_CYCLE = {
        {1, 4}, {2, 6}, {4, 7}, {5, 5}, {6, 7}, {4, 6}, {5, 4}, {6, 6},
        {4, 5}, {5, 7}, {6, 5}, {4, 4}, {5, 6}, {3, 5}
    };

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

    @ParameterizedTest
    @CsvSource({"Ke2 Pe5 kb8 re8 pd7, 4, false", "Ke2 Pe5 kb8 rf8 pd7, 4, true",
        "Ke2 Ne5 kb8 rf8 pd7, 4, false", "Ke2 Pc5 kb8 rf8 pd7, 2, true"})
    void repetitionCountsOnlyLegalEnPassant(String position, int pawnFile, boolean captureAvailable) {
        Game game = new Game();
        assertTrue(game.tryMove(7, 6, 5, 5));
        GameOutcomeBoards.arrange(game.getBoard(), position);
        assertTrue(game.tryMove(1, 3, 3, 3));
        assertEquals(captureAvailable, game.isLegalMove(3, pawnFile, 2, 3));

        for (int cycle = 0; cycle < 2; cycle++) {
            assertTrue(game.tryMove(6, 4, 6, 3));
            assertTrue(game.tryMove(0, 1, 0, 2));
            assertTrue(game.tryMove(6, 3, 6, 4));
            assertTrue(game.tryMove(0, 2, 0, 1));
        }
        assertEquals(!captureAvailable, game.claimDraw());
    }

    @Test
    void captureCanLeaveInsufficientMaterial() {
        Game game = new Game();
        GameOutcomeBoards.arrange(game.getBoard(), "Ka1 Nc4 kh8 bd6");

        assertTrue(game.tryMove(4, 2, 2, 3));
        assertEquals(GameOutcome.INSUFFICIENT_MATERIAL, game.getOutcome());
        assertFalse(game.canSelectPiece(0, 7));
    }

    @ParameterizedTest
    @CsvSource({"quiet, true", "pawn, false", "capture, false"})
    void moveCountClaimDistinguishesQuietMovesFromResets(String move, boolean claimAvailable) {
        Game game = quietEndgame(99);
        assertFalse(game.claimDraw());
        if (move.equals("pawn")) {
            assertTrue(game.tryMove(1, 7, 2, 7));
        } else {
            if (move.equals("capture")) {
                game.getBoard().movePiece(6, 1, 4, 5);
            }
            assertTrue(game.tryMove(6, 6, 4, 5));
        }
        assertEquals(claimAvailable, game.claimDraw());
        assertEquals(claimAvailable ? GameOutcome.MOVE_COUNT_DRAW : GameOutcome.ONGOING, game.getOutcome());
    }

    @Test
    void declaresTheQualifyingHundredthHalfMove() {
        Game game = quietEndgame(99);
        assertFalse(game.claimDraw());
        assertFalse(game.claimDraw(1, 7, 2, 7, null));
        assertTrue(game.claimDraw(6, 6, 4, 5, null));
        assertEquals(GameOutcome.MOVE_COUNT_DRAW, game.getOutcome());
    }

    @Test
    void oneHundredFiftyQuietHalfMovesEndTheGame() {
        Game game = quietEndgame(149);
        assertEquals(GameOutcome.ONGOING, game.getOutcome());
        playQuietMove(game, 149);
        assertEquals(GameOutcome.MOVE_COUNT_DRAW, game.getOutcome());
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

    private static Game quietEndgame(int halfMoves) {
        Game game = new Game();
        GameOutcomeBoards.arrange(game.getBoard(), "Ka1 Na7 Pb2 kh8 ne7 ph7");
        // The independent 8- and 14-move cycles keep fivefold repetition out of the clock tests.
        for (int ply = 0; ply < halfMoves; ply++) {
            playQuietMove(game, ply);
        }
        return game;
    }

    private static void playQuietMove(Game game, int ply) {
        int[][] cycle = ply % 2 == 0 ? WHITE_KNIGHT_CYCLE : BLACK_KNIGHT_CYCLE;
        int move = ply / 2;
        int[] from = cycle[move % cycle.length];
        int[] to = cycle[(move + 1) % cycle.length];
        assertTrue(game.tryMove(from[0], from[1], to[0], to[1]), "Quiet half-move " + (ply + 1));
    }
}
