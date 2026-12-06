package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static domain.GameOutcomeBoards.col;
import static domain.GameOutcomeBoards.position;
import static domain.GameOutcomeBoards.row;
import static domain.GameOutcomeBoards.snapshot;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameOutcomePositionTest {
    private static final int BOARD_SIZE = 8;
    private final AttackDetector attackDetector = new AttackDetector();
    private final MovementValidator movementValidator = new MovementValidator();
    private final Game game = new Game();
    private final GameOutcomeEvaluator evaluator = new GameOutcomeEvaluator();

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "GE03, Kc6 Qb7 ka8, BLACK, true",
        "GE04, Ka1 qb2 kc3, WHITE, true",
        "GE05, Kd1 qb2 ng2 nc3 kc8, WHITE, true",
        "GE06, Ka1 pb2 kc2 nc3, WHITE, true",
        "GE07, Kh3 kf3 pg4 rh6, WHITE, true",
        "GE08, Kc7 Qb6 ka8, BLACK, false",
        "GE09, Ka1 kc2 qb3, WHITE, false",
        "GE11, Ka1 Na2 kc2 qb3 ra8, WHITE, false"
    })
    void checksAttackStatusInEndingFixtures(String caseId, String position, Color color, boolean checked) {
        assertEquals(checked, attackDetector.isInCheck(position(position), color), caseId);
    }

    @Test
    void detectsBothDoubleCheckSourcesIndependently() {
        assertTrue(attackDetector.isInCheck(position("Kh3 kf3 pg4"), Color.WHITE));
        assertTrue(attackDetector.isInCheck(position("Kh3 kf3 rh6"), Color.WHITE));
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "GE02, ka6 qb7 Kc8, c8, d8, ka6 qb7 Kd8, true",
        "GE10, Ka1 kc2 qb3 Ph3, h3, h4, Ka1 kc2 qb3 Ph4, false",
        "GE12, kf7 Kh7 rh8, h7, h8, kf7 Kh8, true",
        "GE13, Ka1 Nd1 qb2 kc3, d1, b2, Ka1 Nb2 kc3, true",
        "GE14, Ka8 Rb3 kc7 qa1, b3, a3, Ka8 Ra3 kc7 qa1, true",
        "GE15, Ka1 ka3 Pd3 rb5 ne6 qg7, d3, d4, Ka1 ka3 Pd4 rb5 ne6 qg7, true"
    })
    void verifiesGeometryAndAttackStatusForNamedMoves(String caseId, String before, String from, String to,
                                                     String after, boolean initiallyChecked) {
        Board board = position(before);

        assertEquals(initiallyChecked, attackDetector.isInCheck(board, Color.WHITE), caseId);
        assertTrue(movementValidator.isValidMovement(board, row(from), col(from), row(to), col(to)), caseId);
        assertFalse(attackDetector.isInCheck(position(after), Color.WHITE), caseId);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "GE11, Ka1 Na2 kc2 qb3 ra8, a2, c1, Ka1 Nc1 kc2 qb3 ra8, false",
        "GE16, Ke1 ra2 ka8, e1, e2, Ke2 ra2 ka8, false",
        "GE17, Ka1 qb2 kc3, a1, b2, Kb2 kc3, true",
        "GE18, Ke1 Re2 re8 ka8, e2, f2, Ke1 Rf2 re8 ka8, false",
        "GE19, Ke1 Re2 re8 bb4 ka8, e2, d2, Ke1 Rd2 re8 bb4 ka8, true",
        "GE20, Ke1 Rh1 re8 ka8, h1, h2, Ke1 Rh2 re8 ka8, true",
        "GE21, Ke1 Ra2 nf3 ka8, a2, e2, Ke1 Re2 nf3 ka8, true"
    })
    void identifiesAttacksAfterApparentDefenses(String caseId, String before, String from, String to,
                                               String after, boolean initiallyChecked) {
        Board board = position(before);

        assertEquals(initiallyChecked, attackDetector.isInCheck(board, Color.WHITE), caseId);
        assertTrue(movementValidator.isValidMovement(board, row(from), col(from), row(to), col(to)), caseId);
        assertTrue(attackDetector.isInCheck(position(after), Color.WHITE), caseId);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "GE03, Kc6 Qb7 ka8, BLACK, WHITE_WINS",
        "GE04, Ka1 qb2 kc3, WHITE, BLACK_WINS",
        "GE05, Kd1 qb2 ng2 nc3 kc8, WHITE, BLACK_WINS",
        "GE06, Ka1 pb2 kc2 nc3, WHITE, BLACK_WINS",
        "GE07, Kh3 kf3 pg4 rh6, WHITE, BLACK_WINS",
        "GE08, Kc7 Qb6 ka8, BLACK, STALEMATE",
        "GE09, Ka1 kc2 qb3, WHITE, STALEMATE",
        "GE11, Ka1 Na2 kc2 qb3 ra8, WHITE, STALEMATE"
    })
    void evaluatesPositionsWithoutLegalMoves(String caseId, String diagram, Color color, GameOutcome expected) {
        Board board = position(diagram);
        assertEquals(expected, evaluator.evaluate(board, color, probe(board, color)), caseId);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "GE02, ka6 qb7 Kc8, c8, d8",
        "GE10, Ka1 kc2 qb3 Ph3, h3, h4",
        "GE12, kf7 Kh7 rh8, h7, h8",
        "GE13, Ka1 Nd1 qb2 kc3, d1, b2",
        "GE14, Ka8 Rb3 kc7 qa1, b3, a3",
        "GE15, Ka1 ka3 Pd3 rb5 ne6 qg7, d3, d4"
    })
    void findsExactlyOneLegalMove(String caseId, String diagram, String from, String to) {
        Board board = position(diagram);
        GameOutcomeEvaluator.MoveProbe legality = probe(board, Color.WHITE);
        assertTrue(legality.isLegal(row(from), col(from), row(to), col(to)), caseId);
        assertEquals(GameOutcome.ONGOING, evaluator.evaluate(board, Color.WHITE, legality), caseId);
        assertFalse(evaluator.hasLegalMove(board, Color.WHITE, (fromRow, fromCol, toRow, toCol) ->
                !(fromRow == row(from) && fromCol == col(from) && toRow == row(to) && toCol == col(to))
                        && legality.isLegal(fromRow, fromCol, toRow, toCol)), caseId);
    }

    @ParameterizedTest(name = "{0}")
    @CsvSource({
        "GE16, Ke1 ra2 ka8, e1, e2, ONGOING",
        "GE17, Ka1 qb2 kc3, a1, b2, BLACK_WINS",
        "GE18, Ke1 Re2 re8 ka8, e2, f2, ONGOING",
        "GE19, Ke1 Re2 re8 bb4 ka8, e2, d2, ONGOING",
        "GE20, Ke1 Rh1 re8 ka8, h1, h2, ONGOING",
        "GE21, Ke1 Ra2 nf3 ka8, a2, e2, ONGOING",
        "GE22, Ke1 Re2 ke8, e2, e8, ONGOING"
    })
    void rejectsCandidateThroughSharedLegality(String caseId, String diagram, String from, String to,
                                                GameOutcome expected) {
        Board board = position(diagram);
        GameOutcomeEvaluator.MoveProbe legality = probe(board, Color.WHITE);
        assertFalse(legality.isLegal(row(from), col(from), row(to), col(to)), caseId);
        assertEquals(expected, evaluator.evaluate(board, Color.WHITE, legality), caseId);
    }

    @Test
    void repeatedEvaluationPreservesPosition() {
        GameOutcomeBoards.arrange(game.getBoard(), "Ka1 Nd1 qb2 kc3");
        Board board = game.getBoard();
        Piece[][] before = snapshot(board);

        assertTrue(game.isInCheck());
        assertEquals(GameOutcome.ONGOING, game.evaluateOrdinaryOutcome());
        assertEquals(GameOutcome.ONGOING, game.evaluateOrdinaryOutcome());
        assertSame(board, game.getBoard());
        assertEquals(Color.WHITE, game.getActiveColor());
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                assertSame(before[row][col], board.getPieceAt(row, col), "Changed square (" + row + ", " + col + ")");
            }
        }
    }

    private GameOutcomeEvaluator.MoveProbe probe(Board board, Color color) {
        return (fromRow, fromCol, toRow, toCol) ->
                game.isLegalMove(board, color, fromRow, fromCol, toRow, toCol);
    }

    @Test
    void playsNamedKnightCheckDefenseOnRealBoard() {
        Game game = new Game();
        assertTrue(game.tryMove(7, 1, 5, 2));
        assertTrue(game.tryMove(0, 1, 2, 2));
        assertTrue(game.tryMove(5, 2, 3, 3));
        assertTrue(game.tryMove(2, 2, 0, 1));
        assertTrue(game.tryMove(3, 3, 1, 2));

        Board board = game.getBoard();
        assertEquals(Color.BLACK, game.getActiveColor());
        assertTrue(attackDetector.isInCheck(board, Color.BLACK));
        Piece queen = board.getPieceAt(0, 3);
        Piece knight = board.getPieceAt(1, 2);
        assertEquals(PieceType.QUEEN, queen.getType());
        assertEquals(PieceType.KNIGHT, knight.getType());
        assertEquals(Color.WHITE, knight.getColor());

        Piece[][] before = snapshot(board);

        assertTrue(game.tryMove(0, 3, 1, 2));
        assertFalse(attackDetector.isInCheck(board, Color.BLACK));
        assertEquals(Color.WHITE, game.getActiveColor());
        assertSame(board, game.getBoard());
        assertNull(board.getPieceAt(0, 3));
        assertSame(queen, board.getPieceAt(1, 2));
        before[0][3] = null;
        before[1][2] = queen;
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                assertSame(before[row][col], board.getPieceAt(row, col), "Changed square (" + row + ", " + col + ")");
            }
        }
    }
}
