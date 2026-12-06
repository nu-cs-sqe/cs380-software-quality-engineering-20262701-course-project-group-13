package domain;

import java.util.EnumSet;
import java.util.Set;

public class Game {
    private static final int BOARD_SIZE = 8;
    private static final Set<PieceType> PROMOTION_TYPES = EnumSet.of(
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT);
    private final MovementValidator movementValidator = new MovementValidator();
    private final AttackDetector attackDetector = new AttackDetector();
    private final GameOutcomeEvaluator outcomeEvaluator = new GameOutcomeEvaluator();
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

    // This provisional query does not govern the live game lifecycle.
    GameOutcome evaluateOrdinaryOutcome() {
        return outcomeEvaluator.evaluate(board, activeColor, this::isLegalMove);
    }

    public boolean canSelectPiece(int row, int col) {
        return canSelectPiece(board, activeColor, row, col);
    }

    private boolean canSelectPiece(Board position, Color mover, int row, int col) {
        if (row < 0 || row >= BOARD_SIZE || col < 0 || col >= BOARD_SIZE) {
            return false;
        }
        Piece piece = position.getPieceAt(row, col);
        return piece != null && piece.getColor() == mover;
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
        return isLegalMove(board, activeColor, fromRow, fromCol, toRow, toCol);
    }

    boolean isLegalMove(Board position, Color mover, int fromRow, int fromCol, int toRow, int toCol) {
        if (!canSelectPiece(position, mover, fromRow, fromCol)
                || !movementValidator.isValidMovement(position, fromRow, fromCol, toRow, toCol)) {
            return false;
        }
        Piece destination = position.getPieceAt(toRow, toCol);
        if (destination != null && destination.getType() == PieceType.KING) {
            return false;
        }
        Board preview = position.afterMove(fromRow, fromCol, toRow, toCol);
        return !attackDetector.isInCheck(preview, mover);
    }

    private boolean reachesPromotionRank(int fromRow, int fromCol, int toRow) {
        int lastRank = activeColor == Color.WHITE ? 0 : BOARD_SIZE - 1;
        return toRow == lastRank && board.getPieceAt(fromRow, fromCol).getType() == PieceType.PAWN;
    }
}
