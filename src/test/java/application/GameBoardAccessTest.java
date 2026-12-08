package application;

import domain.Board;
import domain.Color;
import domain.Game;
import domain.GameOutcome;
import domain.Piece;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameBoardAccessTest {
    @Test
    void publicBoardAccessCannotRestoreStartingPiecesDuringPlay() throws ReflectiveOperationException {
        Game game = new Game();
        Board board = game.getBoard();
        Piece pawn = board.getPieceAt(6, 4);
        assertTrue(game.tryMove(6, 4, 4, 4));

        for (Method method : board.getClass().getMethods()) {
            if (method.getName().equals("setupStartingPosition") && method.getParameterCount() == 0) {
                method.invoke(board);
            }
        }

        assertNull(board.getPieceAt(6, 4), "Public setup must not put a second pawn on e2");
        assertSame(pawn, board.getPieceAt(4, 4));
        assertEquals(Color.BLACK, game.getActiveColor());
        assertEquals(GameOutcome.ONGOING, game.getOutcome());
    }
}
