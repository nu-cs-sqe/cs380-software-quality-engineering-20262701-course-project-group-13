package domain;

public class Board {
    private static final int BOARD_SIZE = 8;
    private static final int BLACK_BACK_RANK_ROW = 0;
    private static final int BLACK_PAWN_ROW = 1;
    private static final int WHITE_PAWN_ROW = 6;
    private static final int WHITE_BACK_RANK_ROW = 7;

    private final Piece[][] squares = new Piece[BOARD_SIZE][BOARD_SIZE];
    private final KnightMovement knightMovement;

    public Board() {
        this(KnightMovement.STANDARD);
    }

    Board(KnightMovement knightMovement) {
        this.knightMovement = knightMovement;
    }

    KnightMovement knightMovement() {
        return knightMovement;
    }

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
        Board preview = copy();
        preview.movePiece(fromRow, fromCol, toRow, toCol);
        return preview;
    }

    Board copy() {
        Board preview = new Board(knightMovement);
        for (int row = 0; row < BOARD_SIZE; row++) {
            System.arraycopy(squares[row], 0, preview.squares[row], 0, BOARD_SIZE);
        }
        return preview;
    }

    Board afterEnPassant(int fromRow, int fromCol, int toRow, int toCol) {
        Board preview = afterMove(fromRow, fromCol, toRow, toCol);
        preview.removeEnPassantPawn(fromRow, toCol);
        return preview;
    }

    void movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        squares[toRow][toCol] = squares[fromRow][fromCol];
        squares[fromRow][fromCol] = null;
    }

    void captureEnPassant(int fromRow, int fromCol, int toRow, int toCol) {
        movePiece(fromRow, fromCol, toRow, toCol);
        removeEnPassantPawn(fromRow, toCol);
    }

    private void removeEnPassantPawn(int row, int col) {
        squares[row][col] = null;
    }

    void castle(int row, int kingFromCol, int kingToCol, int rookFromCol, int rookToCol) {
        movePiece(row, kingFromCol, row, kingToCol);
        movePiece(row, rookFromCol, row, rookToCol);
    }

    void promotePawn(int fromRow, int fromCol, int toRow, int toCol, PieceType promotion) {
        squares[toRow][toCol] = new Piece(promotion, squares[fromRow][fromCol].getColor());
        squares[fromRow][fromCol] = null;
    }
}
