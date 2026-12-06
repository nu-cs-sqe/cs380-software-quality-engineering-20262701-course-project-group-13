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
            Fixture f = new Fixture(language);
            Board starting = f.board;
            f.button("offerDrawButton").doClick(0);
            assertSame(starting, f.board);
            assertEquals(white, f.turnText());

            f.agree = true;
            f.button("square.6.4").doClick(0);
            assertTrue(f.button("square.6.4").isSelected());
            f.button("offerDrawButton").doClick(0);
            assertEquals(result, f.turnText());
            assertFalse(f.button("claimDrawButton").isEnabled());
            assertFalse(f.button("offerDrawButton").isEnabled());
            assertFalse(f.button("square.6.4").isEnabled());
            assertFalse(f.button("square.6.4").isSelected());
            f.controller.offerDraw();
            assertEquals(2, f.offers);

            f.button("newGameButton").doClick(0);
            assertEquals(white, f.turnText());
            assertTrue(f.button("offerDrawButton").isEnabled());
            assertTrue(f.button("square.6.4").isEnabled());
        });
    }

    @ParameterizedTest
    @CsvSource({"en, Draw by repetition.", "es, Tablas por repetición."})
    void claimsWithAnIntendedMove(String language, String result) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture f = new Fixture(language);
            f.button("claimDrawButton").doClick(0);
            assertEquals(f.messages.text("draw.selectPiece"), f.statusText());

            f.cycle();
            f.move(7, 6, 5, 5);
            f.move(0, 6, 2, 5);
            f.move(5, 5, 7, 6);
            Piece knight = f.board.getPieceAt(2, 5);
            f.button("square.2.5").doClick(0);
            f.button("claimDrawButton").doClick(0);
            assertEquals(f.messages.text("draw.selectMove"), f.statusText());
            f.button("square.3.7").doClick(0);
            assertEquals(f.messages.text("draw.claimUnavailable"), f.statusText());
            assertSame(knight, f.board.getPieceAt(2, 5));

            f.button("claimDrawButton").doClick(0);
            f.button("square.0.6").doClick(0);
            assertEquals(result, f.turnText());
            assertSame(knight, f.board.getPieceAt(2, 5));
            assertFalse(f.button("square.0.6").isEnabled());
        });
    }

    @ParameterizedTest
    @CsvSource({"en, Draw by repetition.", "es, Tablas por repetición."})
    void claimsOnCurrentPosition(String language, String result) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture f = new Fixture(language);
            f.cycle();
            f.cycle();

            f.button("square.6.4").doClick(0);
            assertTrue(f.button("square.6.4").isSelected());
            f.button("claimDrawButton").doClick(0);
            assertEquals(result, f.turnText());
            assertFalse(f.button("square.6.4").isSelected());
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
