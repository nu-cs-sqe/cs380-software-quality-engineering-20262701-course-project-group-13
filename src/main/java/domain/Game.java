package domain;

import java.util.EnumSet;
import java.util.Set;

public class Game {
    private static final int NO_EN_PASSANT_FILE = -1;
    private static final int WHITE_EN_PASSANT_RANK = 3;
    private static final int BLACK_EN_PASSANT_RANK = 4;
    private static final int WHITE_EN_PASSANT_TARGET_RANK = 2;
    private static final int BLACK_EN_PASSANT_TARGET_RANK = 5;
    private static final Set<PieceType> PROMOTION_TYPES = EnumSet.of(
            PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT);
    private final MovementValidator movementValidator = new MovementValidator();
    private final GameOutcomeEvaluator outcomeEvaluator = new GameOutcomeEvaluator();
    private final AttackDetector attackDetector = new AttackDetector();
    private final KnightMovement knightMovement;
    private final CastlingRules castlingRules = new CastlingRules();
    private final CastlingRights castlingRights = new CastlingRights();
    private final DrawHistory drawHistory = new DrawHistory();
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
        resetPosition();
    }

    public void startNewGame() {
        resetPosition();
    }

    /**
     * Returns the current board for inspection. Play and restart through Game to keep
     * the pieces, turn, rights, and history in sync.
     */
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
        return finishDraw(drawHistory.currentClaimOutcome());
    }

    public boolean claimDraw(int fromRow, int fromCol, int toRow, int toCol, PieceType promotion) {
        if (outcome != GameOutcome.ONGOING) {
            return false;
        }
        MoveKind move = resolvePlayableMove(fromRow, fromCol, toRow, toCol, promotion);
        if (move == MoveKind.ILLEGAL) {
            return false;
        }
        Piece mover = board.getPieceAt(fromRow, fromCol);
        Board next = board.copy();
        applyMove(next, move, fromRow, fromCol, toRow, toCol, promotion);
        CastlingRights rights = castlingRights.afterMove(fromRow, fromCol, toRow, toCol);
        int file = nextEnPassantFile(mover, fromRow, toRow, toCol);
        String key = repetitionKey(next, opponent(), rights, file);
        return finishDraw(drawHistory.intendedClaimOutcome(key, resetsClock(mover, toRow, toCol)));
    }

    public boolean agreeDraw() {
        return finishDraw(GameOutcome.AGREED_DRAW);
    }

    public boolean isInCheck() {
        return attackDetector.isInCheck(board, activeColor);
    }

    GameOutcome evaluateOutcome() {
        GameOutcome result = outcomeEvaluator.evaluate(board, activeColor, this::isLegalMove);
        return result == GameOutcome.ONGOING ? drawHistory.automaticDraw(board) : result;
    }

    boolean isLegalMove(int fromRow, int fromCol, int toRow, int toCol) {
        return resolveMove(fromRow, fromCol, toRow, toCol) != MoveKind.ILLEGAL;
    }

    public boolean canSelectPiece(int row, int col) {
        return outcome == GameOutcome.ONGOING && canSelectPiece(board, activeColor, row, col);
    }

    private boolean canSelectPiece(Board position, Color mover, int row, int col) {
        if (row < 0 || row >= Board.SIZE || col < 0 || col >= Board.SIZE) {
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
        MoveKind move = resolvePlayableMove(fromRow, fromCol, toRow, toCol, promotion);
        if (move == MoveKind.ILLEGAL) {
            return false;
        }
        Piece mover = board.getPieceAt(fromRow, fromCol);
        boolean resetsClock = resetsClock(mover, toRow, toCol);
        applyMove(board, move, fromRow, fromCol, toRow, toCol, promotion);
        castlingRights.recordMove(fromRow, fromCol, toRow, toCol);
        enPassantFile = nextEnPassantFile(mover, fromRow, toRow, toCol);
        activeColor = opponent();
        drawHistory.record(repetitionKey(board, activeColor, castlingRights, enPassantFile), resetsClock);
        outcome = evaluateOutcome();
        return true;
    }

    private void resetPosition() {
        board = new Board(knightMovement);
        board.setupStartingPosition();
        activeColor = Color.WHITE;
        outcome = GameOutcome.ONGOING;
        castlingRights.reset();
        enPassantFile = NO_EN_PASSANT_FILE;
        drawHistory.reset(repetitionKey(board, activeColor, castlingRights, enPassantFile));
    }

    private boolean finishDraw(GameOutcome result) {
        if (outcome != GameOutcome.ONGOING || result == GameOutcome.ONGOING) {
            return false;
        }
        outcome = result;
        return true;
    }

    private Color opponent() {
        return activeColor == Color.WHITE ? Color.BLACK : Color.WHITE;
    }

    private boolean resetsClock(Piece mover, int toRow, int toCol) {
        return mover.getType() == PieceType.PAWN || board.getPieceAt(toRow, toCol) != null;
    }

    private static int nextEnPassantFile(Piece mover, int fromRow, int toRow, int toCol) {
        return mover.getType() == PieceType.PAWN && Math.abs(toRow - fromRow) == 2 ? toCol : NO_EN_PASSANT_FILE;
    }

    private MoveKind resolvePlayableMove(int fromRow, int fromCol, int toRow, int toCol, PieceType promotion) {
        MoveKind move = resolveMove(fromRow, fromCol, toRow, toCol);
        if (move == MoveKind.ILLEGAL) {
            return move;
        }
        boolean valid = reachesPromotionRank(fromRow, fromCol, toRow)
                ? PROMOTION_TYPES.contains(promotion) : promotion == null;
        return valid ? move : MoveKind.ILLEGAL;
    }

    private static void applyMove(Board position, MoveKind move, int fromRow, int fromCol,
                                  int toRow, int toCol, PieceType promotion) {
        if (promotion != null) {
            position.promotePawn(fromRow, fromCol, toRow, toCol, promotion);
        } else if (move == MoveKind.CASTLE) {
            castle(position, fromRow, fromCol, toCol);
        } else if (move == MoveKind.EN_PASSANT) {
            position.captureEnPassant(fromRow, fromCol, toRow, toCol);
        } else {
            position.movePiece(fromRow, fromCol, toRow, toCol);
        }
    }

    private static void castle(Board position, int row, int kingFromCol, int kingToCol) {
        boolean kingside = kingToCol == CastlingRules.KINGSIDE_LANDING_COLUMN;
        int rookFromCol = kingside ? CastlingRules.KINGSIDE_ROOK_COLUMN : CastlingRules.QUEENSIDE_ROOK_COLUMN;
        int rookToCol = (kingFromCol + kingToCol) / 2;
        position.castle(row, kingFromCol, kingToCol, rookFromCol, rookToCol);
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

    boolean isLegalOrdinaryMove(Board position, Color mover, int fromRow, int fromCol, int toRow, int toCol) {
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
        return fromRow == sourceRank && toRow == enPassantTargetRank(activeColor)
                && Math.abs(toCol - fromCol) == 1 && board.getPieceAt(toRow, toCol) == null;
    }

    private String repetitionKey(Board position, Color mover, CastlingRights rights, int file) {
        int availableFile = NO_EN_PASSANT_FILE;
        if (file != NO_EN_PASSANT_FILE) {
            int rank = mover == Color.WHITE ? WHITE_EN_PASSANT_RANK : BLACK_EN_PASSANT_RANK;
            int targetRank = enPassantTargetRank(mover);
            if (canCaptureForRepetition(position, mover, rank, file - 1, targetRank, file)
                    || canCaptureForRepetition(position, mover, rank, file + 1, targetRank, file)) {
                availableFile = file;
            }
        }
        return DrawHistory.positionKey(position, mover, rights, availableFile);
    }

    private boolean canCaptureForRepetition(Board position, Color mover, int row, int col, int targetRank, int file) {
        return canSelectPiece(position, mover, row, col) && position.getPieceAt(row, col).getType() == PieceType.PAWN
                && isLegalMove(position, mover, row, col, targetRank, file, true);
    }

    private static int enPassantTargetRank(Color mover) {
        return mover == Color.WHITE ? WHITE_EN_PASSANT_TARGET_RANK : BLACK_EN_PASSANT_TARGET_RANK;
    }

    private boolean reachesPromotionRank(int fromRow, int fromCol, int toRow) {
        int lastRank = activeColor == Color.WHITE ? 0 : Board.SIZE - 1;
        return toRow == lastRank && board.getPieceAt(fromRow, fromCol).getType() == PieceType.PAWN;
    }
}
