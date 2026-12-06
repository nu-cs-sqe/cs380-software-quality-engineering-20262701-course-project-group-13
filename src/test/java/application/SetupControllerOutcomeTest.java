package application;

import domain.Board;
import domain.Color;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SetupControllerOutcomeTest {
    @ParameterizedTest
    @CsvSource({"en, Black wins by checkmate.", "es, Ganan las negras por jaque mate."})
    void presentsTerminalResultInsteadOfCheck(String language, String expected) {
        RecordingView view = new RecordingView();
        SetupController controller = new SetupController(view);
        controller.startGame(Locale.forLanguageTag(language));
        for (String move : "f2f3 e7e5 g2g4 d8h4".split(" ")) {
            controller.handleSquareClick('8' - move.charAt(1), move.charAt(0) - 'a');
            controller.handleSquareClick('8' - move.charAt(3), move.charAt(2) - 'a');
        }

        assertEquals(List.of("board", expected), view.feedback);
        controller.handleSquareClick(7, 1);
        controller.handleSquareClick(5, 2);
        assertEquals(List.of("board", expected), view.feedback);
    }

    private static final class RecordingView implements SetupView {
        private final List<String> feedback = new ArrayList<>();

        @Override
        public void showGame(Board board, Color activeColor, Messages messages) {
            feedback.clear();
            feedback.add("board");
        }

        @Override
        public void showCheck(String message) {
            feedback.add(message);
        }

        @Override
        public void showOutcome(String message) {
            feedback.add(message);
        }
    }
}
