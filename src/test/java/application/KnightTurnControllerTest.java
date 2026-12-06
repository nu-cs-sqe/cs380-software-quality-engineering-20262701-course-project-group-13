package application;

import domain.Board;
import domain.Color;
import domain.Piece;
import domain.PieceType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class KnightTurnControllerTest {
    @Test
    void requiresStartedGameBeforeClick() {
        AtomicInteger renders = new AtomicInteger();
        SetupController controller = new SetupController((board, color, messages) -> renders.incrementAndGet());

        assertThrows(IllegalStateException.class, () -> controller.handleSquareClick(7, 1));
        assertEquals(0, renders.get());
    }

    @Test
    void selectsActiveKnight() {
        Fixture fixture = new Fixture("en");
        Piece[][] before = snapshot(fixture.board());

        fixture.controller.handleSquareClick(7, 1);

        assertSelected(fixture, 7, 1);
        assertEquals(1, fixture.boards.size());
        assertEquals(Color.WHITE, fixture.color());
        assertUnchanged(fixture.board(), before);
    }

    @ParameterizedTest
    @CsvSource({"3, 3", "0, 1", "6, 0", "-1, 1", "8, 1", "1, -1", "1, 8"})
    void ignoresUnselectableFirstClick(int row, int col) {
        Fixture fixture = new Fixture("en");

        fixture.controller.handleSquareClick(row, col);

        assertSelected(fixture, -1, -1);
        assertEquals(1, fixture.boards.size());
        assertNull(fixture.error);
        assertEquals(Color.WHITE, fixture.color());
    }

    @Test
    void clickingSelectedKnightDeselects() {
        Fixture fixture = new Fixture("en");
        fixture.controller.handleSquareClick(7, 1);
        assertSelected(fixture, 7, 1);

        fixture.controller.handleSquareClick(7, 1);
        fixture.controller.handleSquareClick(5, 2);

        assertSelected(fixture, -1, -1);
        assertNotNull(fixture.board().getPieceAt(7, 1));
        assertNull(fixture.board().getPieceAt(5, 2));
        assertEquals(Color.WHITE, fixture.color());
        assertEquals(1, fixture.boards.size());
    }

    @Test
    void canReselectAnotherKnight() {
        Fixture fixture = new Fixture("en");
        fixture.controller.handleSquareClick(7, 1);

        fixture.controller.handleSquareClick(7, 6);

        assertSelected(fixture, 7, 6);
        fixture.controller.handleSquareClick(5, 5);
        assertNull(fixture.board().getPieceAt(7, 6));
        assertNotNull(fixture.board().getPieceAt(7, 1));
        assertNotNull(fixture.board().getPieceAt(5, 5));
        assertEquals(Color.BLACK, fixture.color());
    }

    @Test
    void playsAlternatingKnightTurns() {
        Fixture fixture = new Fixture("en");
        Board board = fixture.board();
        Piece white = board.getPieceAt(7, 1);
        Piece black = board.getPieceAt(0, 1);

        clickMove(fixture, 7, 1, 5, 2);
        assertEquals(Color.BLACK, fixture.color());
        assertSame(white, board.getPieceAt(5, 2));
        assertNull(board.getPieceAt(7, 1));
        assertSelected(fixture, -1, -1);

        clickMove(fixture, 0, 1, 2, 2);
        assertEquals(Color.WHITE, fixture.color());
        assertSame(black, board.getPieceAt(2, 2));
        assertNull(board.getPieceAt(0, 1));
        assertSame(board, fixture.board());
        assertSelected(fixture, -1, -1);
        assertEquals(3, fixture.boards.size());
    }

    @ParameterizedTest
    @CsvSource({
        "en, 6, 3", "es, 6, 3", "en, 6, 2", "en, -1, 3", "en, 8, 3", "en, 3, -1", "en, 3, 8"
    })
    void invalidDestinationKeepsSelection(String language, int row, int col) {
        Fixture fixture = new Fixture(language);
        Piece[][] before = snapshot(fixture.board());
        fixture.controller.handleSquareClick(7, 1);

        fixture.controller.handleSquareClick(row, col);

        assertSelected(fixture, 7, 1);
        assertUnchanged(fixture.board(), before);
        assertEquals(Color.WHITE, fixture.color());
        assertEquals(1, fixture.boards.size());
        String expected = language.equals("es")
                ? "Movimiento no válido. Elige otra casilla."
                : "Invalid move. Choose another square.";
        assertEquals(expected, fixture.error);
        fixture.controller.handleSquareClick(5, 2);
        assertEquals(Color.BLACK, fixture.color());
        assertSelected(fixture, -1, -1);
        assertNull(fixture.error);
    }

    @Test
    void newGameClearsSelectionAndErrors() {
        Fixture fixture = new Fixture("es");
        Board before = fixture.board();
        fixture.controller.handleSquareClick(7, 1);
        fixture.controller.handleSquareClick(6, 3);
        assertNotNull(fixture.error);

        fixture.controller.newGame();

        assertNotSame(before, fixture.board());
        assertSelected(fixture, -1, -1);
        assertNull(fixture.error);
        assertEquals(Color.WHITE, fixture.color());
        assertEquals("Ajedrez", fixture.messages().text("app.title"));
        clickMove(fixture, 7, 1, 5, 2);
        fixture.controller.handleSquareClick(0, 1);
        fixture.controller.newGame();
        assertSelected(fixture, -1, -1);
        assertEquals(Color.WHITE, fixture.color());
        assertNotNull(fixture.board().getPieceAt(7, 1));
        assertNull(fixture.board().getPieceAt(5, 2));
    }

    @Test
    void startingAgainClearsSelection() {
        Fixture fixture = new Fixture("es");
        Board before = fixture.board();
        fixture.controller.handleSquareClick(7, 1);

        fixture.controller.startGame(Locale.ENGLISH);

        assertSelected(fixture, -1, -1);
        assertNotSame(before, fixture.board());
        assertEquals("Chess", fixture.messages().text("app.title"));
    }

    @Test
    void nullLocalePreservesSelection() {
        Fixture fixture = new Fixture("es");
        fixture.controller.handleSquareClick(7, 1);

        assertThrows(NullPointerException.class, () -> fixture.controller.startGame(null));

        assertSelected(fixture, 7, 1);
        fixture.controller.handleSquareClick(5, 2);
        assertEquals(Color.BLACK, fixture.color());
        assertEquals("Ajedrez", fixture.messages().text("app.title"));
    }

    @Test
    void optionalViewCallbacksRemainUsable() {
        List<Color> colors = new ArrayList<>();
        SetupController controller = new SetupController((board, color, messages) -> colors.add(color));
        controller.startGame(Locale.ENGLISH);

        controller.handleSquareClick(7, 1);
        controller.handleSquareClick(6, 3);
        controller.handleSquareClick(5, 2);

        assertEquals(List.of(Color.WHITE, Color.BLACK), colors);
    }

    @Test
    void viewWithOnlyShowGameReceivesCheckedPosition() {
        List<Color> colors = new ArrayList<>();
        List<Piece> c7Pieces = new ArrayList<>();
        SetupController controller = new SetupController((board, color, messages) -> {
            colors.add(color);
            c7Pieces.add(board.getPieceAt(1, 2));
        });
        controller.startGame(Locale.ENGLISH);
        int[][] moves = {{7, 1, 5, 2}, {0, 1, 2, 2}, {5, 2, 3, 3}, {2, 2, 0, 1}, {3, 3, 1, 2}};
        for (int[] move : moves) {
            controller.handleSquareClick(move[0], move[1]);
            controller.handleSquareClick(move[2], move[3]);
        }

        assertEquals(List.of(Color.WHITE, Color.BLACK, Color.WHITE, Color.BLACK, Color.WHITE, Color.BLACK), colors);
        Piece checkingPiece = c7Pieces.get(c7Pieces.size() - 1);
        assertNotNull(checkingPiece);
        assertEquals(Color.WHITE, checkingPiece.getColor());
        assertEquals(PieceType.KNIGHT, checkingPiece.getType());
    }

    private static void clickMove(Fixture fixture, int fromRow, int fromCol, int toRow, int toCol) {
        fixture.controller.handleSquareClick(fromRow, fromCol);
        fixture.controller.handleSquareClick(toRow, toCol);
    }

    private static void assertSelected(Fixture fixture, int row, int col) {
        assertEquals(row, fixture.selectedRow);
        assertEquals(col, fixture.selectedCol);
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

    private static void assertUnchanged(Board board, Piece[][] before) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                assertSame(before[row][col], board.getPieceAt(row, col));
            }
        }
    }

    private static class Fixture {
        private final List<Board> boards = new ArrayList<>();
        private final List<Color> colors = new ArrayList<>();
        private final List<Messages> bundles = new ArrayList<>();
        private int selectedRow = -1;
        private int selectedCol = -1;
        private String error;
        private final SetupController controller = new SetupController(new SetupView() {
            @Override
            public void showGame(Board board, Color color, Messages messages) {
                boards.add(board);
                colors.add(color);
                bundles.add(messages);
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

        private Messages messages() {
            return bundles.get(bundles.size() - 1);
        }
    }
}
