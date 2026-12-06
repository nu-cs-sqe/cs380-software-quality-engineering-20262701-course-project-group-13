package application;

import domain.Game;
import domain.GameOutcome;
import domain.PieceType;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class SetupController {
    private static final int NO_SELECTION = -1;
    private static final Map<GameOutcome, String> RESULT_KEYS = Map.of(
            GameOutcome.WHITE_WINS, "game.result.whiteWins",
            GameOutcome.BLACK_WINS, "game.result.blackWins",
            GameOutcome.STALEMATE, "game.result.stalemate");
    private final SetupView view;
    private Game game;
    private Messages messages;
    private int selectedRow = NO_SELECTION;
    private int selectedCol = NO_SELECTION;

    public SetupController(SetupView view) {
        this.view = Objects.requireNonNull(view, "view");
    }

    public void startGame(Locale locale) {
        startGame(locale, false);
    }

    public void startGame(Locale locale, boolean superKnights) {
        messages = new Messages(locale);
        game = new Game(superKnights);
        clearSelection();
        presentGame();
    }

    public void newGame() {
        requireStartedGame();
        game.startNewGame();
        clearSelection();
        presentGame();
    }

    public void offerDraw() {
        requireStartedGame();
    }

    public void handleSquareClick(int row, int col) {
        requireStartedGame();
        if (game.canSelectPiece(row, col)) {
            selectPiece(row, col);
        } else if (selectedRow != NO_SELECTION) {
            attemptMove(row, col);
        }
    }

    private void selectPiece(int row, int col) {
        if (row == selectedRow && col == selectedCol) {
            clearSelection();
        } else {
            selectedRow = row;
            selectedCol = col;
        }
        view.showSelection(selectedRow, selectedCol);
    }

    private void attemptMove(int row, int col) {
        PieceType promotion = null;
        if (game.requiresPromotion(selectedRow, selectedCol, row, col)) {
            promotion = view.choosePromotion(messages);
            if (promotion == null) {
                return;
            }
        }
        if (game.tryMove(selectedRow, selectedCol, row, col, promotion)) {
            clearSelection();
            presentGame();
        } else {
            view.showInvalidMove(messages.text("move.invalid"));
        }
    }

    private void clearSelection() {
        selectedRow = NO_SELECTION;
        selectedCol = NO_SELECTION;
    }

    private void presentGame() {
        view.showGame(game.getBoard(), game.getActiveColor(), messages);
        view.showSelection(selectedRow, selectedCol);
        String resultKey = RESULT_KEYS.get(game.getOutcome());
        if (resultKey != null) {
            view.showOutcome(messages.text(resultKey));
        } else if (game.isInCheck()) {
            String colorKey = "color." + game.getActiveColor().name().toLowerCase(Locale.ROOT);
            view.showCheck(messages.text("turn.check", messages.text(colorKey)));
        }
    }

    private void requireStartedGame() {
        if (messages == null) {
            throw new IllegalStateException("Select a language before starting a game");
        }
    }
}
