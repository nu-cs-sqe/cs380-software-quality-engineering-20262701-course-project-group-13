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
            GameOutcome.STALEMATE, "game.result.stalemate",
            GameOutcome.REPETITION_DRAW, "game.result.repetition",
            GameOutcome.MOVE_COUNT_DRAW, "game.result.moveCount",
            GameOutcome.INSUFFICIENT_MATERIAL, "game.result.material",
            GameOutcome.AGREED_DRAW, "game.result.agreement");
    private final SetupView view;
    private Game game;
    private Messages messages;
    private int selectedRow = NO_SELECTION;
    private int selectedCol = NO_SELECTION;
    private boolean claimWithMove;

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
        if (game.getOutcome() == GameOutcome.ONGOING && view.confirmDraw(messages)) {
            game.agreeDraw();
            clearSelection();
            presentGame();
        }
    }

    public void claimDraw() {
        requireStartedGame();
        if (game.getOutcome() != GameOutcome.ONGOING) {
            return;
        }
        if (game.claimDraw()) {
            clearSelection();
            presentGame();
        } else if (selectedRow == NO_SELECTION) {
            view.showInvalidMove(messages.text("draw.selectPiece"));
        } else {
            claimWithMove = true;
            view.showInvalidMove(messages.text("draw.selectMove"));
        }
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
        claimWithMove = false;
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
        boolean drawClaim = claimWithMove;
        claimWithMove = false;
        boolean accepted = drawClaim ? game.claimDraw(selectedRow, selectedCol, row, col, promotion)
                : game.tryMove(selectedRow, selectedCol, row, col, promotion);
        if (accepted) {
            clearSelection();
            presentGame();
        } else {
            view.showInvalidMove(messages.text(drawClaim ? "draw.claimUnavailable" : "move.invalid"));
        }
    }

    private void clearSelection() {
        claimWithMove = false;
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
