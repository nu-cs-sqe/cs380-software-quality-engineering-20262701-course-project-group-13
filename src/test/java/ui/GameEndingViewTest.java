package ui;

import application.Messages;
import application.SetupController;
import application.SetupView;
import domain.Board;
import domain.Color;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameEndingViewTest {
    private static final String BLACK_MATE = "f2f3 e7e5 g2g4 d8h4";
    private static final String WHITE_MATE = "e2e4 f7f6 d2d4 g7g5 d1h5";
    private static final String STALEMATE = "e2e3 a7a5 d1h5 a8a6 h5a5 h7h5 a5c7 a6h6 h2h4 f7f6 c7d7 e8f7 "
            + "d7b7 d8d3 b7b8 d3h7 b8c8 f7g6 c8e6";

    @ParameterizedTest
    @CsvSource({
        "en, " + BLACK_MATE + ", Black wins by checkmate., White to move, New game",
        "es, " + BLACK_MATE + ", Ganan las negras por jaque mate., Juegan las blancas, Nueva partida",
        "en, " + WHITE_MATE + ", White wins by checkmate., White to move, New game",
        "es, " + WHITE_MATE + ", Ganan las blancas por jaque mate., Juegan las blancas, Nueva partida",
        "en, " + STALEMATE + ", Draw by stalemate., White to move, New game",
        "es, " + STALEMATE + ", Tablas por ahogado., Juegan las blancas, Nueva partida"
    })
    void displaysResultAndRestartsInSelectedLanguage(String language, String moves, String result,
                                                     String whiteTurn, String newGameText) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture(language);
            for (String move : moves.split(" ")) {
                fixture.square('8' - move.charAt(1), move.charAt(0) - 'a').doClick(0);
                fixture.square('8' - move.charAt(3), move.charAt(2) - 'a').doClick(0);
            }

            assertEquals(result, fixture.turnLabel().getText());
            BoardView finished = fixture.view;
            assertSquareAvailability(fixture, false);
            fixture.square(7, 1).doClick(0);
            assertFalse(fixture.square(7, 1).isSelected());
            assertEquals(result, fixture.turnLabel().getText());

            JButton newGame = BoardViewTest.find(finished, "newGameButton", JButton.class);
            assertEquals(newGameText, newGame.getText());
            assertTrue(newGame.isEnabled());
            newGame.doClick(0);

            assertNotSame(finished, fixture.view);
            assertEquals(whiteTurn, fixture.turnLabel().getText());
            assertSquareAvailability(fixture, true);
            assertNotNull(fixture.square(7, 1).getIcon());
            fixture.square(7, 1).doClick(0);
            assertTrue(fixture.square(7, 1).isSelected());
        });
    }

    private static void assertSquareAvailability(Fixture fixture, boolean enabled) {
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                assertEquals(enabled, fixture.square(row, col).isEnabled(), row + "," + col);
            }
        }
    }

    private static final class Fixture implements SetupView {
        private final SetupController controller = new SetupController(this);
        private BoardView view;

        Fixture(String language) {
            controller.startGame(Locale.forLanguageTag(language));
        }

        @Override
        public void showGame(Board board, Color color, Messages messages) {
            view = new BoardView(board, color, messages, controller);
        }

        @Override
        public void showSelection(int row, int col) {
            view.showSelection(row, col);
        }

        @Override
        public void showCheck(String message) {
            view.showCheck(message);
        }

        @Override
        public void showOutcome(String message) {
            view.showOutcome(message);
        }

        private JButton square(int row, int col) {
            return BoardViewTest.find(view, "square." + row + "." + col, JButton.class);
        }

        private JLabel turnLabel() {
            return BoardViewTest.find(view, "turnLabel", JLabel.class);
        }
    }
}
