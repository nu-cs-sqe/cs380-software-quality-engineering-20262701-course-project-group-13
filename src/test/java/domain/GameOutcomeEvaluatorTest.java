package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameOutcomeEvaluatorTest {
    private static final int BOARD_SIZE = 8;

    private final GameOutcomeEvaluator evaluator = new GameOutcomeEvaluator();

    @Test
    void startingPositionHasLegalMoves() {
        Game game = new Game();
        Board board = game.getBoard();
        Piece[][] before = new Piece[BOARD_SIZE][BOARD_SIZE];
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                before[row][col] = board.getPieceAt(row, col);
            }
        }

        AttackDetector attackDetector = new AttackDetector();
        assertFalse(attackDetector.isInCheck(board, Color.WHITE));
        assertTrue(playSafeOpeningMove(attackDetector, 7, 1, 5, 2));
        assertTrue(playSafeOpeningMove(attackDetector, 7, 6, 5, 5));

        List<List<Integer>> acceptedMoves = new ArrayList<>();
        GameOutcome result = evaluator.evaluate(board, game.getActiveColor(), (fromRow, fromCol, toRow, toCol) -> {
            if (!playSafeOpeningMove(attackDetector, fromRow, fromCol, toRow, toCol)) {
                return false;
            }
            acceptedMoves.add(List.of(fromRow, fromCol, toRow, toCol));
            return true;
        });

        assertEquals(GameOutcome.ONGOING, result);
        assertEquals(1, acceptedMoves.size());
        assertEquals(Color.WHITE, game.getActiveColor());
        assertSame(board, game.getBoard());
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                assertSame(before[row][col], board.getPieceAt(row, col), "Changed square (" + row + ", " + col + ")");
            }
        }
    }

    private boolean playSafeOpeningMove(AttackDetector attackDetector, int fromRow, int fromCol,
                                        int toRow, int toCol) {
        Game trial = new Game();
        if (!trial.tryMove(fromRow, fromCol, toRow, toCol)) {
            return false;
        }
        assertFalse(attackDetector.isInCheck(trial.getBoard(), Color.WHITE));
        return true;
    }

    @ParameterizedTest
    @CsvSource({"WHITE, true, BLACK_WINS", "BLACK, true, WHITE_WINS", "WHITE, false, STALEMATE"})
    void classifiesTerminalOutcomeUsingControlledChecks(Color active, boolean checked, GameOutcome expected) {
        BoardStub empty = new BoardStub();
        List<Color> queried = new ArrayList<>();
        GameOutcomeEvaluator isolated = new GameOutcomeEvaluator((position, color) -> {
            assertSame(empty, position);
            queried.add(color);
            return checked;
        });

        GameOutcome actual = isolated.evaluate(empty, active, (fromRow, fromCol, toRow, toCol) -> {
            throw new AssertionError("An empty board has no move candidates");
        });

        assertEquals(expected, actual);
        assertEquals(List.of(active), queried);
    }

    @Test
    void stopsAfterFirstLegalMove() {
        BoardStub board = new BoardStub();
        board.place(1, 0, new Piece(PieceType.ROOK, Color.WHITE));
        board.place(7, 4, new Piece(PieceType.KING, Color.WHITE));
        board.place(0, 4, new Piece(PieceType.KING, Color.BLACK));
        List<List<Integer>> calls = new ArrayList<>();
        List<Integer> firstMove = List.of(1, 0, 0, 0);

        boolean available = evaluator.hasLegalMove(board, Color.WHITE, (fromRow, fromCol, toRow, toCol) -> {
            List<Integer> candidate = List.of(fromRow, fromCol, toRow, toCol);
            calls.add(candidate);
            return candidate.equals(firstMove);
        });

        assertTrue(available);
        assertEquals(List.of(firstMove), calls);
    }

    @ParameterizedTest
    @EnumSource(PieceType.class)
    void scansEveryPieceTypeThroughLastDestination(PieceType type) {
        BoardStub board = new BoardStub();
        board.place(0, 4, new Piece(PieceType.KING, Color.WHITE));
        board.place(6, 7, new Piece(type, Color.BLACK));
        List<List<Integer>> expectedCalls = new ArrayList<>();
        if (type != PieceType.KING) {
            board.place(6, 0, new Piece(PieceType.KING, Color.BLACK));
            appendDestinations(expectedCalls, 6, 0);
        }
        appendDestinations(expectedCalls, 6, 7);

        List<List<Integer>> calls = new ArrayList<>();
        List<Integer> lastMove = List.of(6, 7, 7, 7);
        assertTrue(evaluator.hasLegalMove(board, Color.BLACK, (fromRow, fromCol, toRow, toCol) -> {
            List<Integer> candidate = List.of(fromRow, fromCol, toRow, toCol);
            calls.add(candidate);
            return candidate.equals(lastMove);
        }));
        assertEquals(expectedCalls, calls);

        calls.clear();
        assertFalse(evaluator.hasLegalMove(board, Color.BLACK, (fromRow, fromCol, toRow, toCol) -> {
            calls.add(List.of(fromRow, fromCol, toRow, toCol));
            return false;
        }));
        assertEquals(expectedCalls, calls);
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void reportsOngoingWithAnAvailableMove(boolean checked) {
        BoardStub board = new BoardStub();
        board.place(0, 2, new Piece(PieceType.KING, Color.WHITE));
        board.place(2, 0, new Piece(PieceType.KING, Color.BLACK));
        if (checked) {
            board.place(1, 1, new Piece(PieceType.QUEEN, Color.BLACK));
        }
        assertEquals(checked, new AttackDetector().isInCheck(board, Color.WHITE));

        GameOutcome result = evaluator.evaluate(board, Color.WHITE,
                (fromRow, fromCol, toRow, toCol) -> fromRow == 0 && fromCol == 2 && toRow == 0 && toCol == 3);

        assertEquals(GameOutcome.ONGOING, result);
    }

    @ParameterizedTest
    @CsvSource({
        "WHITE, true, BLACK_WINS",
        "BLACK, true, WHITE_WINS",
        "WHITE, false, STALEMATE",
        "BLACK, false, STALEMATE"
    })
    void distinguishesTerminalOutcomesWhenNoMoveIsAvailable(Color activeColor, boolean checked,
                                                              GameOutcome expected) {
        Color opposingColor = activeColor == Color.WHITE ? Color.BLACK : Color.WHITE;
        BoardStub board = new BoardStub();
        board.place(0, 0, new Piece(PieceType.KING, activeColor));
        int kingRow = checked ? 2 : 1;
        int queenRow = checked ? 1 : 2;
        board.place(kingRow, 2, new Piece(PieceType.KING, opposingColor));
        board.place(queenRow, 1, new Piece(PieceType.QUEEN, opposingColor));
        assertEquals(checked, new AttackDetector().isInCheck(board, activeColor));

        GameOutcome result = evaluator.evaluate(board, activeColor, (fromRow, fromCol, toRow, toCol) -> false);

        assertEquals(expected, result);
    }

    private void appendDestinations(List<List<Integer>> calls, int fromRow, int fromCol) {
        for (int square = 0; square < 64; square++) {
            calls.add(List.of(fromRow, fromCol, square / 8, square % 8));
        }
    }
}
