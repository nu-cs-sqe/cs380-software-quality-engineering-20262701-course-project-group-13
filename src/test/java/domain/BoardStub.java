package domain;

/** Lookup fixture with its own square storage. Use place to build test positions. */
final class BoardStub extends Board {
    private final Piece[][] pieces = new Piece[8][8];

    BoardStub() {
    }

    BoardStub(KnightMovement knightMovement) {
        super(knightMovement);
    }

    void place(int row, int col, Piece piece) {
        pieces[row][col] = piece;
    }

    @Override
    public Piece getPieceAt(int row, int col) {
        return pieces[row][col];
    }

    @Override
    void setupStartingPosition() {
        throw new AssertionError("Validation must not set up the board");
    }

    @Override
    Board copy() {
        throw new AssertionError("Use a real Board for previews or copies");
    }

    @Override
    void movePiece(int fromRow, int fromCol, int toRow, int toCol) {
        throw new AssertionError("Use a real Board for move execution");
    }

    @Override
    void promotePawn(int fromRow, int fromCol, int toRow, int toCol, PieceType promotion) {
        throw new AssertionError("Use a real Board for promotion");
    }
}
