package domain;

public class Game {
    private static final int BOARD_SIZE = 8;
    private final MovementValidator movementValidator = new MovementValidator();
    private Board board;
    private Color activeColor;

    public Game() {
        startNewGame();
    }

    public void startNewGame() {
        board = new Board();
        board.setupStartingPosition();
        activeColor = Color.WHITE;
    }

    public Board getBoard() {
        return board;
    }

    public Color getActiveColor() {
        return activeColor;
    }

    public boolean canSelectPiece(int row, int col) {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            return false;
        }
        Piece piece = board.getPieceAt(row, col);
        return piece != null && piece.getColor() == activeColor && piece.getType() == PieceType.KNIGHT;
    }

    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (!canSelectPiece(fromRow, fromCol)
                || !movementValidator.isValidMovement(board, fromRow, fromCol, toRow, toCol)) {
            return false;
        }
        board.movePiece(fromRow, fromCol, toRow, toCol);
        activeColor = activeColor == Color.WHITE ? Color.BLACK : Color.WHITE;
        return true;
    }
}
