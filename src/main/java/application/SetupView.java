package application;

import domain.Board;
import domain.Color;

@FunctionalInterface
public interface SetupView {
    void showGame(Board board, Color activeColor, Messages messages);
}
