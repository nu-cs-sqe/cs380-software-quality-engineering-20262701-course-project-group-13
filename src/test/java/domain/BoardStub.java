package domain;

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
    public void setupStartingPosition() {
        throw new AssertionError("Validation must not set up the board");
    }
}
