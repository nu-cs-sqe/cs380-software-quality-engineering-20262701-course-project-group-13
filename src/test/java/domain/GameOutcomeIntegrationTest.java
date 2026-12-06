package domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameOutcomeIntegrationTest {
    private static final int BOARD_SIZE = 8;

    @ParameterizedTest(name = "{0}")
    @CsvSource(value = {
        "Fool's Mate | f2f3 e7e5 g2g4 d8h4 | WHITE | true | BLACK_WINS",
        "White mate | e2e4 f7f6 d2d4 g7g5 d1h5 | BLACK | true | WHITE_WINS",
        "Stalemate | e2e3 a7a5 d1h5 a8a6 h5a5 h7h5 a5c7 a6h6 h2h4 f7f6 c7d7 e8f7 "
                + "d7b7 d8d3 b7b8 d3h7 b8c8 f7g6 c8e6 | BLACK | false | STALEMATE"
    }, delimiter = '|')
    void evaluatesCompletedMoveSequences(String scenario, String moves, Color active, boolean checked,
                                         GameOutcome expected) {
        Game game = new Game();
        play(game, moves);
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertEquals(active, game.getActiveColor(), scenario);
        assertEquals(checked, game.isInCheck(), scenario);
        assertEquals(expected, game.evaluateOrdinaryOutcome(), scenario);
        assertEquals(expected, game.evaluateOrdinaryOutcome(), scenario);
        assertSame(board, game.getBoard());
        assertEquals(active, game.getActiveColor());
        assertUnchanged(board, before);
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
