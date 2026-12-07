# Game Endings Boundary Value Analysis

## Contract

Evaluate the position for the active color after a completed move. A
package-private `GameOutcomeEvaluator` checks whether that color is in
check and whether it has any legal move. `GameOutcome` has four values:
`ONGOING`, `WHITE_WINS`, `BLACK_WINS`, and `STALEMATE`. Check remains a
separate query. The public Game API provides `Game.getOutcome()` alongside `Game.isInCheck()`.

| In check | At least one legal move | Outcome |
| --- | --- | --- |
| No | Yes | `ONGOING` |
| Yes | Yes | `ONGOING`, with check |
| Yes | No | Win for the opposite color by checkmate |
| No | No | `STALEMATE` |

Scan sources and destinations in board row-major order, with row 0 at rank 8
and column 0 at file a. Consider every occupied source belonging to the
queried color and all destinations through a shared, non-mutating legality
check. Return on the first legal candidate. Include all six piece types
without using the current GUI selection allow-list. The ordinary rules use
`MovementValidator`, reject opposing-king capture, and apply the same
king-safety rule as a played move on a preview. Keep terminal-state guards
outside the candidate query so that outcome evaluation never depends on an
outcome already being set.

The shared query includes pawn turns, promotion, en passant, and castling.
A legal promotion candidate can use any permitted piece choice. Evaluate
after the full move, including the actual promotion choice, has been
committed and the active color has changed.
For a terminal result, reject subsequent selections and move attempts before
mutation. A rejected move preserves board identity, square references, active
color, special-move rights, and outcome. New Game restores the
standard board, White to move, and `ONGOING`.

The controller supplies localized text from the English and Spanish bundles
using the optional `SetupView.showOutcome(String)` callback after the final
board refresh. The Swing view displays the result instead of the check
indicator and disables the squares. New Game keeps the selected language.
The [draw-rule cases](DrawRules.md) cover repetition, move count,
insufficient material, and agreement.

## Fixtures and test boundaries

Fixtures use algebraic squares. Uppercase pieces are White and lowercase
pieces are Black. All unlisted squares are empty. Each sparse position
contains both kings. GE07 is synthetic to isolate double check, and GE22
is synthetic because the queried side already attacks the opposing king.
A legal move count of zero, exactly one, or multiple is a separate
partition from whether the king has an available destination.

A recording legality probe isolates the scanner. For sparse position tests
that exercise previews, a test fixture must preview the same squares that
its lookup reads. Existing `BoardStub` overrides lookup but inherits the
real Board backing array, so an inherited preview would copy the wrong
fixture storage. Use real Board and Game instances and complete move
sequences to verify production preview and execution behavior. Do not add
public Board setters for test setup. The plans below use `assertSame` for
all 64 original piece references in preservation scenarios, and compare
active color and observable special-move rights. `No` means pending implementation and verification.

## Outcome and defensive move cases

| ID | Position | Queried color | Partition or boundary | Expected result | Planned automated test | Implemented? |
| --- | --- | --- | --- | --- | --- | --- |
| GE01 | Standard starting board | White | No check, multiple legal moves | `ONGOING`, no check | `GameOutcomeEvaluatorTest.startingPositionHasLegalMoves` | Yes |
| GE02 | `ka6 qb7 Kc8` | White | In check, exactly one king escape | Only c8–d8 is legal. `ONGOING`, in check. | `GameOutcomePositionTest.findsExactlyOneLegalMove` | Yes |
| GE03 | `Kc6 Qb7 ka8` | Black | Corner checkmate by a sliding piece | No legal move. `WHITE_WINS`. | `GameOutcomePositionTest.evaluatesPositionsWithoutLegalMoves` | Yes |
| GE04 | `Ka1 qb2 kc3` | White | Corner checkmate by a defended queen | No legal move. `BLACK_WINS`. | `GameOutcomePositionTest.evaluatesPositionsWithoutLegalMoves` | Yes |
| GE05 | `Kd1 qb2 ng2 nc3 kc8` | White | Edge checkmate by knight on c3 | No legal move. `BLACK_WINS`. | `GameOutcomePositionTest.evaluatesPositionsWithoutLegalMoves` | Yes |
| GE06 | `Ka1 pb2 kc2 nc3` | White | Corner checkmate by pawn on b2 | No legal move. `BLACK_WINS`. | `GameOutcomePositionTest.evaluatesPositionsWithoutLegalMoves` | Yes |
| GE07 | `Kh3 kf3 pg4 rh6` | White | Synthetic double check by g4 pawn and h6 rook | No legal move or king escape. `BLACK_WINS`. | `GameOutcomePositionTest.evaluatesPositionsWithoutLegalMoves` | Yes |
| GE08 | `Kc7 Qb6 ka8` | Black | No check, zero moves | `STALEMATE`. | `GameOutcomePositionTest.evaluatesPositionsWithoutLegalMoves` | Yes |
| GE09 | `Ka1 kc2 qb3` | White | No check, zero safe king destinations and no other pieces | `STALEMATE`. | `GameOutcomePositionTest.evaluatesPositionsWithoutLegalMoves` | Yes |
| GE10 | `Ka1 kc2 qb3 Ph3` | White | King has no safe destination, one legal pawn move | Only h3–h4 is legal. `ONGOING`, no check. | `GameOutcomePositionTest.findsExactlyOneLegalMove` | Yes |
| GE11 | `Ka1 Na2 kc2 qb3 ra8` | White | King has no safe destination and the apparent knight moves expose the king | No legal move. `STALEMATE`. | `GameOutcomePositionTest.evaluatesPositionsWithoutLegalMoves` | Yes |
| GE12 | `kf7 Kh7 rh8` | White | In check, only the king can capture the attacker | Only h7×h8 is legal. `ONGOING`, in check. | `GameOutcomePositionTest.findsExactlyOneLegalMove` | Yes |
| GE13 | `Ka1 Nd1 qb2 kc3` | White | In check, the king is immobile and a different piece can capture the attacker | Only d1×b2 is legal. `ONGOING`, in check. | `GameOutcomePositionTest.findsExactlyOneLegalMove` | Yes |
| GE14 | `Ka8 Rb3 kc7 qa1` | White | In check, exactly one interposition against a sliding attack | Only b3–a3 is legal. `ONGOING`, in check. | `GameOutcomePositionTest.findsExactlyOneLegalMove` | Yes |
| GE15 | `Ka1 ka3 Pd3 rb5 ne6 qg7` | White | In check, exactly one pawn defense | Only d3–d4 is legal. `ONGOING`, in check. | `GameOutcomePositionTest.findsExactlyOneLegalMove` | Yes |

## Invalid apparent defenses and preservation

Check named candidates through the shared legality check as well as testing
their relevant position outcome. Do not derive the expected outcome from
the production search. The only-defense cases can verify their named
candidate independently and exercise the scan with the proven fixture.

| ID | Position and candidate | Queried color | Partition or boundary | Expected result | Planned automated test | Implemented? |
| --- | --- | --- | --- | --- | --- | --- |
| GE16 | `Ke1 ra2 ka8`, e1–e2 | White | King moves onto a rook-attacked square | Candidate rejected. Other king moves remain, so `ONGOING`. | `GameOutcomePositionTest.rejectsCandidateThroughSharedLegality` | Yes |
| GE17 | `Ka1 qb2 kc3`, a1×b2 | White | King captures a defended checker | Candidate rejected. `BLACK_WINS`. | `GameOutcomePositionTest.rejectsCandidateThroughSharedLegality` | Yes |
| GE18 | `Ke1 Re2 re8 ka8`, e2–f2 | White | Pinned rook leaves the e-file | Candidate rejected. `ONGOING`. | `GameOutcomePositionTest.rejectsCandidateThroughSharedLegality` | Yes |
| GE19 | `Ke1 Re2 re8 bb4 ka8`, e2–d2 | White | Blocks the bishop check but exposes the rook attack | Candidate rejected. Other defenses remain, so `ONGOING` with check. | `GameOutcomePositionTest.rejectsCandidateThroughSharedLegality` | Yes |
| GE20 | `Ke1 Rh1 re8 ka8`, h1–h2 | White | Unrelated move leaves current check unresolved | Candidate rejected. Other defenses remain, so `ONGOING` with check. | `GameOutcomePositionTest.rejectsCandidateThroughSharedLegality` | Yes |
| GE21 | `Ke1 Ra2 nf3 ka8`, a2–e2 | White | An attempted interposition cannot block knight check | Candidate rejected. Other defenses remain, so `ONGOING` with check. | `GameOutcomePositionTest.rejectsCandidateThroughSharedLegality` | Yes |
| GE22 | `Ke1 Re2 ke8`, e2×e8 | White | Synthetic position offers an opposing-king capture | Candidate rejected. Other moves remain, so `ONGOING`. | `GameOutcomePositionTest.rejectsCandidateThroughSharedLegality` | Yes |
| GE23 | GE13, evaluate twice without playing the defense | White | Search finds a capture on a preview; repeated read-only query | Same `ONGOING` with check twice. Queen remains on b2, knight remains on d1, and the board and turn remain unchanged. | `GameOutcomePositionTest.repeatedEvaluationPreservesPosition` | Yes |

## Special-move compatibility

These cases depend on teammate functionality. An ordinary-only position
classification cannot establish the result when a special move is the
remaining defense. GE24 has no ordinary defense. After en passant, remove
the pawn on d5 in the hypothetical position before testing king safety.
For GE27, the chosen piece determines the check and availability result.

| ID | Position and state | Queried color | Partition or boundary | Expected result | Planned automated test | Implemented? |
| --- | --- | --- | --- | --- | --- | --- |
| GE24 | `Kc4 Pe5 kc6 pd5 qb2 rb3`, Black just played d7–d5 | White | En passant is the only legal defense | e5×d6 en passant removes d5 and resolves check. Before play, `ONGOING` with check. Depends on en passant. | `GameOutcomeIntegrationTest.enPassantOnlyDefensePreventsMate` | Yes |
| GE25 | `Ka1 Ph7 kc2 qb3` | White | Promotion on h8 is the only legal move destination | Promotion is available, so `ONGOING`. Depends on promotion. | `GameOutcomeIntegrationTest.promotionOnlyMovePreventsStalemate` | Yes |
| GE26 | `Ke1 Rh1 ke8`, White kingside castling rights and clear transit | White, then Black after castling | Castling candidate through shared legality; complete two-piece result | e1–g1 is legal. After king g1 and rook f1 are committed, Black is `ONGOING` and out of check. Depends on castling. | `GameOutcomeIntegrationTest.evaluatesCompletedCastle` | Yes |
| GE27 | `Kg6 Pf7 kh8`, play f7–f8 and choose a queen or bishop | Black after promotion | Evaluate final position after promotion; choice changes outcome | Queen on f8 yields `WHITE_WINS`. Bishop on f8 leaves g8 available but ends the game by insufficient material. | `GameOutcomeIntegrationTest.promotionChoiceDeterminesOutcome` | Yes |

## Game lifecycle and scan mechanics

The lifecycle cases depend on the complete shared legality pipeline.
Fool's Mate starts from the standard board with
`f2f3 e7e5 g2g4 d8h4`. The standard-board stalemate sequence is
`e2e3 a7a5 d1h5 a8a6 h5a5 h7h5 a5c7 a6h6 h2h4 f7f6 c7d7 e8f7 d7b7 d8d3 b7b8 d3h7 b8c8 f7g6 c8e6`.
The check-with-defense sequence is `b1c3 b8c6 c3d5 c6b8 d5c7`, with
Black able to defend by playing d8×c7.

| ID | Position and action | Queried color | Partition or boundary | Expected result | Planned automated test | Implemented? |
| --- | --- | --- | --- | --- | --- | --- |
| GE28 | Standard board, complete Fool's Mate or White's mating sequence `e2e4 f7f6 d2d4 g7g5 d1h5` | Side to move after the final move | Successful move leaves the next player in check with zero legal moves | Game stores `BLACK_WINS` or `WHITE_WINS` for the player delivering mate. | `GameOutcomeIntegrationTest.evaluatesCompletedMoveSequences` | Yes |
| GE29 | Standard board, complete the stalemate sequence | Black after White's final move | Successful move leaves the next player with no legal moves and no check | Game stores `STALEMATE`. | `GameOutcomeIntegrationTest.evaluatesCompletedMoveSequences` | Yes |
| GE30 | Snapshot after Fool’s Mate in GE28, attempt b1–c3 | White | Move attempted in a checkmated game | Rejected at the terminal-state guard; all squares, turn, special-move state, and outcome stay unchanged. | `GameOutcomeIntegrationTest.terminalGameRejectsSelectionAndMovesUntilRestart` | Yes |
| GE31 | Snapshot after GE29, attempt g8–f6 | Black | Move attempted in a stalemated game | Rejected at the terminal-state guard; all squares, turn, special-move state, and outcome stay unchanged. | `GameOutcomeIntegrationTest.terminalGameRejectsSelectionAndMovesUntilRestart` | Yes |
| GE32 | Reset after each terminal outcome in GE28 and GE29 | White after reset | Restart from win or draw | Fresh starting board, White active, `ONGOING`, cleared en passant eligibility and restored castling rights. | `GameOutcomeIntegrationTest.terminalGameRejectsSelectionAndMovesUntilRestart` | Yes |
| GE33 | Standard board, play the check-with-defense sequence, then Black plays d8×c7 | Black in check, then White after defense | Check with a legal defense | Game stays `ONGOING` during check, accepts the defense, and switches to White. | `GameOutcomeIntegrationTest.checkWithDefenseRemainsOngoingAndRejectionPreservesState` | Yes |
| GE34 | Snapshot after the check-with-defense sequence, attempt b8–a6 | Black | Nonterminal rejection that would leave check | Rejected; board, turn, special-move state, and `ONGOING` stay unchanged. | `GameOutcomeIntegrationTest.checkWithDefenseRemainsOngoingAndRejectionPreservesState` | Yes |
| GE35 | `Ra7 Ke1 ke8`, recording probe accepts a7–a8 | White | First legal candidate in row-major order | True on the first candidate; the probe receives no later calls. | `GameOutcomeEvaluatorTest.stopsAfterFirstLegalMove` | Yes |
| GE36 | `Ke8` and one eligible black piece at h2, once per type; include black king at a2 for non-king variants. Recording probe accepts h2–h1 in one run and rejects every candidate in another. | Black | Synthetic scanner fixture, last candidate or zero matches | True when the final pair succeeds and false only after exhaustion otherwise. Each type at h2 is scanned, and the opposing source at e8 is skipped. | `GameOutcomeEvaluatorTest.scansEveryPieceTypeThroughLastDestination` | Yes |

## Localized game results

| ID | Position and state | Queried color | Partition or boundary | Expected result | Automated test | Implemented? |
| --- | --- | --- | --- | --- | --- | --- |
| GE37 | Play Fool's Mate, White's mate, or the stalemate sequence from the starting board in each language | Side to move after the last move | Win for either color or draw | Localized terminal result takes precedence over check and all square buttons are disabled | `SetupControllerOutcomeTest.presentsTerminalResultInsteadOfCheck`, `GameEndingViewTest.displaysResultAndRestartsInSelectedLanguage` | Yes |
| GE38 | Click New Game after a terminal result | White | Restart with English or Spanish still selected | New Game is enabled. Restart restores all square buttons, the board, and localized White turn feedback | `GameEndingViewTest.displaysResultAndRestartsInSelectedLanguage` | Yes |

## Stored outcome query

| ID | Method | State/input | Expected result | Implemented? | Automated test |
| --- | --- | --- | --- | --- | --- |
| GE39 | `Game.getOutcome()` | Standard game just created, before any move | `ONGOING` | No | No direct assertion before the first move. GE33 verifies `ONGOING` during play. |
| GE40 | `Game.getOutcome()` | Fool's Mate, White's mating sequence, or the documented stalemate sequence has just finished | `BLACK_WINS`, `WHITE_WINS`, or `STALEMATE`, respectively | Yes | [GameOutcomeIntegrationTest.evaluatesCompletedMoveSequences](../../src/test/java/domain/GameOutcomeIntegrationTest.java) |
| GE41 | `Game.getOutcome()` | New Game just started after a win for either color or stalemate | `ONGOING` | Yes | [GameOutcomeIntegrationTest.terminalGameRejectsSelectionAndMovesUntilRestart](../../src/test/java/domain/GameOutcomeIntegrationTest.java) |

GE32 also relies on [GameCastlingTest.newGameRestoresCastlingRights](../../src/test/java/domain/GameCastlingTest.java)
and [GameEnPassantTest.resetClearsOpportunity](../../src/test/java/domain/GameEnPassantTest.java)
for the special-move reset assertions.

## Component verification

GE35 and GE36 use a recording probe to verify source filtering, destination
order, and early exit. The evaluator's decision table is tested by
`GameOutcomeEvaluatorTest.reportsOngoingWithAnAvailableMove` and
`GameOutcomeEvaluatorTest.distinguishesTerminalOutcomesWhenNoMoveIsAvailable`.
Those tests use the real attack detector with a controlled candidate probe.
GE01 uses the untouched standard board and runs each probe candidate through
`Game.tryMove()` on a fresh real game. Two independently chosen knight
moves witness availability, and the attack detector confirms White's
king is safe before evaluation and after accepted trial moves. The
evaluated game retains its board, all square references, and White to move.
This positive availability check is specific to the opening fixture.
GE02–GE23 use real Board previews and Game's shared legality implementation.
The only-defense tests accept the named candidate, then exclude that same
candidate and require the scan to find none. GE23 checks check, active color,
and all 64 live references after repeated queries. The arbitrary-board probe
checks ordinary geometry and king safety without reading the current game's
special-move rights.

Game resolves ordinary moves, en passant, and castling through one read-only
operation. The four-coordinate probe accepts a candidate based on that
operation, and live move execution uses the resolved move kind. The en
passant preview removes the captured pawn before the king-safety check.
Castling uses the existing rights, path, and king-square attack checks. The
rook and king both move before outcome evaluation. Promotion, rights, and
en passant state are finalized before switching the turn and storing the
next player's outcome.

GE24 establishes en passant eligibility through the actual previous double
advance. Its ordinary-only scan finds no defense. Repeated live scans
preserve the board and turn, and the defense remains executable. GE26
checks the castling candidate directly, rejects an invalid promotion choice
without losing the right to castle, and verifies both pieces, turn, and
outcome after the castle. GE25 and GE27 verify promotion availability and
the chosen piece's effect on the active player's outcome.

GE28–GE34 verify stored outcomes, guards, rejected-move preservation, and
restart using real game sequences. The terminal guard test also arranges
the existing exposed board to give the active side an otherwise legal move.
This distinguishes the stored guard from ordinary rejection in a position
with no legal moves. The same test verifies that a rejected castle preserves
the right in the checkmate fixtures and leaves it revoked in the stalemate
fixture, where Black's king moved during the game. The current Game tracks special-move rights instead of
storing a general move history. The existing
`GameCastlingTest.newGameRestoresCastlingRights` and
`GameEnPassantTest.resetClearsOpportunity` verify reset of special-move
state.

## Proposed implementation increments

1. Drive the outcome table and scan with failing tests first. Commit the
   observed RED before implementing the corresponding behavior. Keep the
   evaluator disconnected from live termination. Verify GE35 and GE36 with
   a recording probe and use independent expected outcomes for classification.
2. After PR #24 and team agreement on shared legality, verify the ordinary
   check, mate, stalemate and defense positions against that check. Cover
   board preservation and retain existing movement and safety regressions.
   Tests that pass when introduced receive coverage commits.
3. Once pawn turns and all three special moves are integrated, drive
   GE24–GE27 before enabling live outcome evaluation. Then drive terminal
   state, reset, and preserved rejection state through GE28–GE34.
   Coordinate English and Spanish result presentation with Evan.
4. Run the Java 11 clean build and PIT, review all five quality reports,
   and regenerate any missing reports before recording final metrics.
   Preserve thresholds, suppression scopes, and all existing tests.
