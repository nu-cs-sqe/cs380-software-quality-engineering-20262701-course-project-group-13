package application;

import domain.Game;

import java.util.Locale;
import java.util.Objects;

public class SetupController {
    private final SetupView view;
    private final Game game;
    private Messages messages;

    public SetupController(SetupView view) {
        this.view = Objects.requireNonNull(view, "view");
        game = new Game();
    }

    public void startGame(Locale locale) {
        messages = new Messages(locale);
        newGame();
    }

    public void newGame() {
        if (messages == null) {
            throw new IllegalStateException("Select a language before starting a game");
        }
        game.startNewGame();
        view.showGame(game.getBoard(), game.getActiveColor(), messages);
    }

    public void handleSquareClick(int row, int col) {
        // Implement after the selection and turn tests fail.
    }
}
