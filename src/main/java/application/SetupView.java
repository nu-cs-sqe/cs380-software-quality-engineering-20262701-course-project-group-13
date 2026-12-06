package application;

import domain.Board;
import domain.Color;
import domain.PieceType;

@FunctionalInterface
public interface SetupView {
    void showGame(Board board, Color activeColor, Messages messages);

    default void showSelection(int row, int col) {
        // Optional for views that do not display a selection.
    }

    default void showCheck(String message) {
        // Optional for views that do not display a turn indicator.
    }

    default void showOutcome(String message) {
        // Optional for views that do not display game results.
    }

    default boolean confirmDraw(Messages messages) {
        return false;
    }

    default void showInvalidMove(String message) {
        // Optional for non-interactive views.
    }

    default PieceType choosePromotion(Messages messages) {
        // No choice was made. The controller leaves the pawn selected.
        return null;
    }
}
