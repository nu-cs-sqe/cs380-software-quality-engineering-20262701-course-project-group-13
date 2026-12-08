package ui;

import application.Messages;
import application.SetupController;
import application.SetupView;
import domain.Board;
import domain.Color;
import domain.Piece;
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
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KnightTurnViewTest {
    @ParameterizedTest
    @ValueSource(strings = {"en", "es"})
    void playsCapturesAndResetsThroughRealSquareButtons(String language) throws Exception {
        // V02: real view/controller/model in both languages; selection, retry, turns, capture and reset.
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture(language);
            String white = language.equals("es") ? "Juegan las blancas" : "White to move";
            String black = language.equals("es") ? "Juegan las negras" : "Black to move";
            String error = language.equals("es")
                    ? "Movimiento no válido. Elige otra casilla."
                    : "Invalid move. Choose another square.";
            Piece knight = fixture.board.get().getPieceAt(7, 1);

            square(fixture, 0, 1).doClick(0);
            square(fixture, 1, 0).doClick(0);
            assertFalse(square(fixture, 0, 1).isSelected());
            assertFalse(square(fixture, 1, 0).isSelected());

            square(fixture, 7, 1).doClick(0);
            assertTrue(square(fixture, 7, 1).isSelected());
            square(fixture, 7, 6).doClick(0);
            assertFalse(square(fixture, 7, 1).isSelected());
            assertTrue(square(fixture, 7, 6).isSelected());
            square(fixture, 7, 6).doClick(0);
            assertFalse(square(fixture, 7, 6).isSelected());

            square(fixture, 7, 1).doClick(0);
            square(fixture, 5, 3).doClick(0);
            assertEquals(error, label(fixture, "statusLabel").getText());
            assertEquals(white, label(fixture, "turnLabel").getText());
            assertTrue(square(fixture, 7, 1).isSelected());
            BoardViewTest.writePreview(fixture.view.get(), language + "-selection");

            square(fixture, 5, 2).doClick(0);
            assertNull(square(fixture, 7, 1).getIcon());
            assertNotNull(square(fixture, 5, 2).getIcon());
            assertFalse(square(fixture, 5, 2).isSelected());
            assertEquals(black, label(fixture, "turnLabel").getText());
            assertFalse(label(fixture, "statusLabel").getText().equals(error));

            clickMove(fixture, 0, 1, 2, 2);
            assertEquals(white, label(fixture, "turnLabel").getText());
            clickMove(fixture, 5, 2, 3, 3);
            clickMove(fixture, 2, 2, 0, 1);
            clickMove(fixture, 3, 3, 1, 2);

            assertSame(knight, fixture.board.get().getPieceAt(1, 2));
            assertNull(fixture.board.get().getPieceAt(3, 3));
            assertNull(square(fixture, 3, 3).getIcon());
            assertNotNull(square(fixture, 1, 2).getIcon());
            assertEquals(31, countIcons(fixture));
            String checked = language.equals("es") ? "Juegan las negras (en jaque)" : "Black to move (in check)";
            assertEquals(checked, label(fixture, "turnLabel").getText());
            BoardViewTest.writePreview(fixture.view.get(), language + "-capture");
            Board playedBoard = fixture.board.get();
            square(fixture, 0, 1).doClick(0);
            assertTrue(square(fixture, 0, 1).isSelected());

            BoardViewTest.find(fixture.view.get(), "newGameButton", JButton.class).doClick(0);

            assertNotSame(playedBoard, fixture.board.get());
            assertEquals(32, countIcons(fixture));
            String button = language.equals("es") ? "Nueva partida" : "New game";
            String rook = language.equals("es") ? "a8: torre (negras)" : "a8: Black rook";
            BoardViewTest.assertBoard(fixture.view.get(), white, button, rook);
            assertFalse(label(fixture, "statusLabel").getText().equals(error));
            for (int row = 0; row < 8; row++) {
                for (int col = 0; col < 8; col++) {
                    assertFalse(square(fixture, row, col).isSelected());
                }
            }
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "es"})
    void playsRookAndBishopThroughSquareButtons(String language) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture(language);
            boolean spanish = language.equals("es");
            String white = spanish ? "Juegan las blancas" : "White to move";
            String black = spanish ? "Juegan las negras" : "Black to move";
            String prompt = spanish ? "Selecciona una pieza y después su destino."
                    : "Select a piece, then choose a destination.";
            String error = spanish ? "Movimiento no válido. Elige otra casilla."
                    : "Invalid move. Choose another square.";
            assertEquals(prompt, label(fixture, "statusLabel").getText());

            square(fixture, 7, 0).doClick(0);
            assertTrue(square(fixture, 7, 0).isSelected());
            square(fixture, 5, 0).doClick(0);
            assertTrue(square(fixture, 7, 0).isSelected());
            assertEquals(white, label(fixture, "turnLabel").getText());
            assertEquals(error, label(fixture, "statusLabel").getText());
            assertNotNull(square(fixture, 7, 0).getIcon());
            assertNull(square(fixture, 5, 0).getIcon());

            clickMove(fixture, 7, 1, 5, 2);
            clickMove(fixture, 0, 1, 2, 2);
            Piece rook = fixture.board.get().getPieceAt(7, 0);
            clickMove(fixture, 7, 0, 7, 1);

            assertSame(rook, fixture.board.get().getPieceAt(7, 1));
            assertNull(square(fixture, 7, 0).getIcon());
            assertNotNull(square(fixture, 7, 1).getIcon());
            assertEquals(black, label(fixture, "turnLabel").getText());
            assertEquals(prompt, label(fixture, "statusLabel").getText());

            clickMove(fixture, 0, 6, 2, 5);
            clickMove(fixture, 5, 2, 3, 3);
            clickMove(fixture, 2, 2, 0, 1);
            clickMove(fixture, 3, 3, 1, 4);
            Piece bishop = fixture.board.get().getPieceAt(0, 5);
            assertNotNull(fixture.board.get().getPieceAt(1, 4));
            square(fixture, 0, 5).doClick(0);
            assertTrue(square(fixture, 0, 5).isSelected());
            square(fixture, 1, 4).doClick(0);

            assertSame(bishop, fixture.board.get().getPieceAt(1, 4));
            assertNull(square(fixture, 0, 5).getIcon());
            assertNotNull(square(fixture, 1, 4).getIcon());
            assertFalse(square(fixture, 1, 4).isSelected());
            assertEquals(30, countIcons(fixture));
            assertEquals(white, label(fixture, "turnLabel").getText());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "es"})
    void playsQueenThroughSquareButtons(String language) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture(language);
            boolean spanish = language.equals("es");
            String white = spanish ? "Juegan las blancas" : "White to move";
            String black = spanish ? "Juegan las negras" : "Black to move";
            String error = spanish ? "Movimiento no válido. Elige otra casilla."
                    : "Invalid move. Choose another square.";
            Piece queen = fixture.board.get().getPieceAt(7, 3);

            square(fixture, 7, 3).doClick(0);
            assertTrue(square(fixture, 7, 3).isSelected());
            square(fixture, 5, 3).doClick(0);
            assertTrue(square(fixture, 7, 3).isSelected());
            assertSame(queen, fixture.board.get().getPieceAt(7, 3));
            assertNull(square(fixture, 5, 3).getIcon());
            assertEquals(white, label(fixture, "turnLabel").getText());
            assertEquals(error, label(fixture, "statusLabel").getText());

            clickMove(fixture, 7, 1, 5, 0);
            clickMove(fixture, 0, 1, 2, 2);
            clickMove(fixture, 5, 0, 3, 1);
            clickMove(fixture, 2, 2, 4, 3);
            clickMove(fixture, 3, 1, 5, 0);
            clickMove(fixture, 4, 3, 6, 4);

            clickMove(fixture, 7, 3, 6, 4);
            assertSame(queen, fixture.board.get().getPieceAt(6, 4));
            assertNull(square(fixture, 7, 3).getIcon());
            assertNotNull(square(fixture, 6, 4).getIcon());
            assertFalse(square(fixture, 6, 4).isSelected());
            assertEquals(30, countIcons(fixture));
            assertEquals(black, label(fixture, "turnLabel").getText());

            clickMove(fixture, 0, 6, 2, 5);
            clickMove(fixture, 6, 4, 5, 4);
            assertSame(queen, fixture.board.get().getPieceAt(5, 4));
            assertNull(square(fixture, 6, 4).getIcon());
            assertNotNull(square(fixture, 5, 4).getIcon());
            assertFalse(square(fixture, 5, 4).isSelected());
            assertEquals(30, countIcons(fixture));
            assertEquals(black, label(fixture, "turnLabel").getText());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "es"})
    void displaysCheckUntilDefended(String language) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture(language);
            boolean spanish = language.equals("es");
            String checked = spanish ? "Juegan las negras (en jaque)" : "Black to move (in check)";
            String white = spanish ? "Juegan las blancas" : "White to move";
            String invalid = spanish ? "Movimiento no válido. Elige otra casilla."
                    : "Invalid move. Choose another square.";

            clickMove(fixture, 7, 1, 5, 2);
            clickMove(fixture, 0, 1, 2, 2);
            clickMove(fixture, 5, 2, 3, 3);
            clickMove(fixture, 2, 2, 0, 1);
            clickMove(fixture, 3, 3, 1, 2);
            assertEquals(checked, label(fixture, "turnLabel").getText());

            clickMove(fixture, 0, 1, 2, 0);
            assertEquals(checked, label(fixture, "turnLabel").getText());
            assertEquals(invalid, label(fixture, "statusLabel").getText());
            assertTrue(square(fixture, 0, 1).isSelected());
            assertNull(square(fixture, 2, 0).getIcon());

            Piece queen = fixture.board.get().getPieceAt(0, 3);
            clickMove(fixture, 0, 3, 1, 2);

            assertSame(queen, fixture.board.get().getPieceAt(1, 2));
            assertNull(square(fixture, 0, 3).getIcon());
            assertEquals(white, label(fixture, "turnLabel").getText());

            BoardViewTest.find(fixture.view.get(), "newGameButton", JButton.class).doClick(0);
            assertEquals(white, label(fixture, "turnLabel").getText());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "es"})
    void playsPawnTurnsThroughSquareButtons(String language) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture(language);
            boolean spanish = language.equals("es");
            String white = spanish ? "Juegan las blancas" : "White to move";
            String black = spanish ? "Juegan las negras" : "Black to move";
            String invalid = spanish ? "Movimiento no válido. Elige otra casilla."
                    : "Invalid move. Choose another square.";
            Board board = fixture.board.get();
            Piece whitePawn = board.getPieceAt(6, 4);
            Piece blackPawn = board.getPieceAt(1, 3);

            square(fixture, 6, 4).doClick(0);
            assertTrue(square(fixture, 6, 4).isSelected());
            square(fixture, 5, 5).doClick(0);
            assertTrue(square(fixture, 6, 4).isSelected());
            assertSame(whitePawn, board.getPieceAt(6, 4));
            assertNull(square(fixture, 5, 5).getIcon());
            assertEquals(white, label(fixture, "turnLabel").getText());
            assertEquals(invalid, label(fixture, "statusLabel").getText());

            square(fixture, 4, 4).doClick(0);
            assertSame(whitePawn, board.getPieceAt(4, 4));
            assertNull(square(fixture, 6, 4).getIcon());
            assertEquals(black, label(fixture, "turnLabel").getText());

            clickMove(fixture, 1, 3, 3, 3);
            assertSame(blackPawn, board.getPieceAt(3, 3));
            assertEquals(white, label(fixture, "turnLabel").getText());

            clickMove(fixture, 4, 4, 3, 3);
            assertSame(whitePawn, board.getPieceAt(3, 3));
            assertNull(square(fixture, 4, 4).getIcon());
            assertNotNull(square(fixture, 3, 3).getIcon());
            assertFalse(square(fixture, 3, 3).isSelected());
            assertEquals(31, countIcons(fixture));
            assertEquals(black, label(fixture, "turnLabel").getText());

            Piece blackKingPawn = board.getPieceAt(1, 4);
            clickMove(fixture, 1, 4, 2, 4);
            assertSame(blackKingPawn, board.getPieceAt(2, 4));
            assertEquals(white, label(fixture, "turnLabel").getText());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "es"})
    void cancelsAndRetriesPromotion(String language) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture(language);
            boolean spanish = language.equals("es");
            String white = spanish ? "Juegan las blancas" : "White to move";
            String black = spanish ? "Juegan las negras" : "Black to move";
            clickMove(fixture, 6, 0, 4, 0);
            clickMove(fixture, 1, 7, 3, 7);
            clickMove(fixture, 4, 0, 3, 0);
            clickMove(fixture, 3, 7, 4, 7);
            clickMove(fixture, 3, 0, 2, 0);
            clickMove(fixture, 4, 7, 5, 7);
            clickMove(fixture, 2, 0, 1, 1);
            clickMove(fixture, 5, 7, 6, 6);
            Board board = fixture.board.get();
            Piece pawn = board.getPieceAt(1, 1);
            Piece captured = board.getPieceAt(0, 0);
            assertEquals(0, fixture.promotionRequests);

            clickMove(fixture, 1, 1, 0, 0);

            assertEquals(1, fixture.promotionRequests);
            assertTrue(square(fixture, 1, 1).isSelected());
            assertSame(pawn, board.getPieceAt(1, 1));
            assertSame(captured, board.getPieceAt(0, 0));
            assertEquals(white, label(fixture, "turnLabel").getText());
            assertEquals(new Messages(Locale.forLanguageTag(language)).text("board.note"),
                    label(fixture, "statusLabel").getText());

            fixture.promotionChoice = PieceType.KNIGHT;
            square(fixture, 0, 0).doClick(0);

            assertEquals(2, fixture.promotionRequests);
            assertNull(square(fixture, 1, 1).getIcon());
            assertEquals(PieceType.KNIGHT, board.getPieceAt(0, 0).getType());
            assertEquals(Color.WHITE, board.getPieceAt(0, 0).getColor());
            assertNotNull(square(fixture, 0, 0).getIcon());
            assertFalse(square(fixture, 0, 0).isSelected());
            assertEquals(black, label(fixture, "turnLabel").getText());
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"en", "es"})
    void capturesEnPassantThroughSquareButtons(String language) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture(language);
            String black = language.equals("es") ? "Juegan las negras" : "Black to move";
            clickMove(fixture, 6, 4, 4, 4);
            clickMove(fixture, 1, 7, 2, 7);
            clickMove(fixture, 4, 4, 3, 4);
            clickMove(fixture, 1, 3, 3, 3);
            Piece whitePawn = fixture.board.get().getPieceAt(3, 4);
            assertNotNull(square(fixture, 3, 3).getIcon());
            assertNull(square(fixture, 2, 3).getIcon());

            clickMove(fixture, 3, 4, 2, 3);

            assertSame(whitePawn, fixture.board.get().getPieceAt(2, 3));
            assertNotNull(square(fixture, 2, 3).getIcon());
            assertNull(square(fixture, 3, 4).getIcon());
            assertNull(square(fixture, 3, 3).getIcon());
            assertFalse(square(fixture, 2, 3).isSelected());
            assertEquals(31, countIcons(fixture));
            assertEquals(black, label(fixture, "turnLabel").getText());
        });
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
        private int promotionRequests;
        private PieceType promotionChoice;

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

        @Override
        public PieceType choosePromotion(Messages messages) {
            promotionRequests++;
            return promotionChoice == null ? SetupView.super.choosePromotion(messages) : promotionChoice;
        }
    }
}
