package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameOutcomeIntegrationTest {
    private static final int BOARD_SIZE = 8;
    private static final String FOOLS_MATE = "f2f3 e7e5 g2g4 d8h4";
    private static final String STALEMATE = "e2e3 a7a5 d1h5 a8a6 h5a5 h7h5 a5c7 a6h6 h2h4 f7f6 c7d7 e8f7 "
            + "d7b7 d8d3 b7b8 d3h7 b8c8 f7g6 c8e6";

    @ParameterizedTest(name = "{0}")
    @CsvSource(value = {
        "Fool's Mate | " + FOOLS_MATE + " | WHITE | true | BLACK_WINS",
        "White mate | e2e4 f7f6 d2d4 g7g5 d1h5 | BLACK | true | WHITE_WINS",
        "Stalemate | " + STALEMATE + " | BLACK | false | STALEMATE"
    }, delimiter = '|')
    void evaluatesCompletedMoveSequences(String scenario, String moves, Color active, boolean checked,
                                         GameOutcome expected) {
        Game game = new Game();
        play(game, moves);
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertEquals(active, game.getActiveColor(), scenario);
        assertEquals(checked, game.isInCheck(), scenario);
        assertEquals(expected, game.getOutcome(), scenario);
        assertEquals(expected, game.evaluateOutcome(), scenario);
        assertEquals(expected, game.evaluateOutcome(), scenario);
        assertSame(board, game.getBoard());
        assertEquals(active, game.getActiveColor());
        assertUnchanged(board, before);
    }

    @Test
    void promotionOnlyMovePreventsStalemate() {
        Game game = new Game();
        Board board = game.getBoard();
        GameOutcomeBoards.arrange(board, "Ka1 Ph7 kc2 qb3");
        Piece[][] before = snapshot(board);

        assertFalse(game.isInCheck());
        assertTrue(game.requiresPromotion(1, 7, 0, 7));
        assertEquals(GameOutcome.ONGOING, game.evaluateOutcome());
        assertFalse(new GameOutcomeEvaluator().hasLegalMove(board, Color.WHITE, (fromRow, fromCol, toRow, toCol) ->
                !(fromRow == 1 && fromCol == 7 && toRow == 0 && toCol == 7)
                        && game.isLegalOrdinaryMove(board, Color.WHITE, fromRow, fromCol, toRow, toCol)));
        assertEquals(Color.WHITE, game.getActiveColor());
        assertSame(board, game.getBoard());
        assertUnchanged(board, before);
    }

    @ParameterizedTest
    @CsvSource({"QUEEN, true, WHITE_WINS", "BISHOP, false, INSUFFICIENT_MATERIAL"})
    void promotionChoiceDeterminesOutcome(PieceType choice, boolean checked, GameOutcome expected) {
        Game game = new Game();
        Board board = game.getBoard();
        GameOutcomeBoards.arrange(board, "Kg6 Pf7 kh8");

        assertTrue(game.requiresPromotion(1, 5, 0, 5));
        assertTrue(game.tryMove(1, 5, 0, 5, choice));
        assertEquals(Color.BLACK, game.getActiveColor());
        assertSame(board, game.getBoard());
        assertNull(board.getPieceAt(1, 5));
        assertEquals(choice, board.getPieceAt(0, 5).getType());
        assertEquals(checked, game.isInCheck());
        assertEquals(expected, game.getOutcome());
        assertEquals(expected, game.evaluateOutcome());
        assertEquals(choice == PieceType.BISHOP, game.isLegalOrdinaryMove(board, Color.BLACK, 0, 7, 0, 6));
        assertFalse(game.tryMove(0, 7, 0, 6));
    }

    @Test
    void checkWithDefenseRemainsOngoingAndRejectionPreservesState() {
        Game game = new Game();
        play(game, "b1c3 b8c6 c3d5 c6b8 d5c7");
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertEquals(Color.BLACK, game.getActiveColor());
        assertTrue(game.isInCheck());
        assertEquals(GameOutcome.ONGOING, game.getOutcome());
        assertFalse(game.tryMove(0, 1, 2, 0));
        assertSame(board, game.getBoard());
        assertEquals(Color.BLACK, game.getActiveColor());
        assertEquals(GameOutcome.ONGOING, game.getOutcome());
        assertUnchanged(board, before);

        assertTrue(game.tryMove(0, 3, 1, 2));
        assertFalse(new AttackDetector().isInCheck(board, Color.BLACK));
        assertEquals(Color.WHITE, game.getActiveColor());
        assertEquals(GameOutcome.ONGOING, game.getOutcome());
    }

    @Test
    void isolatedLegalityRejectsTheOtherColorsPiece() {
        Game game = new Game();
        Board position = GameOutcomeBoards.position("Ke1 ke8 na8");

        assertTrue(game.isLegalOrdinaryMove(position, Color.BLACK, 0, 0, 2, 1));
        assertFalse(game.isLegalOrdinaryMove(position, Color.WHITE, 0, 0, 2, 1));
    }

    @Test
    void enPassantOnlyDefensePreventsMate() {
        Game game = new Game();
        play(game, "e2e3");
        Board board = game.getBoard();
        GameOutcomeBoards.arrange(board, "Kc4 Pe5 kc6 pd7 qb2 rb3");
        play(game, "d7d5");
        Piece[][] before = snapshot(board);

        assertTrue(game.isInCheck());
        assertFalse(new GameOutcomeEvaluator().hasLegalMove(board, Color.WHITE, (fromRow, fromCol, toRow, toCol) ->
                game.isLegalOrdinaryMove(board, Color.WHITE, fromRow, fromCol, toRow, toCol)));
        assertEquals(GameOutcome.ONGOING, game.evaluateOutcome());
        assertEquals(GameOutcome.ONGOING, game.evaluateOutcome());
        assertTrue(game.isLegalMove(3, 4, 2, 3));
        assertFalse(new GameOutcomeEvaluator().hasLegalMove(board, Color.WHITE, (fromRow, fromCol, toRow, toCol) ->
                !(fromRow == 3 && fromCol == 4 && toRow == 2 && toCol == 3)
                        && game.isLegalMove(fromRow, fromCol, toRow, toCol)));
        assertEquals(GameOutcome.ONGOING, game.getOutcome());
        assertEquals(Color.WHITE, game.getActiveColor());
        assertUnchanged(board, before);

        play(game, "e5d6");
        assertNull(board.getPieceAt(3, 3));
        assertSame(before[3][4], board.getPieceAt(2, 3));
        assertFalse(new AttackDetector().isInCheck(board, Color.WHITE));
    }

    @Test
    void evaluatesCompletedCastle() {
        Game game = new Game();
        Board board = game.getBoard();
        GameOutcomeBoards.arrange(board, "Ke1 Rh1 ke8");
        Piece[][] before = snapshot(board);

        assertFalse(game.isLegalOrdinaryMove(board, Color.WHITE, 7, 4, 7, 6));
        assertTrue(game.isLegalMove(7, 4, 7, 6));
        assertTrue(game.isLegalMove(7, 4, 7, 6));
        assertEquals(Color.WHITE, game.getActiveColor());
        assertUnchanged(board, before);
        assertFalse(game.tryMove(7, 4, 7, 6, PieceType.QUEEN));
        assertUnchanged(board, before);

        play(game, "e1g1");
        assertSame(before[7][4], board.getPieceAt(7, 6));
        assertSame(before[7][7], board.getPieceAt(7, 5));
        assertNull(board.getPieceAt(7, 4));
        assertNull(board.getPieceAt(7, 7));
        assertEquals(Color.BLACK, game.getActiveColor());
        assertFalse(game.isInCheck());
        assertEquals(GameOutcome.ONGOING, game.getOutcome());
        assertEquals(GameOutcome.ONGOING, game.evaluateOutcome());
    }

    @ParameterizedTest
    @CsvSource(value = {
        FOOLS_MATE + " | WHITE | BLACK_WINS | b1c3",
        "e2e4 f7f6 d2d4 g7g5 d1h5 | BLACK | WHITE_WINS | g8f6",
        STALEMATE + " | BLACK | STALEMATE | g8f6"
    }, delimiter = '|')
    void terminalGameRejectsSelectionAndMovesUntilRestart(String moves, Color active,
                                                          GameOutcome outcome, String attemptedMove) {
        Game game = new Game();
        play(game, moves);
        Board endedBoard = game.getBoard();
        assertTerminalRejection(game, endedBoard, active, outcome, attemptedMove);

        // Game's existing Board API exposes the board. A legal candidate on this changed fixture
        // makes the stored terminal guard observable separately from the ordinary legality rules.
        GameOutcomeBoards.arrange(endedBoard, "Ke1 Nb1 Rh1 ke8 ng8 ra8");
        assertTrue(game.isLegalMove(row(attemptedMove, 0), col(attemptedMove, 0),
                row(attemptedMove, 2), col(attemptedMove, 2)));
        assertTerminalRejection(game, endedBoard, active, outcome, attemptedMove);
        int kingRow = active == Color.WHITE ? 7 : 0;
        int landingCol = active == Color.WHITE ? 6 : 2;
        boolean castlingRightRetained = outcome != GameOutcome.STALEMATE;
        assertEquals(castlingRightRetained, game.isLegalMove(kingRow, 4, kingRow, landingCol));
        Piece[][] beforeCastleAttempt = snapshot(endedBoard);
        assertFalse(game.tryMove(kingRow, 4, kingRow, landingCol));
        assertEquals(castlingRightRetained, game.isLegalMove(kingRow, 4, kingRow, landingCol));
        assertEquals(outcome, game.getOutcome());
        assertEquals(active, game.getActiveColor());
        assertUnchanged(endedBoard, beforeCastleAttempt);

        game.startNewGame();
        assertEquals(GameOutcome.ONGOING, game.getOutcome());
        assertEquals(Color.WHITE, game.getActiveColor());
        assertNotSame(endedBoard, game.getBoard());
        assertStartingPosition(game.getBoard());
        assertTrue(game.canSelectPiece(7, 1));
        play(game, "b1c3");
        assertEquals(Color.BLACK, game.getActiveColor());
    }

    private void assertTerminalRejection(Game game, Board board, Color active,
                                         GameOutcome outcome, String attemptedMove) {
        Piece[][] before = snapshot(board);
        int fromRow = row(attemptedMove, 0);
        int fromCol = col(attemptedMove, 0);
        assertFalse(game.canSelectPiece(fromRow, fromCol));
        assertFalse(game.tryMove(fromRow, fromCol, row(attemptedMove, 2), col(attemptedMove, 2)));
        assertEquals(outcome, game.getOutcome());
        assertEquals(active, game.getActiveColor());
        assertSame(board, game.getBoard());
        assertUnchanged(board, before);
    }

    private void assertStartingPosition(Board board) {
        Board expected = new Board();
        expected.setupStartingPosition();
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece original = expected.getPieceAt(row, col);
                Piece restored = board.getPieceAt(row, col);
                if (original == null) {
                    assertNull(restored);
                } else {
                    assertEquals(original.getType(), restored.getType());
                    assertEquals(original.getColor(), restored.getColor());
                }
            }
        }
    }

    private void play(Game game, String moves) {
        for (String move : moves.split(" ")) {
            assertTrue(game.tryMove(row(move, 0), col(move, 0), row(move, 2), col(move, 2)), move);
        }
    }

    private int row(String coordinates, int offset) {
        return '8' - coordinates.charAt(offset + 1);
    }

    private int col(String coordinates, int offset) {
        return coordinates.charAt(offset) - 'a';
    }

    private Piece[][] snapshot(Board board) {
        Piece[][] pieces = new Piece[BOARD_SIZE][BOARD_SIZE];
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                pieces[row][col] = board.getPieceAt(row, col);
            }
        }
        return pieces;
    }

    private void assertUnchanged(Board board, Piece[][] before) {
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                assertSame(before[row][col], board.getPieceAt(row, col), "Changed square (" + row + ", " + col + ")");
            }
        }
    }
}
