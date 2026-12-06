package domain;

import java.util.LinkedHashMap;
import java.util.Map;

final class GameOutcomeBoards {
    private static final int BOARD_SIZE = 8;
    private static final int SQUARES = BOARD_SIZE * BOARD_SIZE;

    private GameOutcomeBoards() {
    }

    static Board position(String diagram) {
        Board board = new Board();
        board.setupStartingPosition();
        arrange(board, diagram);
        return board;
    }

    // Start with a standard board. Park the pieces the fixture needs, consolidate
    // the rest onto a target square, then fill all targets from the parked pieces.
    static void arrange(Board board, String diagram) {
        Map<Integer, Piece> targets = new LinkedHashMap<>();
        for (String entry : diagram.split(" ")) {
            char symbol = entry.charAt(0);
            Color color = Character.isUpperCase(symbol) ? Color.WHITE : Color.BLACK;
            String square = entry.substring(1);
            targets.put(row(square) * BOARD_SIZE + col(square), new Piece(type(symbol), color));
        }

        Map<Integer, Integer> parked = new LinkedHashMap<>();
        targets.forEach((target, required) -> {
            int source = findPiece(board, required, parked);
            int parking = findParking(board, targets);
            move(board, source, parking);
            parked.put(parking, target);
        });

        int sink = targets.keySet().iterator().next();
        for (int square = 0; square < SQUARES; square++) {
            if (square != sink && !parked.containsKey(square) && pieceAt(board, square) != null) {
                move(board, square, sink);
            }
        }
        parked.forEach((source, target) -> move(board, source, target));
    }

    private static int findPiece(Board board, Piece required, Map<Integer, Integer> parked) {
        for (int square = 0; square < SQUARES; square++) {
            Piece piece = pieceAt(board, square);
            if (piece != null && !parked.containsKey(square)
                    && piece.getColor() == required.getColor() && piece.getType() == required.getType()) {
                return square;
            }
        }
        throw new IllegalArgumentException("Fixture requires more " + required.getColor() + " " + required.getType());
    }

    private static int findParking(Board board, Map<Integer, Piece> targets) {
        for (int square = 0; square < SQUARES; square++) {
            if (pieceAt(board, square) == null && !targets.containsKey(square)) {
                return square;
            }
        }
        throw new IllegalArgumentException("No parking square for outcome fixture");
    }

    private static Piece pieceAt(Board board, int square) {
        return board.getPieceAt(square / BOARD_SIZE, square % BOARD_SIZE);
    }

    private static void move(Board board, int from, int to) {
        board.movePiece(from / BOARD_SIZE, from % BOARD_SIZE, to / BOARD_SIZE, to % BOARD_SIZE);
    }

    private static PieceType type(char symbol) {
        switch (Character.toUpperCase(symbol)) {
            case 'P':
                return PieceType.PAWN;
            case 'R':
                return PieceType.ROOK;
            case 'N':
                return PieceType.KNIGHT;
            case 'B':
                return PieceType.BISHOP;
            case 'Q':
                return PieceType.QUEEN;
            case 'K':
                return PieceType.KING;
            default:
                throw new IllegalArgumentException("Unknown fixture piece: " + symbol);
        }
    }

    static int row(String square) {
        return '8' - square.charAt(1);
    }

    static int col(String square) {
        return square.charAt(0) - 'a';
    }

    static Piece[][] snapshot(Board board) {
        Piece[][] pieces = new Piece[BOARD_SIZE][BOARD_SIZE];
        for (int row = 0; row < BOARD_SIZE; row++) {
            for (int col = 0; col < BOARD_SIZE; col++) {
                pieces[row][col] = board.getPieceAt(row, col);
            }
        }
        return pieces;
    }
}
