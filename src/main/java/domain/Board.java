package domain;

public class Board {
    private static final int BOARD_SIZE = 8;
    private static final int BLACK_BACK_RANK_ROW = 0;
    private static final int BLACK_PAWN_ROW = 1;
    private static final int WHITE_PAWN_ROW = 6;
    private static final int WHITE_BACK_RANK_ROW = 7;

    private final Piece[][] squares = new Piece[BOARD_SIZE][BOARD_SIZE];

    public void setupStartingPosition() {
        PieceType[] backRank = {
            PieceType.ROOK, PieceType.KNIGHT, PieceType.BISHOP, PieceType.QUEEN,
            PieceType.KING, PieceType.BISHOP, PieceType.KNIGHT, PieceType.ROOK
        };

        for (int col = 0; col < backRank.length; col++) {
            squares[BLACK_BACK_RANK_ROW][col] = new Piece(backRank[col], Color.BLACK);
            squares[BLACK_PAWN_ROW][col] = new Piece(PieceType.PAWN, Color.BLACK);
            squares[WHITE_PAWN_ROW][col] = new Piece(PieceType.PAWN, Color.WHITE);
            squares[WHITE_BACK_RANK_ROW][col] = new Piece(backRank[col], Color.WHITE);
        }
    }

    public Piece getPieceAt(int row, int col) {
        return squares[row][col];
    }

    Board afterMove(int fromRow, int fromCol, int toRow, int toCol) {
        return afterMove(fromRow, fromCol, toRow, toCol, false);
    }

    Board afterMove(int fromRow, int fromCol, int toRow, int toCol, boolean enPassant) {
        Board preview = new Board();
        for (int row = 0; row < BOARD_SIZE; row++) {
            System.arraycopy(squares[row], 0, preview.squares[row], 0, BOARD_SIZE);
        }
        preview.movePiece(fromRow, fromCol, toRow, toCol, enPassant);
        return preview;
    }

    void movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        movePiece(fromRow, fromCol, toRow, toCol, false);
    }

    void movePiece(int fromRow, int fromCol, int toRow, int toCol, boolean enPassant) {
        squares[toRow][toCol] = squares[fromRow][fromCol];
        squares[fromRow][fromCol] = null;
        if (enPassant) {
            squares[fromRow][toCol] = null;
        }
    }

    void promotePawn(int fromRow, int fromCol, int toRow, int toCol, PieceType promotion) {
        squares[toRow][toCol] = new Piece(promotion, squares[fromRow][fromCol].getColor());
        squares[fromRow][fromCol] = null;
    }
}
