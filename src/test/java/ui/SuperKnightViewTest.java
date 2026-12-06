package ui;

import application.Messages;
import application.SetupController;
import application.SetupView;
import domain.Board;
import domain.Color;
import domain.Piece;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SuperKnightViewTest {
    @ParameterizedTest
    @CsvSource({"en, White to move, Black to move", "es, Juegan las blancas, Juegan las negras"})
    void playsSuperKnightTurnsAndResets(String language, String white, String black) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Locale locale = Locale.forLanguageTag(language);
            Fixture fixture = new Fixture();
            fixture.controller.startGame(locale, true);
            Board firstBoard = fixture.board;
            Piece whiteKnight = firstBoard.getPieceAt(7, 1);
            Piece blackKnight = firstBoard.getPieceAt(0, 1);

            fixture.move(7, 1, 4, 3);
            assertSame(whiteKnight, firstBoard.getPieceAt(4, 3));
            assertEquals(black, fixture.turnText());
            fixture.move(0, 1, 3, 3);
            assertSame(blackKnight, firstBoard.getPieceAt(3, 3));
            assertEquals(white, fixture.turnText());

            BoardViewTest.find(fixture.view, "newGameButton", JButton.class).doClick(0);
            assertNotSame(firstBoard, fixture.board);
            assertEquals(white, fixture.turnText());
            Piece resetKnight = fixture.board.getPieceAt(7, 1);
            fixture.move(7, 1, 4, 3);
            assertSame(resetKnight, fixture.board.getPieceAt(4, 3));
            assertEquals(black, fixture.turnText());

            fixture.controller.startGame(locale);
            Piece standardKnight = fixture.board.getPieceAt(7, 1);
            fixture.move(7, 1, 4, 3);
            assertSame(standardKnight, fixture.board.getPieceAt(7, 1));
            assertNull(fixture.board.getPieceAt(4, 3));
            assertTrue(fixture.square(7, 1).isSelected());
            assertEquals(white, fixture.turnText());
        });
    }

    private static final class Fixture implements SetupView {
        private final SetupController controller = new SetupController(this);
        private Board board;
        private BoardView view;

        @Override
        public void showGame(Board model, Color color, Messages messages) {
            board = model;
            view = new BoardView(model, color, messages, controller);
        }

        @Override
        public void showSelection(int row, int col) {
            view.showSelection(row, col);
        }

        private void move(int fromRow, int fromCol, int toRow, int toCol) {
            square(fromRow, fromCol).doClick(0);
            square(toRow, toCol).doClick(0);
        }

        private JButton square(int row, int col) {
            return BoardViewTest.find(view, "square." + row + "." + col, JButton.class);
        }

        private String turnText() {
            return BoardViewTest.find(view, "turnLabel", JLabel.class).getText();
        }
    }
}
