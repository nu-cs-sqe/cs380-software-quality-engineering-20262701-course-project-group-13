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
    private final KnightMovement knightMovement;
    private final CastlingRules castlingRules = new CastlingRules();
    private final CastlingRights castlingRights = new CastlingRights();
    private Board board;
    private Color activeColor;
    private GameOutcome outcome;
    private int enPassantFile;

    private enum MoveKind {
        ILLEGAL, ORDINARY, EN_PASSANT, CASTLE
    }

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
        outcome = GameOutcome.ONGOING;
        castlingRights.reset();
        enPassantFile = NO_EN_PASSANT_FILE;
    }

    public Board getBoard() {
        return board;
    }

    public Color getActiveColor() {
        return activeColor;
    }

    public GameOutcome getOutcome() {
        return outcome;
    }

    public boolean claimDraw() {
        return false;
    }

    public boolean claimDraw(int fromRow, int fromCol, int toRow, int toCol, PieceType promotion) {
        return false;
    }

    public boolean agreeDraw() {
        return false;
    }

    public boolean isInCheck() {
        return attackDetector.isInCheck(board, activeColor);
    }

    GameOutcome evaluateOutcome() {
        return outcomeEvaluator.evaluate(board, activeColor, this::isLegalMove);
    }

    boolean isLegalMove(int fromRow, int fromCol, int toRow, int toCol) {
        return resolveMove(fromRow, fromCol, toRow, toCol) != MoveKind.ILLEGAL;
    }

    public boolean canSelectPiece(int row, int col) {
        return outcome == GameOutcome.ONGOING && canSelectPiece(board, activeColor, row, col);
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
        if (outcome != GameOutcome.ONGOING) {
            return false;
        }
        MoveKind move = resolveMove(fromRow, fromCol, toRow, toCol);
        if (move == MoveKind.ILLEGAL) {
            return false;
        }
        Piece mover = board.getPieceAt(fromRow, fromCol);
        if (reachesPromotionRank(fromRow, fromCol, toRow)) {
            if (!PROMOTION_TYPES.contains(promotion)) {
                return false;
            }
            board.promotePawn(fromRow, fromCol, toRow, toCol, promotion);
        } else {
            if (promotion != null) {
                return false;
            }
            if (move == MoveKind.CASTLE) {
                castle(fromRow, fromCol, toCol);
            } else if (move == MoveKind.EN_PASSANT) {
                board.captureEnPassant(fromRow, fromCol, toRow, toCol);
            } else {
                board.movePiece(fromRow, fromCol, toRow, toCol);
            }
        }
        castlingRights.recordMove(fromRow, fromCol, toRow, toCol);
        enPassantFile = mover.getType() == PieceType.PAWN && Math.abs(toRow - fromRow) == 2
                ? toCol : NO_EN_PASSANT_FILE;
        activeColor = activeColor == Color.WHITE ? Color.BLACK : Color.WHITE;
        outcome = evaluateOutcome();
        return true;
    }

    private void castle(int row, int kingFromCol, int kingToCol) {
        boolean kingside = kingToCol == KINGSIDE_LANDING_COLUMN;
        int rookFromCol = kingside ? KINGSIDE_ROOK_COLUMN : QUEENSIDE_ROOK_COLUMN;
        int rookToCol = (kingFromCol + kingToCol) / 2;
        board.castle(row, kingFromCol, kingToCol, rookFromCol, rookToCol);
    }

    private MoveKind resolveMove(int fromRow, int fromCol, int toRow, int toCol) {
        if (!canSelectPiece(board, activeColor, fromRow, fromCol)) {
            return MoveKind.ILLEGAL;
        }
        if (castlingRules.isLegalCastling(board, castlingRights, fromRow, fromCol, toRow, toCol)) {
            return MoveKind.CASTLE;
        }
        Piece mover = board.getPieceAt(fromRow, fromCol);
        boolean enPassant = isEnPassant(mover, fromRow, fromCol, toRow, toCol);
        if (!isLegalMove(board, activeColor, fromRow, fromCol, toRow, toCol, enPassant)) {
            return MoveKind.ILLEGAL;
        }
        return enPassant ? MoveKind.EN_PASSANT : MoveKind.ORDINARY;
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
