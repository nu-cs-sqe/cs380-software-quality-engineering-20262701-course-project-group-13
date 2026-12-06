package domain;

import java.util.EnumSet;
import java.util.Set;

public class Game {
    private static final int BOARD_SIZE = 8;
    private static final int KINGSIDE_LANDING_COLUMN = 6;
    private static final int KINGSIDE_ROOK_COLUMN = 7;
    private static final int QUEENSIDE_ROOK_COLUMN = 0;
    private static final Set<PieceType> PROMOTION_TYPES = EnumSet.of(
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT);
    private final MovementValidator movementValidator = new MovementValidator();
    private final AttackDetector attackDetector = new AttackDetector();
    private final KnightMovement knightMovement;
    private final CastlingRules castlingRules = new CastlingRules();
    private final CastlingRights castlingRights = new CastlingRights();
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
        castlingRights.reset();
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
        if (promotion == null && canSelectPiece(fromRow, fromCol)
                && castlingRules.isLegalCastling(board, castlingRights, fromRow, fromCol, toRow, toCol)) {
            castle(fromRow, fromCol, toCol);
            return true;
        }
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
        castlingRights.recordMove(fromRow, fromCol, toRow, toCol);
        switchActiveColor();
        return true;
    }

    private void castle(int row, int kingFromCol, int kingToCol) {
        boolean kingside = kingToCol == KINGSIDE_LANDING_COLUMN;
        int rookFromCol = kingside ? KINGSIDE_ROOK_COLUMN : QUEENSIDE_ROOK_COLUMN;
        int rookToCol = (kingFromCol + kingToCol) / 2;
        board.castle(row, kingFromCol, kingToCol, rookFromCol, rookToCol);
        castlingRights.recordMove(row, kingFromCol, row, kingToCol);
        switchActiveColor();
    }

    private void switchActiveColor() {
        activeColor = activeColor == Color.WHITE ? Color.BLACK : Color.WHITE;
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
