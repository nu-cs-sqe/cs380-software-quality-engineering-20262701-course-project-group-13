package domain;

import java.util.EnumSet;
import java.util.Set;

public class Game {
    private static final int BOARD_SIZE = 8;
    private static final int NO_EN_PASSANT_FILE = -1;
    private static final int WHITE_EN_PASSANT_RANK = 3;
    private static final int BLACK_EN_PASSANT_RANK = 4;
    private static final Set<PieceType> PROMOTION_TYPES = EnumSet.of(
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT);
    private final MovementValidator movementValidator = new MovementValidator();
    private final AttackDetector attackDetector = new AttackDetector();
    private Board board;
    private Color activeColor;
    private int enPassantFile;

    public Game() {
        startNewGame();
    }

    public void startNewGame() {
        board = new Board();
        board.setupStartingPosition();
        activeColor = Color.WHITE;
        enPassantFile = NO_EN_PASSANT_FILE;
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
        return canSelectPiece(fromRow, fromCol) && reachesPromotionRank(fromRow, fromCol, toRow)
                && isLegalMove(fromRow, fromCol, toRow, toCol, false);
    }

    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol) {
        return tryMove(fromRow, fromCol, toRow, toCol, null);
    }

    public boolean tryMove(int fromRow, int fromCol, int toRow, int toCol, PieceType promotion) {
        if (!canSelectPiece(fromRow, fromCol)) {
            return false;
        }
        Piece mover = board.getPieceAt(fromRow, fromCol);
        boolean enPassant = isEnPassant(mover, fromRow, fromCol, toRow, toCol);
        if (!isLegalMove(fromRow, fromCol, toRow, toCol, enPassant)) {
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
            board.movePiece(fromRow, fromCol, toRow, toCol, enPassant);
        }
        enPassantFile = mover.getType() == PieceType.PAWN && Math.abs(toRow - fromRow) == 2
                ? toCol : NO_EN_PASSANT_FILE;
        activeColor = activeColor == Color.WHITE ? Color.BLACK : Color.WHITE;
        return true;
    }

    private boolean isLegalMove(int fromRow, int fromCol, int toRow, int toCol, boolean enPassant) {
        if (!enPassant && !movementValidator.isValidMovement(board, fromRow, fromCol, toRow, toCol)) {
            return false;
        }
        Piece destination = board.getPieceAt(toRow, toCol);
        if (destination != null && destination.getType() == PieceType.KING) {
            return false;
        }
        Board preview = board.afterMove(fromRow, fromCol, toRow, toCol, enPassant);
        return !attackDetector.isInCheck(preview, activeColor);
    }

    private boolean isEnPassant(Piece mover, int fromRow, int fromCol, int toRow, int toCol) {
        if (toCol != enPassantFile || enPassantFile == NO_EN_PASSANT_FILE || mover.getType() != PieceType.PAWN) {
            return false;
        }
        int sourceRank = activeColor == Color.WHITE ? WHITE_EN_PASSANT_RANK : BLACK_EN_PASSANT_RANK;
        int forward = activeColor == Color.WHITE ? -1 : 1;
        return fromRow == sourceRank && toRow == sourceRank + forward
                && Math.abs(toCol - fromCol) == 1 && board.getPieceAt(toRow, toCol) == null;
    }

    private boolean reachesPromotionRank(int fromRow, int fromCol, int toRow) {
        int lastRank = activeColor == Color.WHITE ? 0 : BOARD_SIZE - 1;
        return toRow == lastRank && board.getPieceAt(fromRow, fromCol).getType() == PieceType.PAWN;
    }
}
