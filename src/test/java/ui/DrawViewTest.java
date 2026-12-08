package ui;

import application.Messages;
import application.SetupController;
import application.SetupView;
import domain.Board;
import domain.Color;
import domain.Piece;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DrawViewTest {
    @Test
    void requiresStartedGameBeforeOfferingOrClaiming() {
        SetupController controller = new SetupController((board, color, messages) -> assertNotNull(board));
        assertThrows(IllegalStateException.class, controller::offerDraw);
        assertThrows(IllegalStateException.class, controller::claimDraw);
    }

    @ParameterizedTest
    @CsvSource({"en, Draw by agreement., White to move", "es, Tablas por acuerdo., Juegan las blancas"})
    void acceptsOrDeclinesAnOfferAndResets(String language, String result, String white) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture(language);
            Board starting = fixture.board;
            fixture.button("offerDrawButton").doClick(0);
            assertSame(starting, fixture.board);
            assertEquals(white, fixture.turnText());

            fixture.agree = true;
            fixture.button("square.6.4").doClick(0);
            assertTrue(fixture.button("square.6.4").isSelected());
            fixture.button("offerDrawButton").doClick(0);
            assertEquals(result, fixture.turnText());
            assertFalse(fixture.button("claimDrawButton").isEnabled());
            assertFalse(fixture.button("offerDrawButton").isEnabled());
            assertFalse(fixture.button("square.6.4").isEnabled());
            assertFalse(fixture.button("square.6.4").isSelected());
            fixture.controller.offerDraw();
            assertEquals(2, fixture.offers);

            fixture.button("newGameButton").doClick(0);
            assertEquals(white, fixture.turnText());
            assertTrue(fixture.button("offerDrawButton").isEnabled());
            assertTrue(fixture.button("square.6.4").isEnabled());
        });
    }

    @ParameterizedTest
    @CsvSource({"en, Draw by repetition.", "es, Tablas por repetición."})
    void claimsWithAnIntendedMove(String language, String result) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture(language);
            fixture.button("claimDrawButton").doClick(0);
            assertEquals(fixture.messages.text("draw.selectPiece"), fixture.statusText());

            fixture.cycle();
            fixture.move(7, 6, 5, 5);
            fixture.move(0, 6, 2, 5);
            fixture.move(5, 5, 7, 6);
            Piece knight = fixture.board.getPieceAt(2, 5);
            fixture.button("square.2.5").doClick(0);
            fixture.button("claimDrawButton").doClick(0);
            assertEquals(fixture.messages.text("draw.selectMove"), fixture.statusText());
            fixture.button("square.3.7").doClick(0);
            assertEquals(fixture.messages.text("draw.claimUnavailable"), fixture.statusText());
            assertSame(knight, fixture.board.getPieceAt(2, 5));

            fixture.button("claimDrawButton").doClick(0);
            fixture.button("square.0.6").doClick(0);
            assertEquals(result, fixture.turnText());
            assertSame(knight, fixture.board.getPieceAt(2, 5));
            assertFalse(fixture.button("square.0.6").isEnabled());
        });
    }

    @ParameterizedTest
    @CsvSource({"en, Draw by repetition.", "es, Tablas por repetición."})
    void claimsOnCurrentPosition(String language, String result) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture(language);
            fixture.cycle();
            fixture.cycle();

            fixture.button("square.6.4").doClick(0);
            assertTrue(fixture.button("square.6.4").isSelected());
            fixture.button("claimDrawButton").doClick(0);
            assertEquals(result, fixture.turnText());
            assertFalse(fixture.button("square.6.4").isSelected());
        });
    }

    private static final class Fixture implements SetupView {
        private final SetupController controller = new SetupController(this);
        private Board board;
        private BoardView view;
        private Messages messages;
        private boolean agree;
        private int offers;

        Fixture(String language) {
            controller.startGame(Locale.forLanguageTag(language));
        }

        @Override
        public void showGame(Board model, Color color, Messages bundle) {
            board = model;
            messages = bundle;
            view = new BoardView(model, color, bundle, controller);
        }

        @Override
        public void showSelection(int row, int col) {
            view.showSelection(row, col);
        }

        @Override
        public void showOutcome(String message) {
            view.showOutcome(message);
        }

        @Override
        public void showInvalidMove(String message) {
            view.showInvalidMove(message);
        }

        @Override
        public boolean confirmDraw(Messages bundle) {
            offers++;
            return agree || SetupView.super.confirmDraw(bundle);
        }

        private JButton button(String name) {
            JButton button = BoardViewTest.find(view, name, JButton.class);
            assertNotNull(button, name);
            return button;
        }

        private String turnText() {
            return BoardViewTest.find(view, "turnLabel", JLabel.class).getText();
        }

        private String statusText() {
            return BoardViewTest.find(view, "statusLabel", JLabel.class).getText();
        }

        private void cycle() {
            move(7, 6, 5, 5);
            move(0, 6, 2, 5);
            move(5, 5, 7, 6);
            move(2, 5, 0, 6);
        }

        private void move(int fromRow, int fromCol, int toRow, int toCol) {
            button("square." + fromRow + "." + fromCol).doClick(0);
            button("square." + toRow + "." + toCol).doClick(0);
        }
    }
}
