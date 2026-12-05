package ui;

import application.SetupController;
import domain.Board;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardViewTest {
    @ParameterizedTest
    @CsvSource({
        "en, White to move, New game, a8: Black rook",
        "es, Juegan las blancas, Nueva partida, a8: torre (negras)"
    })
    void rendersAndResetsWithRealController(String language, String turn, String button, String rook) throws Exception {
        // V01: each language + real controller/model/view -> 64 squares, 32 icons, localized text and reset.
        SwingUtilities.invokeAndWait(() -> {
            AtomicReference<BoardView> currentView = new AtomicReference<>();
            AtomicReference<Board> currentBoard = new AtomicReference<>();
            AtomicReference<SetupController> controller = new AtomicReference<>();
            AtomicInteger presentations = new AtomicInteger();
            controller.set(new SetupController((board, color, messages) -> {
                currentBoard.set(board);
                currentView.set(new BoardView(board, color, messages, () -> controller.get().newGame()));
                presentations.incrementAndGet();
            }));
            controller.get().startGame(Locale.forLanguageTag(language));
            assertBoard(currentView.get(), turn, button, rook);
            Board previous = currentBoard.get();

            find(currentView.get(), "newGameButton", JButton.class).doClick();

            assertEquals(2, presentations.get());
            assertNotSame(previous, currentBoard.get());
            assertBoard(currentView.get(), turn, button, rook);
            writePreview(currentView.get(), language);
        });
    }

    private static void assertBoard(BoardView view, String turn, String button, String rook) {
        int icons = 0;
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JLabel square = find(view, "square." + row + "." + col, JLabel.class);
                assertNotNull(square);
                assertNotNull(square.getAccessibleContext().getAccessibleName());
                if (row >= 2 && row <= 5) {
                    assertNull(square.getIcon());
                } else {
                    assertNotNull(square.getIcon());
                    icons++;
                }
            }
        }
        assertEquals(32, icons);
        assertEquals(turn, find(view, "turnLabel", JLabel.class).getText());
        assertEquals(button, find(view, "newGameButton", JButton.class).getText());
        assertEquals(rook, find(view, "square.0.0", JLabel.class).getToolTipText());
    }

    private static <T extends Component> T find(Container parent, String name, Class<T> type) {
        for (Component component : parent.getComponents()) {
            if (name.equals(component.getName())) {
                return type.cast(component);
            }
            if (component instanceof Container) {
                T result = find((Container) component, name, type);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }

    private static void writePreview(BoardView view, String language) {
        Dimension size = view.getPreferredSize();
        view.setSize(size);
        layout(view);
        BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        try {
            view.printAll(graphics);
        } finally {
            graphics.dispose();
        }
        try {
            Path directory = Path.of("build", "reports", "gui");
            Files.createDirectories(directory);
            Path output = directory.resolve(language + ".png");
            assertTrue(ImageIO.write(image, "png", output.toFile()));
        } catch (java.io.IOException exception) {
            throw new java.io.UncheckedIOException(exception);
        }
    }

    private static void layout(Container container) {
        container.doLayout();
        for (Component component : container.getComponents()) {
            if (component instanceof Container) {
                layout((Container) component);
            }
        }
    }
}
