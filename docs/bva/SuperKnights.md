# Super Knights Boundary Value Analysis

Super Knights is an opt-in setup option for both colors. Standard mode uses
the 2 × 1 knight jump. Super Knights adds a 3 × 2 jump in either orientation.
Both jumps can cross occupied squares. Captures, selection, turn order, and
king safety use the usual rules. A knight created through promotion uses the
same movement as the starting knights in its game.

The board carries the chosen knight rule so move validation and attack
detection share it, including on a move preview. New Game resets the board
and retains the selected mode. Starting through the existing setup API
without a choice selects standard chess.

| ID | Method or flow | Boundary or input | Expected result | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| SK01 | `isValidMovement`, `isSquareAttacked` | 3 × 2 and 2 × 3 in all eight signed directions, including destinations on the outer ranks and files | Valid move and attack in Super Knights mode; neither in standard mode | Yes | `SuperKnightTest.longJumpsDependOnMode` |
| SK02 | `isValidMovement`, `isSquareAttacked` | 2 × 1 or 1 × 2; near misses of 3 × 1, 2 × 2, 3 × 3, zero, and destinations just outside the board | Ordinary jumps still work, near misses are rejected, and out-of-bounds targets return false | Yes | `SuperKnightTest.checksShortJumpAndNearMissBoundaries`, `SuperKnightTest.rejectsOffBoardTargets` |
| SK03 | `isValidMovement`, `isSquareAttacked` | Long jump onto a friendly piece | Move rejected; the knight still defends the square | Yes | `SuperKnightTest.defendsFriendlyDestinationWithoutMovingOntoIt` |
| SK04 | `tryMove`, `isInCheck` | A long jump captures an enemy from the starting rank across its own pawn line, or a long jump places the opposing king in check | Capture moves the same knight, leaves its own pawn in place, and passes the turn. A long attack reports check | Yes | `SuperKnightTest.capturesWithLongJump`, `SuperKnightTest.longJumpCanGiveCheck` |
| SK05 | `tryMove`, `afterMove` | King attempts to move to a square attacked only by a 3 × 2 knight jump | Standard mode accepts it; Super Knights rejects it and preserves the position and turn | Yes | `SuperKnightTest.kingSafetyUsesModeInPreview` |
| SK06 | Setup and New Game | Enable the mode, make long jumps with both colors, then click New Game. Start again through the default setup API | Both colors can jump 3 × 2. New Game resets to White and keeps the mode. Default setup restores standard jump limits | Yes | `SuperKnightViewTest.playsSuperKnightTurnsAndResets` |
| SK07 | Setup checkbox | English and Spanish bundles | Checkbox text is localized and describes both jumps | Yes | `MessagesTest.readsSuperKnightsOption` |
| SK08 | Castling | An opposing knight on d4 reaches the king's crossing square f1 only with a long jump | Standard mode allows castling; Super Knights rejects it with the king, rook, and turn unchanged | Yes | `SuperKnightTest.castlingChecksLongJumpAttacks` |
