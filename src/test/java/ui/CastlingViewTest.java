package ui;

import application.Messages;
import application.SetupController;
import application.SetupView;
import domain.Board;
import domain.Color;
import domain.PieceType;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;

class CastlingViewTest {
    @ParameterizedTest
    @ValueSource(strings = {"en", "es"})
    void castlesThroughRealSquareButtons(String language) throws Exception {
        // C28: both colors castle through the real buttons; the New Game button restores the board.
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture(language);
            boolean spanish = language.equals("es");
            String white = spanish ? "Juegan las blancas" : "White to move";
            String black = spanish ? "Juegan las negras" : "Black to move";

            play(fixture, "e2e4 e7e5 g1f3 g8f6 f1c4 f8c5");
            assertEquals(white, label(fixture, "turnLabel").getText());

            clickMove(fixture, 7, 4, 7, 6);
            assertNull(square(fixture, 7, 4).getIcon());
            assertNull(square(fixture, 7, 7).getIcon());
            assertNotNull(square(fixture, 7, 6).getIcon());
            assertNotNull(square(fixture, 7, 5).getIcon());
            assertEquals(black, label(fixture, "turnLabel").getText());

            clickMove(fixture, 0, 4, 0, 6);
            assertNull(square(fixture, 0, 4).getIcon());
            assertNull(square(fixture, 0, 7).getIcon());
            assertNotNull(square(fixture, 0, 6).getIcon());
            assertNotNull(square(fixture, 0, 5).getIcon());
            assertEquals(white, label(fixture, "turnLabel").getText());
            assertEquals(32, countIcons(fixture));

            Board playedBoard = fixture.board.get();
            BoardViewTest.find(fixture.view.get(), "newGameButton", JButton.class).doClick(0);

            assertNotSame(playedBoard, fixture.board.get());
            assertEquals(PieceType.KNIGHT, fixture.board.get().getPieceAt(7, 6).getType());
            assertEquals(PieceType.BISHOP, fixture.board.get().getPieceAt(7, 5).getType());
            assertEquals(PieceType.KING, fixture.board.get().getPieceAt(0, 4).getType());
            assertEquals(white, label(fixture, "turnLabel").getText());
            assertFalse(square(fixture, 7, 4).isSelected());
        });
    }

    private static void play(Fixture fixture, String moves) {
        for (String move : moves.split(" ")) {
            clickMove(fixture, 8 - (move.charAt(1) - '0'), move.charAt(0) - 'a',
                    8 - (move.charAt(3) - '0'), move.charAt(2) - 'a');
        }
    }

    private static void clickMove(Fixture fixture, int fromRow, int fromCol, int toRow, int toCol) {
        square(fixture, fromRow, fromCol).doClick(0);
        square(fixture, toRow, toCol).doClick(0);
    }

    private static JButton square(Fixture fixture, int row, int col) {
        JButton button = BoardViewTest.find(fixture.view.get(), "square." + row + "." + col, JButton.class);
        assertNotNull(button);
        return button;
    }

    private static JLabel label(Fixture fixture, String name) {
        JLabel label = BoardViewTest.find(fixture.view.get(), name, JLabel.class);
        assertNotNull(label);
        return label;
    }

    private static int countIcons(Fixture fixture) {
        int count = 0;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                if (square(fixture, row, col).getIcon() != null) {
                    count++;
                }
            }
        }
        return count;
    }

    private static final class Fixture implements SetupView {
        private final AtomicReference<Board> board = new AtomicReference<>();
        private final AtomicReference<BoardView> view = new AtomicReference<>();
        private final SetupController controller = new SetupController(this);

        Fixture(String language) {
            controller.startGame(Locale.forLanguageTag(language));
        }

        @Override
        public void showGame(Board model, Color color, Messages messages) {
            board.set(model);
            view.set(new BoardView(model, color, messages, controller));
        }

        @Override
        public void showSelection(int row, int col) {
            view.get().showSelection(row, col);
        }

        @Override
        public void showCheck(String message) {
            view.get().showCheck(message);
        }

        @Override
        public void showInvalidMove(String message) {
            view.get().showInvalidMove(message);
        }
    }
}
