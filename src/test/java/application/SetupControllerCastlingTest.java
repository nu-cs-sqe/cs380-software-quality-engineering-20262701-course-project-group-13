package application;

import domain.Board;
import domain.Color;
import domain.Piece;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class SetupControllerCastlingTest {
    private static final String KINGSIDE_OPENING = "e2e4 e7e5 g1f3 b8c6 f1c4 f8c5";

    @ParameterizedTest
    @ValueSource(strings = {"en", "es"})
    void castlesWhenKingAndDestinationAreClicked(String language) {
        // C26: the existing click flow performs the castle and redraws once.
        Fixture fixture = new Fixture(language);
        play(fixture, KINGSIDE_OPENING);
        Board board = fixture.board();
        Piece[][] before = snapshot(board);
        int redraws = fixture.boards.size();

        fixture.controller.handleSquareClick(7, 4);
        fixture.controller.handleSquareClick(7, 6);

        assertEquals(redraws + 1, fixture.boards.size());
        assertSame(before[7][4], fixture.board().getPieceAt(7, 6));
        assertSame(before[7][7], fixture.board().getPieceAt(7, 5));
        assertNull(fixture.board().getPieceAt(7, 4));
        assertNull(fixture.board().getPieceAt(7, 7));
        assertEquals(Color.BLACK, fixture.color());
        assertEquals(-1, fixture.selectedRow);
        assertEquals(-1, fixture.selectedCol);
        assertNull(fixture.error);
    }

    @ParameterizedTest
    @CsvSource({
        "en, e2e4 e7e5 g1f3 b8c6 f1c4 f8c5 e1e2 e8e7 e2e1 e7e8",
        "es, e2e4 e7e5 g1f3 b8c6 f1c4 f8c5 e1e2 e8e7 e2e1 e7e8",
        "en, e2e4 b7b6 g1f3 c8a6 g2g3 e7e5 f1g2 b8c6",
        "es, e2e4 b7b6 g1f3 c8a6 g2g3 e7e5 f1g2 b8c6"
    })
    void showsInvalidMoveForRefusedCastle(String language, String moves) {
        // C27: a refused castle behaves like any rejected move.
        Fixture fixture = new Fixture(language);
        play(fixture, moves);
        Piece[][] before = snapshot(fixture.board());
        int redraws = fixture.boards.size();

        fixture.controller.handleSquareClick(7, 4);
        fixture.controller.handleSquareClick(7, 6);

        String expected = language.equals("es")
                ? "Movimiento no válido. Elige otra casilla."
                : "Invalid move. Choose another square.";
        assertEquals(expected, fixture.error);
        assertEquals(7, fixture.selectedRow);
        assertEquals(4, fixture.selectedCol);
        assertEquals(redraws, fixture.boards.size());
        assertEquals(Color.WHITE, fixture.color());
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                assertSame(before[row][col], fixture.board().getPieceAt(row, col));
            }
        }
    }

    private static void play(Fixture fixture, String moves) {
        for (String move : moves.split(" ")) {
            fixture.controller.handleSquareClick(8 - (move.charAt(1) - '0'), move.charAt(0) - 'a');
            fixture.controller.handleSquareClick(8 - (move.charAt(3) - '0'), move.charAt(2) - 'a');
        }
    }

    private static Piece[][] snapshot(Board board) {
        Piece[][] pieces = new Piece[8][8];
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                pieces[row][col] = board.getPieceAt(row, col);
            }
        }
        return pieces;
    }

    private static final class Fixture {
        private final List<Board> boards = new ArrayList<>();
        private final List<Color> colors = new ArrayList<>();
        private int selectedRow = -1;
        private int selectedCol = -1;
        private String error;
        private final SetupController controller = new SetupController(new SetupView() {
            @Override
            public void showGame(Board board, Color color, Messages messages) {
                boards.add(board);
                colors.add(color);
                error = null;
            }

            @Override
            public void showSelection(int row, int col) {
                selectedRow = row;
                selectedCol = col;
            }

            @Override
            public void showInvalidMove(String message) {
                error = message;
            }
        });

        Fixture(String language) {
            controller.startGame(Locale.forLanguageTag(language));
        }

        private Board board() {
            return boards.get(boards.size() - 1);
        }

        private Color color() {
            return colors.get(colors.size() - 1);
        }
    }
}
