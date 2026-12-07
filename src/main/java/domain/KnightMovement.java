package domain;

enum KnightMovement {
    STANDARD,
    SUPER;

    private static final int LONG_JUMP_DISTANCE = 3;

    boolean allowsJump(int rowDistance, int colDistance) {
        int shorter = Math.min(rowDistance, colDistance);
        int longer = Math.max(rowDistance, colDistance);
        return (shorter == 1 && longer == 2) || (this == SUPER && shorter == 2 && longer == LONG_JUMP_DISTANCE);
    }
}
