# Game Endings Boundary Value Analysis

## Proposed contract

Evaluate the position for the active color after a completed move. A
package-private `GameOutcomeEvaluator` will check whether that color is in
check and whether it has any legal move. `GameOutcome` has four values:
`ONGOING`, `WHITE_WINS`, `BLACK_WINS`, and `STALEMATE`. Check remains a
separate query. The public Game API proposal is `Game.getOutcome()` alongside
the check query proposed in PR #24.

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

PR #24 is open at the checkpoint. It previews ordinary moves with
`Board.afterMove()` and checks safety inside `Game.tryMove()`, so there is no
reusable legality entry point yet. PR #25 depends on PR #24 and currently
documents playable pawn turns. Coordinate extraction of a single shared
check with those owners before wiring ordinary gameplay to this evaluator.
The special-move owners must extend that check to use the same position
metadata and final preview as actual execution. Promotion availability
includes any legal choice of queen, rook, bishop, or knight.

An ordinary-move-only result is provisional. Keep it out of live termination
until playable pawn turns, promotion, en passant, and castling all participate
in the shared check. Evaluate results after the full move and any required
promotion choice have been committed and the active color has changed.
For a terminal result, reject subsequent selections and move attempts before
mutation. A rejected move preserves board identity, square references, active
color, history, special-move rights, and outcome. New Game restores the
standard board, White to move, and `ONGOING`.

Coordinate the outcome API, promotion completion signal, state metadata,
and view callback with the owners before changing shared files. The view
proposal is an optional `SetupView.showResult(String)` callback after the
final board refresh. The controller supplies localized text from English and
Spanish bundles for a White win, Black win, or stalemate. Restart clears the
result presentation. Repetition, move-count and dead-position draws are
pending team scope decisions. Schedule them separately if required, since
they need additional state or outcome rules.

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
active color, history, and special-move rights where the pipeline exposes
them. `No` means pending implementation and verification.

## Outcome and defensive move cases

| ID | Position | Queried color | Partition or boundary | Expected result | Planned automated test | Implemented? |
| --- | --- | --- | --- | --- | --- | --- |
| GE01 | Standard starting board | White | No check, multiple legal moves | `ONGOING`, no check | `GameOutcomeEvaluatorTest.startingPositionHasLegalMoves` | Yes |
| GE02 | `ka6 qb7 Kc8` | White | In check, exactly one king escape | Only c8–d8 is legal. `ONGOING`, in check. | `GameOutcomeEvaluatorTest.findsOnlySafeKingMove` | No |
| GE03 | `Kc6 Qb7 ka8` | Black | Corner checkmate by a sliding piece | No legal move. `WHITE_WINS`. | `GameOutcomeEvaluatorTest.detectsCheckmateForEitherColor` | No |
| GE04 | `Ka1 qb2 kc3` | White | Corner checkmate by a defended queen | No legal move. `BLACK_WINS`. | `GameOutcomeEvaluatorTest.detectsCheckmateForEitherColor` | No |
| GE05 | `Kd1 qb2 ng2 nc3 kc8` | White | Edge checkmate by knight on c3 | No legal move. `BLACK_WINS`. | `GameOutcomeEvaluatorTest.detectsEdgeKnightMate` | No |
| GE06 | `Ka1 pb2 kc2 nc3` | White | Corner checkmate by pawn on b2 | No legal move. `BLACK_WINS`. | `GameOutcomeEvaluatorTest.detectsPawnMate` | No |
| GE07 | `Kh3 kf3 pg4 rh6` | White | Synthetic double check by g4 pawn and h6 rook | No legal move or king escape. `BLACK_WINS`. | `GameOutcomeEvaluatorTest.detectsDoubleCheckMate` | No |
| GE08 | `Kc7 Qb6 ka8` | Black | No check, zero moves | `STALEMATE`. | `GameOutcomeEvaluatorTest.detectsStalemateForEitherColor` | No |
| GE09 | `Ka1 kc2 qb3` | White | No check, zero safe king destinations and no other pieces | `STALEMATE`. | `GameOutcomeEvaluatorTest.detectsStalemateForEitherColor` | No |
| GE10 | `Ka1 kc2 qb3 Ph3` | White | King has no safe destination, one legal pawn move | Only h3–h4 is legal. `ONGOING`, no check. | `GameOutcomeEvaluatorTest.findsPawnMoveWhenKingCannotMove` | No |
| GE11 | `Ka1 Na2 kc2 qb3 ra8` | White | King has no safe destination and the apparent knight moves expose the king | No legal move. `STALEMATE`. | `GameOutcomeEvaluatorTest.pinnedKnightDoesNotPreventStalemate` | No |
| GE12 | `kf7 Kh7 rh8` | White | In check, only the king can capture the attacker | Only h7×h8 is legal. `ONGOING`, in check. | `GameOutcomeEvaluatorTest.findsOnlyKingCaptureDefense` | No |
| GE13 | `Ka1 Nd1 qb2 kc3` | White | In check, the king is immobile and a different piece can capture the attacker | Only d1×b2 is legal. `ONGOING`, in check. | `GameOutcomeEvaluatorTest.findsOnlyNonKingCaptureDefense` | No |
| GE14 | `Ka8 Rb3 kc7 qa1` | White | In check, exactly one interposition against a sliding attack | Only b3–a3 is legal. `ONGOING`, in check. | `GameOutcomeEvaluatorTest.findsOnlySlidingAttackBlock` | No |
| GE15 | `Ka1 ka3 Pd3 rb5 ne6 qg7` | White | In check, exactly one pawn defense | Only d3–d4 is legal. `ONGOING`, in check. | `GameOutcomeEvaluatorTest.findsOnlyPawnDefense` | No |

## Invalid apparent defenses and preservation

Check named candidates through the shared legality check as well as testing
their relevant position outcome. Do not derive the expected outcome from
the production search. The only-defense cases can verify their named
candidate independently and exercise the scan with the proven fixture.

| ID | Position and candidate | Queried color | Partition or boundary | Expected result | Planned automated test | Implemented? |
| --- | --- | --- | --- | --- | --- | --- |
| GE16 | `Ke1 ra2 ka8`, e1–e2 | White | King moves onto a rook-attacked square | Candidate rejected. Other king moves remain, so `ONGOING`. | `GameOutcomeEvaluatorTest.rejectsKingMoveOntoAttackedSquare` | No |
| GE17 | `Ka1 qb2 kc3`, a1×b2 | White | King captures a defended checker | Candidate rejected. `BLACK_WINS`. | `GameOutcomeEvaluatorTest.rejectsCaptureOfDefendedChecker` | No |
| GE18 | `Ke1 Re2 re8 ka8`, e2–f2 | White | Pinned rook leaves the e-file | Candidate rejected. `ONGOING`. | `GameOutcomeEvaluatorTest.rejectsPinnedRookMove` | No |
| GE19 | `Ke1 Re2 re8 bb4 ka8`, e2–d2 | White | Blocks the bishop check but exposes the rook attack | Candidate rejected. Other defenses remain, so `ONGOING` with check. | `GameOutcomeEvaluatorTest.rejectsDefenseExposingAnotherAttack` | No |
| GE20 | `Ke1 Rh1 re8 ka8`, h1–h2 | White | Unrelated move leaves current check unresolved | Candidate rejected. Other defenses remain, so `ONGOING` with check. | `GameOutcomeEvaluatorTest.rejectsMoveLeavingCheck` | No |
| GE21 | `Ke1 Ra2 nf3 ka8`, a2–e2 | White | An attempted interposition cannot block knight check | Candidate rejected. Other defenses remain, so `ONGOING` with check. | `GameOutcomeEvaluatorTest.rejectsAttemptToBlockKnightCheck` | No |
| GE22 | `Ke1 Re2 ke8`, e2×e8 | White | Synthetic position offers an opposing-king capture | Candidate rejected. Other moves remain, so `ONGOING`. | `GameOutcomeEvaluatorTest.rejectsOpposingKingCapture` | No |
| GE23 | GE13, evaluate twice without playing the defense | White | Search finds a capture on a preview; repeated read-only query | Same `ONGOING` with check twice. Queen remains on b2, knight remains on d1, and board, turn, history, and rights remain unchanged. | `GameOutcomeEvaluatorTest.repeatedEvaluationPreservesPosition` | No |

## Special-move compatibility

These cases depend on teammate functionality. An ordinary-only position
classification cannot establish the result when a special move is the
remaining defense. GE24 has no ordinary defense. After en passant, remove
the pawn on d5 in the hypothetical position before testing king safety.
For GE27, the chosen piece determines the check and availability result.

| ID | Position and state | Queried color | Partition or boundary | Expected result | Planned automated test | Implemented? |
| --- | --- | --- | --- | --- | --- | --- |
| GE24 | `Kc4 Pe5 kc6 pd5 qb2 rb3`, Black just played d7–d5 | White | En passant is the only legal defense | e5×d6 en passant removes d5 and resolves check. Before play, `ONGOING` with check. Depends on en passant. | `GameOutcomeIntegrationTest.enPassantOnlyDefensePreventsMate` | No |
| GE25 | `Ka1 Ph7 kc2 qb3` | White | Promotion on h8 is the only legal move destination | Promotion is available, so `ONGOING`. Depends on promotion. | `GameOutcomeIntegrationTest.promotionOnlyMovePreventsStalemate` | No |
| GE26 | `Ke1 Rh1 ke8`, White kingside castling rights and clear transit | White, then Black after castling | Castling candidate through shared legality; complete two-piece result | e1–g1 is legal. After king g1 and rook f1 are committed, Black is `ONGOING` and out of check. Depends on castling. | `GameOutcomeIntegrationTest.evaluatesCompletedCastle` | No |
| GE27 | `Kg6 Pf7 kh8`, play f7–f8 and choose a queen or bishop | Black after promotion | Evaluate final position after promotion; choice changes outcome | Queen on f8 yields `WHITE_WINS`. Bishop on f8 leaves g8 available, so `ONGOING`. Depends on promotion. | `GameOutcomeIntegrationTest.promotionChoiceDeterminesOutcome` | No |

## Game lifecycle and scan mechanics

The lifecycle cases depend on the complete shared legality pipeline.
Fool's Mate starts from the standard board with
`f2f3 e7e5 g2g4 d8h4`. The standard-board stalemate sequence is
`e2e3 a7a5 d1h5 a8a6 h5a5 h7h5 a5c7 a6h6 h2h4 f7f6 c7d7 e8f7 d7b7 d8d3 b7b8 d3h7 b8c8 f7g6 c8e6`.
The check-with-defense sequence is `b1c3 b8c6 c3d5 c6b8 d5c7`, with
Black able to defend by playing d8×c7.

| ID | Position and action | Queried color | Partition or boundary | Expected result | Planned automated test | Implemented? |
| --- | --- | --- | --- | --- | --- | --- |
| GE28 | Standard board, complete Fool's Mate | White after Black's final move | Successful move leaves the next player in check with zero legal moves | Game stores `BLACK_WINS`. | `GameOutcomeIntegrationTest.foolsMateSetsBlackWinner` | No |
| GE29 | Standard board, complete the stalemate sequence | Black after White's final move | Successful move leaves the next player with no legal moves and no check | Game stores `STALEMATE`. | `GameOutcomeIntegrationTest.completedStalemateSetsDraw` | No |
| GE30 | Snapshot after GE28, attempt b1–c3 | White | Move attempted in a checkmated game | Rejected at the terminal-state guard; all squares, turn, history, rights, and outcome stay unchanged. | `GameOutcomeIntegrationTest.checkmateRejectsFurtherMoves` | No |
| GE31 | Snapshot after GE29, attempt g8–f6 | Black | Move attempted in a stalemated game | Rejected at the terminal-state guard; all squares, turn, history, rights, and outcome stay unchanged. | `GameOutcomeIntegrationTest.stalemateRejectsFurtherMoves` | No |
| GE32 | Reset after each terminal outcome in GE28 and GE29 | White after reset | Restart from win or draw | Fresh starting board, White active, `ONGOING`, cleared history and restored starting rights. | `GameOutcomeIntegrationTest.newGameClearsTerminalOutcome` | No |
| GE33 | Standard board, play the check-with-defense sequence, then Black plays d8×c7 | Black in check, then White after defense | Check with a legal defense | Game stays `ONGOING` during check, accepts the defense, and switches to White. | `GameOutcomeIntegrationTest.checkDoesNotTerminateGame` | No |
| GE34 | Snapshot after the check-with-defense sequence, attempt b8–a6 | Black | Nonterminal rejection that would leave check | Rejected; board, turn, history, rights, and `ONGOING` stay unchanged. | `GameOutcomeIntegrationTest.rejectedDefensePreservesGameState` | No |
| GE35 | `Ra7 Ke1 ke8`, recording probe accepts a7–a8 | White | First legal candidate in row-major order | True on the first candidate; the probe receives no later calls. | `GameOutcomeEvaluatorTest.stopsAfterFirstLegalMove` | Yes |
| GE36 | `Ke8` and one eligible black piece at h2, once per type; include black king at a2 for non-king variants. Recording probe accepts h2–h1 in one run and rejects every candidate in another. | Black | Synthetic scanner fixture, last candidate or zero matches | True when the final pair succeeds and false only after exhaustion otherwise. Each type at h2 is scanned, and the opposing source at e8 is skipped. | `GameOutcomeEvaluatorTest.scansEveryPieceTypeThroughLastDestination` | Yes |

## Component verification and remaining dependencies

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
GE02–GE23 still need the shared legality check for their full expectations.

PR #24 merged king safety at `b9f2324`. GitHub main advanced to `4b7cbcc`
with PR #26, which includes playable pawn turns and promotion. That version
has a private `Game.isLegalMove()` using `Board.afterMove()`. The feature
branch remains based on `f6dde20`, so these tests use that branch's
public Game API. Full position verification still needs a coordinated
shared legality entry point. Live termination also needs en passant and
castling in the same pipeline. No live caller receives these component
results.

### Additional evidence for pending positions

| Cases | Test | Verified evidence | Remaining assertion |
| --- | --- | --- | --- |
| GE03–GE09, GE11 | `GameOutcomePositionTest.checksAttackStatusInEndingFixtures` and `detectsBothDoubleCheckSourcesIndependently` | Check or no check in the documented position, including each double-check attacker independently | Exhaustive legal-move availability and the resulting outcome |
| GE02, GE10, GE12–GE15 | `GameOutcomePositionTest.verifiesGeometryAndAttackStatusForNamedMoves` | The named move passes basic geometry and occupancy. In the independently specified resulting fixture the moving king is safe. | The shared legality check accepts that move and the scan finds exactly one legal move |
| GE11, GE16–GE21 | `GameOutcomePositionTest.identifiesAttacksAfterApparentDefenses` | Each named move passes basic geometry, and the independently specified resulting fixture leaves the moving king attacked | Rejection by the shared legality check and the full position outcome |
| `GE33` | `GameOutcomePositionTest.playsNamedKnightCheckDefenseOnRealBoard` | Real alternating turns produce Black's check. Black's queen removes the knight and resolves check; only the two transfer squares change and the turn passes to White. | The game continues to report `ONGOING` once outcome evaluation is wired to the live game |

The sparse tests create the before and after fixtures separately from the
documented positions. They exercise the production movement and attack
queries without implementing a test-side legality pipeline. In particular,
attack detection in a supplied after-position does not verify the
production preview or prove no other defenses exist. GE02–GE34 remain
pending and live termination remains disconnected.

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
