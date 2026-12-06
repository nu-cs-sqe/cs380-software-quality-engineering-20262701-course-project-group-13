package domain;

import java.util.EnumSet;
import java.util.Set;

public class Game {
    private static final int BOARD_SIZE = 8;
    private static final int KINGSIDE_LANDING_COLUMN = 6;
    private static final int KINGSIDE_ROOK_COLUMN = 7;
    private static final int QUEENSIDE_ROOK_COLUMN = 0;
    private static final int NO_EN_PASSANT_FILE = -1;
    private static final int WHITE_EN_PASSANT_RANK = 3;
    private static final int BLACK_EN_PASSANT_RANK = 4;
    private static final Set<PieceType> PROMOTION_TYPES = EnumSet.of(
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT);
    private final MovementValidator movementValidator = new MovementValidator();
    private final GameOutcomeEvaluator outcomeEvaluator = new GameOutcomeEvaluator();
    private final AttackDetector attackDetector = new AttackDetector();
    private final CastlingRules castlingRules = new CastlingRules();
    private final CastlingRights castlingRights = new CastlingRights();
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
        castlingRights.reset();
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

    GameOutcome evaluateOrdinaryOutcome() {
        return outcomeEvaluator.evaluate(board, activeColor, this::isLegalMove);
    }

    boolean isLegalMove(int fromRow, int fromCol, int toRow, int toCol) {
        return isLegalMove(board, activeColor, fromRow, fromCol, toRow, toCol);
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
        if (promotion == null && castlingRules.isLegalCastling(board, castlingRights, fromRow, fromCol, toRow, toCol)) {
            castle(fromRow, fromCol, toCol);
            return true;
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
            if (enPassant) {
                board.captureEnPassant(fromRow, fromCol, toRow, toCol);
            } else {
                board.movePiece(fromRow, fromCol, toRow, toCol);
            }
        }
        castlingRights.recordMove(fromRow, fromCol, toRow, toCol);
        enPassantFile = mover.getType() == PieceType.PAWN && Math.abs(toRow - fromRow) == 2
                ? toCol : NO_EN_PASSANT_FILE;
        switchActiveColor();
        return true;
    }

    private void castle(int row, int kingFromCol, int kingToCol) {
        boolean kingside = kingToCol == KINGSIDE_LANDING_COLUMN;
        int rookFromCol = kingside ? KINGSIDE_ROOK_COLUMN : QUEENSIDE_ROOK_COLUMN;
        int rookToCol = (kingFromCol + kingToCol) / 2;
        board.castle(row, kingFromCol, kingToCol, rookFromCol, rookToCol);
        castlingRights.recordMove(row, kingFromCol, row, kingToCol);
        enPassantFile = NO_EN_PASSANT_FILE;
        switchActiveColor();
    }

    private void switchActiveColor() {
        activeColor = activeColor == Color.WHITE ? Color.BLACK : Color.WHITE;
    }

    private boolean isLegalMove(int fromRow, int fromCol, int toRow, int toCol, boolean enPassant) {
        return isLegalMove(board, activeColor, fromRow, fromCol, toRow, toCol, enPassant);
    }

    boolean isLegalMove(Board position, Color mover, int fromRow, int fromCol, int toRow, int toCol) {
        return canSelectPiece(position, mover, fromRow, fromCol)
                && isLegalMove(position, mover, fromRow, fromCol, toRow, toCol, false);
    }

    private boolean isLegalMove(Board position, Color mover, int fromRow, int fromCol,
                                int toRow, int toCol, boolean enPassant) {
        if (!enPassant && !movementValidator.isValidMovement(position, fromRow, fromCol, toRow, toCol)) {
            return false;
        }
        Piece destination = position.getPieceAt(toRow, toCol);
        if (destination != null && destination.getType() == PieceType.KING) {
            return false;
        }
        Board preview = enPassant ? position.afterEnPassant(fromRow, fromCol, toRow, toCol)
                : position.afterMove(fromRow, fromCol, toRow, toCol);
        return !attackDetector.isInCheck(preview, mover);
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
