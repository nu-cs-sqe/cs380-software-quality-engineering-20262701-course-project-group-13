package domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameOutcomeEvaluatorTest {
    private final GameOutcomeEvaluator evaluator = new GameOutcomeEvaluator();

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

    private void appendDestinations(List<List<Integer>> calls, int fromRow, int fromCol) {
        for (int square = 0; square < 64; square++) {
            calls.add(List.of(fromRow, fromCol, square / 8, square % 8));
        }
    }
}
