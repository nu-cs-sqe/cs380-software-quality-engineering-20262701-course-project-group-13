package application;

import domain.Board;
import domain.Color;

@FunctionalInterface
public interface SetupView {
    void showGame(Board board, Color activeColor, Messages messages);

    default void showSelection(int row, int col) {
        // Optional for views that do not display a selection.
    }

    default void showInvalidMove(String message) {
        // Optional for non-interactive views.
    }
}
