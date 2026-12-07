package domain;

import java.util.HashMap;
import java.util.Map;

final class DrawHistory {
    private static final int BOARD_SIZE = 8;
    private static final int CLAIM_OCCURRENCES = 3;
    private static final int AUTOMATIC_OCCURRENCES = 5;
    private static final int CLAIM_HALF_MOVES = 100;
    private static final int AUTOMATIC_HALF_MOVES = 150;
    private static final int NO_BISHOP_COLOR = -1;
    private final Map<String, Integer> occurrences = new HashMap<>();
    private int currentOccurrences;
    private int quietHalfMoves;

    void reset(String position) {
        occurrences.clear();
        currentOccurrences = 1;
        quietHalfMoves = 0;
        occurrences.put(position, currentOccurrences);
    }

    void record(String position, boolean resetsClock) {
        quietHalfMoves = nextClock(resetsClock);
        currentOccurrences = occurrences.merge(position, 1, Integer::sum);
    }

    GameOutcome claim() {
        return drawAt(currentOccurrences, quietHalfMoves, CLAIM_OCCURRENCES, CLAIM_HALF_MOVES);
    }

    GameOutcome claimWithMove(String position, boolean resetsClock) {
        int nextOccurrences = occurrences.getOrDefault(position, 0) + 1;
        return drawAt(nextOccurrences, nextClock(resetsClock), CLAIM_OCCURRENCES, CLAIM_HALF_MOVES);
    }

    GameOutcome automaticDraw(Board board) {
        GameOutcome timedDraw = drawAt(currentOccurrences, quietHalfMoves, AUTOMATIC_OCCURRENCES,
                AUTOMATIC_HALF_MOVES);
        if (timedDraw != GameOutcome.ONGOING) {
            return timedDraw;
        }
        return hasInsufficientMaterial(board) ? GameOutcome.INSUFFICIENT_MATERIAL : GameOutcome.ONGOING;
    }

    private int nextClock(boolean resetsClock) {
        return resetsClock ? 0 : quietHalfMoves + 1;
    }

    private static GameOutcome drawAt(int visits, int halfMoves, int visitLimit, int moveLimit) {
        if (visits >= visitLimit) {
            return GameOutcome.REPETITION_DRAW;
        }
        if (halfMoves >= moveLimit) {
            return GameOutcome.MOVE_COUNT_DRAW;
        }
        return GameOutcome.ONGOING;
    }

    static String positionKey(Board board, Color active, CastlingRights rights, int enPassantFile) {
        StringBuilder key = new StringBuilder();
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece != null) {
                    key.append(piece.getColor().name()).append(piece.getType().name());
                }
                key.append(',');
            }
        }
        key.append(active).append(rights.canCastleKingside(Color.WHITE)).append(rights.canCastleQueenside(Color.WHITE))
                .append(rights.canCastleKingside(Color.BLACK)).append(rights.canCastleQueenside(Color.BLACK));
        return key.append(enPassantFile).toString();
    }

    private static boolean hasInsufficientMaterial(Board board) {
        int knights = 0;
        int bishopColor = NO_BISHOP_COLOR;
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                Piece piece = board.getPieceAt(row, col);
                if (piece == null || piece.getType() == PieceType.KING) {
                    continue;
                }
                if (piece.getType() == PieceType.KNIGHT) {
                    knights++;
                } else if (piece.getType() == PieceType.BISHOP) {
                    int squareColor = (row + col) % 2;
                    if (bishopColor != NO_BISHOP_COLOR && bishopColor != squareColor) {
                        return false;
                    }
                    bishopColor = squareColor;
                } else {
                    return false;
                }
            }
        }
        return knights == 0 || (knights == 1 && bishopColor == NO_BISHOP_COLOR);
    }
}
