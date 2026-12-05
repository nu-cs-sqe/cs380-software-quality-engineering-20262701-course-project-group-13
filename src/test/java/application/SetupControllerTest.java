package application;

import domain.Board;
import domain.Color;
import domain.Piece;
import domain.PieceType;
import org.junit.jupiter.api.Test;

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

/**
 * BVA for constructor, startGame and newGame, using the real model and a recording view.
 * Every C case below is implemented as an executable test. Initially no language is selected.
 */
class SetupControllerTest {
    @Test
    void rejectsNullView() {
        // C01: constructor with null view -> NullPointerException.
        assertThrows(NullPointerException.class, () -> new SetupController(null));
    }

    @Test
    void constructorDoesNotRender() {
        // C02: valid view at construction -> no game is presented before language selection.
        AtomicInteger calls = new AtomicInteger();
        new SetupController((board, color, messages) -> calls.incrementAndGet());

        assertEquals(0, calls.get());
    }

    @Test
    void requiresLanguageBeforeReset() {
        // C03: newGame before startGame -> IllegalStateException and no view callback.
        AtomicInteger calls = new AtomicInteger();
        SetupController controller = new SetupController((board, color, messages) -> calls.incrementAndGet());

        assertThrows(IllegalStateException.class, controller::newGame);
        assertEquals(0, calls.get());
    }

    @Test
    void startsEnglishGame() {
        // C04: startGame(en) -> one callback, all 64 starting squares, White active, English text.
        AtomicInteger calls = new AtomicInteger();
        SetupController controller = new SetupController((board, color, messages) -> {
            calls.incrementAndGet();
            assertStartingPosition(board);
            assertEquals(Color.WHITE, color);
            assertEquals("White to move", messages.text("turn", messages.text("color.white")));
        });

        controller.startGame(Locale.ENGLISH);

        assertEquals(1, calls.get());
    }

    @Test
    void startsSpanishGame() {
        // C05: startGame(es) -> identical chess state and Spanish text.
        AtomicInteger calls = new AtomicInteger();
        SetupController controller = new SetupController((board, color, messages) -> {
            calls.incrementAndGet();
            assertStartingPosition(board);
            assertEquals(Color.WHITE, color);
            assertEquals("Juegan las blancas", messages.text("turn", messages.text("color.white")));
        });

        controller.startGame(Locale.forLanguageTag("es"));

        assertEquals(1, calls.get());
    }

    @Test
    void resetCreatesFreshBoardAndPreservesLanguage() {
        // C06: two resets of a started game -> fresh boards, White active and unchanged locale.
        List<Board> boards = new ArrayList<>();
        List<Messages> translations = new ArrayList<>();
        SetupController controller = new SetupController((board, color, messages) -> {
            boards.add(board);
            translations.add(messages);
            assertStartingPosition(board);
            assertEquals(Color.WHITE, color);
        });
        controller.startGame(Locale.forLanguageTag("es"));

        controller.newGame();
        controller.newGame();

        assertEquals(3, boards.size());
        assertNotSame(boards.get(0), boards.get(1));
        assertNotSame(boards.get(1), boards.get(2));
        assertSame(translations.get(0), translations.get(1));
        assertSame(translations.get(1), translations.get(2));
        assertEquals("Ajedrez", translations.get(2).text("app.title"));
    }

    @Test
    void nullLocaleDoesNotStartGame() {
        // C07: startGame(null) before selection -> NPE, no callback, still cannot reset.
        AtomicInteger calls = new AtomicInteger();
        SetupController controller = new SetupController((board, color, messages) -> calls.incrementAndGet());

        assertThrows(NullPointerException.class, () -> controller.startGame(null));
        assertThrows(IllegalStateException.class, controller::newGame);
        assertEquals(0, calls.get());
    }

    @Test
    void nullLocalePreservesStartedGame() {
        // C08: startGame(null) after Spanish start -> NPE; subsequent reset still uses Spanish.
        List<Messages> translations = new ArrayList<>();
        SetupController controller = new SetupController((board, color, messages) -> translations.add(messages));
        controller.startGame(Locale.forLanguageTag("es"));

        assertThrows(NullPointerException.class, () -> controller.startGame(null));
        assertEquals(1, translations.size());
        controller.newGame();

        assertEquals(2, translations.size());
        assertSame(translations.get(0), translations.get(1));
        assertEquals("Ajedrez", translations.get(1).text("app.title"));
    }

    private static void assertStartingPosition(Board board) {
        assertNotNull(board);
        PieceType[] backRank = {
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
        };
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (row >= 2 && row <= 5) {
                    assertNull(piece);
                } else {
                    assertNotNull(piece);
                    assertEquals(row < 2 ? Color.BLACK : Color.WHITE, piece.getColor());
                    assertEquals(row == 1 || row == 6 ? PieceType.PAWN : backRank[col], piece.getType());
                }
            }
        }
    }
}
