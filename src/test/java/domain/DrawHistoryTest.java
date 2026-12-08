package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class DrawHistoryTest {
    @Test
    void claimsAtThreeOccurrencesAndAutomaticallyEndsAtFive() {
        DrawHistory history = new DrawHistory();
        Board board = new Game().getBoard();
        history.reset("start");
        history.record("start", false);
        assertEquals(GameOutcome.ONGOING, history.currentClaimOutcome());
        assertEquals(GameOutcome.REPETITION_DRAW, history.intendedClaimOutcome("start", false));
        assertEquals(GameOutcome.ONGOING, history.intendedClaimOutcome("different", false));

        history.record("start", false);
        assertEquals(GameOutcome.REPETITION_DRAW, history.currentClaimOutcome());
        assertEquals(GameOutcome.ONGOING, history.automaticDraw(board));
        history.record("start", false);
        assertEquals(GameOutcome.ONGOING, history.automaticDraw(board));
        history.record("start", false);
        assertEquals(GameOutcome.REPETITION_DRAW, history.automaticDraw(board));
        history.reset("new start");
        assertEquals(GameOutcome.ONGOING, history.intendedClaimOutcome("start", false));
    }

    @Test
    void moveCountHasClaimAutomaticAndResetBoundaries() {
        DrawHistory history = new DrawHistory();
        Board board = new Game().getBoard();
        history.reset("start");
        for (int ply = 1; ply <= 99; ply++) {
            history.record("move-" + ply, false);
        }
        assertEquals(GameOutcome.ONGOING, history.currentClaimOutcome());
        assertEquals(GameOutcome.MOVE_COUNT_DRAW, history.intendedClaimOutcome("move-100", false));
        assertEquals(GameOutcome.ONGOING, history.intendedClaimOutcome("pawn-move", true));

        history.record("move-100", false);
        assertEquals(GameOutcome.MOVE_COUNT_DRAW, history.currentClaimOutcome());
        assertEquals(GameOutcome.ONGOING, history.automaticDraw(board));
        for (int ply = 101; ply <= 149; ply++) {
            history.record("move-" + ply, false);
        }
        assertEquals(GameOutcome.ONGOING, history.automaticDraw(board));
        history.record("move-150", false);
        assertEquals(GameOutcome.MOVE_COUNT_DRAW, history.automaticDraw(board));
        history.record("capture", true);
        assertEquals(GameOutcome.ONGOING, history.currentClaimOutcome());
        assertEquals(GameOutcome.ONGOING, history.automaticDraw(board));
    }

    @Test
    void positionKeyIncludesSideRightsTargetAndPieceLayout() {
        Board board = new Game().getBoard();
        CastlingRights rights = new CastlingRights();
        String initial = DrawHistory.positionKey(board, Color.WHITE, rights, -1);
        assertNotEquals(initial, DrawHistory.positionKey(board, Color.BLACK, rights, -1));
        assertNotEquals(initial, DrawHistory.positionKey(board, Color.WHITE, rights, 3));

        rights.recordMove(7, 0, 5, 0);
        assertNotEquals(initial, DrawHistory.positionKey(board, Color.WHITE, rights, -1));
        rights.reset();
        board.movePiece(7, 1, 5, 2);
        assertNotEquals(initial, DrawHistory.positionKey(board, Color.WHITE, rights, -1));
    }

    @ParameterizedTest
    @CsvSource({
        "Ka1 kh8, INSUFFICIENT_MATERIAL", "Ka1 Nc3 kh8, INSUFFICIENT_MATERIAL",
        "Ka1 Bc3 kh8, INSUFFICIENT_MATERIAL", "Ka1 Bc3 kh8 bf6, INSUFFICIENT_MATERIAL",
        "Ka1 Ba5 kh8 bh4, INSUFFICIENT_MATERIAL",
        "Ka1 Nc3 Nf6 kh8, ONGOING", "Ka1 Bc3 kh8 bf5, ONGOING", "Ka1 Nc3 kh8 nf6, ONGOING",
        "Ka1 Ph2 kh8, ONGOING", "Ka1 kh8 ra8, ONGOING", "Ka1 Qd1 kh8, ONGOING", "Ka1 Bc3 Nc4 kh8, ONGOING"
    })
    void checksInsufficientMaterial(String position, GameOutcome expected) {
        Board board = GameOutcomeBoards.position(position);
        DrawHistory history = new DrawHistory();
        history.reset("position");
        assertEquals(expected, history.automaticDraw(board));
    }
}
