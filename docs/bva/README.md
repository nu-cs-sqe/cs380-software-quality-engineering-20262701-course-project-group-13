# Overall Rule
This folder should contain the BVA analysis. There should be one .md for each non-view and non-enum class, and there should be BVA analysis for each public method.

## Class and public method index

Follow each case ID to the analysis and its test mapping. Public constructors
are listed alongside methods. Internal helpers with existing analyses are
listed below for reference.

| Class | Public method or constructor | Cases and test evidence |
| --- | --- | --- |
| Board | `Board()` | [B02–B05, B08–B11, B13](BoardSetup.md#automated-test-mapping) verify that fresh squares are empty. |
| Board | `getPieceAt(int, int)`, `setupStartingPosition()` | [B01–B20](BoardSetup.md#automated-test-mapping) cover coordinate bounds and the starting layout. |
| Piece | `Piece(PieceType, Color)`, `getType()`, `getColor()` | [P01–P15](Piece.md#cases-and-automated-test-mapping). |
| Game | `Game()`, `startNewGame()`, `getBoard()`, `getActiveColor()` | [G01–G06](Game.md#cases-and-automated-test-mapping), [GE32](GameOutcome.md#game-lifecycle-and-scan-mechanics), and [DR08](DrawRules.md). |
| Game | `Game(boolean)` | [SK06](SuperKnights.md) covers standard and variant startup and reset. |
| Game | `getOutcome()` | [GE39–GE41](GameOutcome.md#stored-outcome-query) cover initial, terminal, and reset states. |
| Game | `isInCheck()` | [G24–G29](Game.md#king-safety), [G39](Game.md#pawn-promotion), [G54](Game.md#castling), and [SK04](SuperKnights.md). |
| Game | `canSelectPiece(int, int)` | [G07–G09, G15–G16](Game.md#basic-piece-turns), plus [GE30–GE32](GameOutcome.md#game-lifecycle-and-scan-mechanics) for terminal selection and reset. |
| Game | `requiresPromotion(int, int, int, int)` | [G35–G38](Game.md#pawn-promotion) and [G52](Game.md#castling). |
| Game | `tryMove(int, int, int, int)`, `tryMove(int, int, int, int, PieceType)` | [G10–G63](Game.md#basic-piece-turns), including promotion, castling and en passant. [GE28–GE34](GameOutcome.md#game-lifecycle-and-scan-mechanics) cover terminal and check handling. |
| Game | `claimDraw()`, `claimDraw(int, int, int, int, PieceType)`, `agreeDraw()` | [DR01–DR04, DR07–DR08](DrawRules.md) distinguish current claims, intended-move claims, and agreement. |
| MovementValidator | `isValidMovement(Board, int, int, int, int)` | [MV01–MV417](MovementValidator.md) and [SK01–SK03](SuperKnights.md). Superseded entries retain their historical IDs. |
| AttackDetector | `isSquareAttacked(Board, int, int, Color)`, `isInCheck(Board, Color)` | [AD cases](AttackDetector.md) and [SK01–SK05, SK08](SuperKnights.md). The implicit constructor has no parameters or distinct setup behavior. |
| Messages | `Messages(Locale)`, `text(String, Object...)`, `supportedLocales()` | [M01–M16](Messages.md) and [SK07](SuperKnights.md). |
| SetupController | `SetupController(SetupView)`, `startGame(Locale)`, `newGame()` | [C01–C08](SetupController.md#cases) and [C31](SetupController.md#draw-actions). |
| SetupController | `startGame(Locale, boolean)` | [C32](SetupController.md#additional-public-entry-points) and [SK06](SuperKnights.md). |
| SetupController | `handleSquareClick(int, int)` | [C09–C30](SetupController.md#square-selection-and-turns) and [GE37–GE38](GameOutcome.md#localized-game-results). |
| SetupController | `offerDraw()`, `claimDraw()` | [C30–C31](SetupController.md#draw-actions) and [C33](SetupController.md#additional-public-entry-points). |
| Main | `main(String[])` | [MAIN01–MAIN02](Main.md) record launcher cases and verification status. |

[CastlingRules](CastlingRules.md), [CastlingRights](CastlingRights.md),
[DrawHistory](DrawRules.md), and [GameOutcomeEvaluator and MoveProbe](GameOutcome.md)
document package-private types. SetupView, BoardView, SetupWindow and its
nested renderer are view types. Color, PieceType, GameOutcome, KnightMovement,
Game.MoveKind, and CastlingRights.Side are enums. The overall rule exempts
views and enums.

# What to Include in each BVA Analysis File (like `MyVector.md`)

You are encouraged to document your intermediate analysis results for Steps 1-3.
However, you are only required to document Step 4.

For each test case, you may choose **any easy-to-read format** you like. Regardless of the format, you are required to specify the following for each test case:
1. A unique ID
2. The method(s) under test
3. The state of the system under test
4. The expected output
5. Whether it has been implemented

Here are 2 formats as references. You can use any of them or a revised version of them.

## Format 1:

### Method under test: `abc()`

|              | State of the System | Expected output | Implemented?              |
|--------------|---------------------|-----------------|---------------------------|
| Test Case 1  |                     |                 | :x: or :white_check_mark: |
| Test Case 2  |                     |                 | :x: or :white_check_mark: |


### Method under test: `efg()`

|              | State of the System | Expected output | Implemented?              |
|--------------|---------------------|-----------------|---------------------------|
| Test Case 3  |                     |                 | :x: or :white_check_mark: |
| Test Case 4  |                     |                 | implemented in Test Case 1 |

## Format 2:

### Method under test: `abc()`
- **TC1: NAME OF THE TEST CASE** ( :x: or :white_check_mark: )
    - **State of the system**: abc
    - **Expected output**: abc

- **TC2: NAME OF THE TEST CASE** ( :x: or :white_check_mark: )
    - **State of the system**: abc
    - **Expected output**: abc

### Method under test: `efg()`
- **TC3: NAME OF THE TEST CASE** ( :x: or :white_check_mark: )
    - **State of the system**: abc
    - **Expected output**: abc

- **TC4: NAME OF THE TEST CASE** ( implemented in TC1 )
    - **State of the system**: abc
    - **Expected output**: abc
