package domain;

public class Game {
    private static final int BOARD_SIZE = 8;
    private final MovementValidator movementValidator = new MovementValidator();
    private final AttackDetector attackDetector = new AttackDetector();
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

    public boolean isInCheck() {
        return attackDetector.isInCheck(board, activeColor);
    }

    public boolean canSelectPiece(int row, int col) {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            return false;
        }
        Piece piece = board.getPieceAt(row, col);
        return piece != null && piece.getColor() == activeColor;
    }

    public boolean requiresPromotion(int fromRow, int fromCol, int toRow, int toCol) {
        return false;
    }

    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol, PieceType promotion) {
        return tryMove(fromRow, fromCol, toRow, toCol);
    }

    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (!canSelectPiece(fromRow, fromCol)
                || !movementValidator.isValidMovement(board, fromRow, fromCol, toRow, toCol)) {
            return false;
        }
        Piece destination = board.getPieceAt(toRow, toCol);
        if (destination != null && destination.getType() == PieceType.KING) {
            return false;
        }
        Board preview = board.afterMove(fromRow, fromCol, toRow, toCol);
        if (attackDetector.isInCheck(preview, activeColor)) {
            return false;
        }

        board.movePiece(fromRow, fromCol, toRow, toCol);
        activeColor = activeColor == Color.WHITE ? Color.BLACK : Color.WHITE;
        return true;
    }
}
