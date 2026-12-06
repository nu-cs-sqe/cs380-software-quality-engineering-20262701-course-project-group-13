# Integration testing

The tests below run through the real controller and model. The Swing tests
use square and action buttons to exercise the board view as well. They run in
GitHub Actions with the unit tests.

| Feature | Test and evidence |
| --- | --- |
| Start and restart a game | [`BoardViewTest`](../../src/test/java/ui/BoardViewTest.java) starts and resets the real board in English and Spanish. It verifies the starting position and White to move. |
| Play a turn | [`KnightTurnViewTest`](../../src/test/java/ui/KnightTurnViewTest.java) verifies selection, legal and illegal moves, capture, alternating turns, and reset through the board buttons. It also covers ordinary pawn turns, promotion, and en passant. |
| Castle and enforce king safety | [`CastlingViewTest`](../../src/test/java/ui/CastlingViewTest.java) covers both players castling. [`GameCastlingTest`](../../src/test/java/domain/GameCastlingTest.java) covers moved-rights and attacked-square cases. |
| Display the outcome and restart | [`GameEndingViewTest`](../../src/test/java/ui/GameEndingViewTest.java) verifies checkmate or stalemate messages, a locked board, and restart in both languages. [`DrawViewTest`](../../src/test/java/ui/DrawViewTest.java) covers draw agreement and claims. |
| Use the original feature | [`SuperKnightViewTest`](../../src/test/java/ui/SuperKnightViewTest.java) plays long jumps for both players, verifies New Game retains the option, and checks that standard setup rejects the long jump. |

For changes to move legality, verify both acceptance and rejection using the
same turn entry point. Keep position-specific boundaries in the BVA and
domain tests. Run the complete `bash gradlew clean build pitest` check before
merging and use the CI reports to inspect failures.

This plan and its test links can be copied to the team project board. The
repository records the implementation evidence.
