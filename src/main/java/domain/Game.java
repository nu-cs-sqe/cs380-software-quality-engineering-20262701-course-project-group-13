package domain;

import java.util.EnumSet;
import java.util.Set;

public class Game {
    private static final int BOARD_SIZE = 8;
    private static final Set<PieceType> PROMOTION_TYPES = EnumSet.of(
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT);
    private final MovementValidator movementValidator = new MovementValidator();
    private final AttackDetector attackDetector = new AttackDetector();
    private final KnightMovement knightMovement;
    private Board board;
    private Color activeColor;

    public Game() {
        this(false);
    }

    public Game(boolean superKnights) {
        knightMovement = superKnights ? KnightMovement.SUPER : KnightMovement.STANDARD;
        startNewGame();
    }

    public void startNewGame() {
        board = new Board(knightMovement);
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
        return isLegalMove(fromRow, fromCol, toRow, toCol) && reachesPromotionRank(fromRow, fromCol, toRow);
    }

    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol) {
        return tryMove(fromRow, fromCol, toRow, toCol, null);
    }

    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol, PieceType promotion) {
        if (!isLegalMove(fromRow, fromCol, toRow, toCol)) {
            return false;
        }
        if (reachesPromotionRank(fromRow, fromCol, toRow)) {
            if (!PROMOTION_TYPES.contains(promotion)) {
                return false;
            }
            board.promotePawn(fromRow, fromCol, toRow, toCol, promotion);
        } else {
            if (promotion != null) {
                return false;
            }
            board.movePiece(fromRow, fromCol, toRow, toCol);
        }
        activeColor = activeColor == Color.WHITE ? Color.BLACK : Color.WHITE;
        return true;
    }

    private boolean isLegalMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (!canSelectPiece(fromRow, fromCol)
                || !movementValidator.isValidMovement(board, fromRow, fromCol, toRow, toCol)) {
            return false;
        }
        Piece destination = board.getPieceAt(toRow, toCol);
        if (destination != null && destination.getType() == PieceType.KING) {
            return false;
        }
        Board preview = board.afterMove(fromRow, fromCol, toRow, toCol);
        return !attackDetector.isInCheck(preview, activeColor);
    }

    private boolean reachesPromotionRank(int fromRow, int fromCol, int toRow) {
        int lastRank = activeColor == Color.WHITE ? 0 : BOARD_SIZE - 1;
        return toRow == lastRank && board.getPieceAt(fromRow, fromCol).getType() == PieceType.PAWN;
    }
}
