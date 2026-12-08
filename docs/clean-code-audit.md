# CS 380 Clean Code audit

## 1. Executive summary

**The code is generally readable, but the mutable board boundary and incomplete isolation of central game logic are credible A-grade risks.** The most serious issue is a public API that can invalidate the game state without going through the rules. The most consequential testing issue is that controlling board lookup or substituting a view does not isolate the production classes still executing behind those boundaries.

The audit covers the Java sources at `13da71f` on `docs/final-bva-index`. The Java sources, Gradle configuration and analyzer filters match audited main `819e7b4`. The inventory below covers 56 Java files, comprising 19 production and 37 test-source files, including support files. Source review was supplemented by repository-wide searches and the existing history and report evidence. The latest verified identical-source run had 997 passing tests, zero missed complexity, 475/475 mutants killed, and zero reported Checkstyle or SpotBugs findings. This audit did not rerun that pipeline.

There are **19 confirmed findings**, counted by distinct issue rather than files affected. Chapters **6, 9 and 10** present the largest grading risk. Chapters 2–5 contain mostly localized maintainability issues. The instructor explicitly assesses chapters 1, 2, 3, 4, 5, 6, 7, 9 and 10. Course-specific isolation checks are identified separately. The full grading rubric and any universal isolated-test requirement per class remain unverified. [Instructor feedback](instructor-code-review.md) · [Earlier quality audit](final-quality-audit.md)

## 2. Chapter-by-chapter compliance

Each short label restates one requested checklist item. PASS describes the reviewed practice. PARTIAL indicates mixed evidence. FAIL identifies a concrete counterexample. NOT APPLICABLE covers techniques absent or unnecessary here. UNVERIFIED covers claims requiring historical or policy evidence. Findings below give exact paths, snippets and remediation. Short filenames in this section are unique in the source tree.

### Chapter 1

| Checklist item | Status | Evidence |
| --- | --- | --- |
| Intended behavior is clear | PARTIAL | Piece and CastlingRights read clearly. CC04 names a workflow step misleadingly. |
| Understandable without unnecessary explanation | PARTIAL | Most predicates explain themselves. CC16 requires understanding a parking algorithm. |
| Avoids unnecessary complexity | PARTIAL | CC05 and CC16. |
| Avoids unnecessary duplication | FAIL | CC07 and CC13 duplicate algorithms. |
| Easy to maintain and change | PARTIAL | Rule changes generally stay in domain. CC07 and CC08 require synchronized edits. |
| No abandoned or unused features | PASS | Draws, variants, claims, rendering callbacks and resource keys all have reachable uses. No confirmed abandoned Java feature. |
| Meaningful automated tests | PASS | Board identity, move acceptance, rights expiry and exact outcomes are asserted. CC12–CC17 are localized improvements. |
| Boy Scout Rule | UNVERIFIED | Refactors exist, including b93343c and 0b8212a. A universal historical claim cannot be proven from the final tree. |

### Chapter 2

| Checklist item | Status | Evidence |
| --- | --- | --- |
| Variable names communicate purpose | PARTIAL | CC09 and CC19. |
| Method names communicate effect | PARTIAL | CC04 and CC11. |
| Class names communicate responsibilities | PARTIAL | KnightTurnViewTest now covers several unrelated feature families, CC17. |
| Names stand without explanatory comments | PARTIAL | King dispatch is explained by a comment, CC10. |
| Names do not imply wrong behavior or structures | FAIL | DrawHistory.claim computes eligibility. Game.claimDraw can end the game, CC04. |
| Similar names represent aligned concepts | PARTIAL | The two Game legality entries differ in special-move scope, CC04. |
| No visually confusing names | PASS | No l/I/O lookalike conventions found. |
| Names reflect current implementation | PARTIAL | KnightTurnViewTest scope grew, CC17. |
| No arbitrary numbered names | PASS | No numbered identifiers serving as data labels found. Case IDs in test comments are trace references. |
| No meaningless Data/Info/Object suffixes | PASS | No such naming scheme found. |
| Different names convey meaningful distinctions | PARTIAL | Destination intent versus draw action in CC04 and CC11. |
| Pronounceable names | PASS | En passant and castling names use chess terminology. |
| Searchable important identifiers | PASS | GameOutcome, MoveProbe, and KnightMovement are searchable. |
| Named meaningful constants | PARTIAL | Draw thresholds are named. Identical board and castle facts have multiple owners, CC08. |
| Single letters restricted to clear contexts | PARTIAL | Coordinates in loops are clear. Fixture variable f spans long Swing scenarios, CC19. |
| No Hungarian notation | PASS | No type-encoded identifier convention found. |
| No unnecessary member prefixes | PASS | Private fields use ordinary names. |
| Meaningful interface/implementation names | PASS | SetupView and SetupWindow describe their roles. MoveProbe describes the seam. |
| Little mental mapping | PARTIAL | CC05 coordinate sequences and CC16 fixture internals. |
| Abbreviations obvious | PASS | col and row are conventional and spatially paired. |
| Classes named with nouns | PASS | Board, DrawHistory, CastlingRules, Messages. |
| Methods named with verbs | PARTIAL | DrawHistory.claim is a misleading command verb, CC04. Domain accessors such as knightMovement are concise. |
| Descriptive Boolean predicates | PARTIAL | Core predicates are good. CC09 uses similar rights and legal-castle vocabulary. |
| Accessor/predicate consistency | PARTIAL | Game getters and Board.knightMovement use two acceptable local styles. CC04 is the meaningful ambiguity. |
| No gratuitous jokes | PASS | Fool's Mate is a chess scenario name. |
| Consistent words for concepts | PARTIAL | Rights versus full legality and claim versus preview, CC04/CC09. |
| No overloaded words for unrelated operations | PARTIAL | showInvalidMove also presents draw instructions, CC11. |
| Appropriate solution-domain terminology | PASS | Defensive copy, preview, message bundle and rendering roles are recognizable in code. |
| Appropriate chess terminology | PASS | Castling, promotion, half-move, and stalemate. |
| Sufficient context | PARTIAL | CC16 and CC19. |
| No gratuitous context | PASS | Piece.getColor and localized resource keys are appropriately scoped. |

### Chapter 3

| Checklist item | Status | Evidence |
| --- | --- | --- |
| Functions reasonably short | PARTIAL | SetupWindow.createWelcome and Game's move transaction are readable but have sections that could be named, CC05. |
| No excessive nesting | PASS | Early guards in MovementValidator and CastlingRules. Board scans require two loops. |
| Small loop and conditional bodies | PASS | CastlingRules.isPathEmpty and GameOutcomeEvaluator scans. |
| Complex blocks extracted when beneficial | PARTIAL | Game already extracts resolveMove/applyMove. Remaining ordering and argument burden in CC05. |
| One conceptual responsibility per function | PARTIAL | Game.tryMove is one transaction, with rule sequencing detail that obscures the operation, CC05. |
| No unrelated sections | PASS | SetupWindow.createWelcome groups sections of one screen. CC18 identifies a separate test artifact concern. |
| Independently changing responsibilities separated | PARTIAL | Promotion policy and draw key construction have multiple relevant locations, CC05/CC08. |
| Consistent abstraction levels | PARTIAL | Game claims mix intent, hypothetical application, rights and key construction, CC05. |
| Business logic avoids low-level detail | PARTIAL | Board storage stays private, but Game.isLegalMove relies on a preclassified boolean, CC05. |
| Stepdown ordering | PARTIAL | Game.finishDraw interrupts public API sequence and test helpers interrupt cases, CC06/CC19. |
| Intentional helper names | PARTIAL | CC04 and CC16. |
| Switches avoid duplicate behavior | PARTIAL | Geometry shared for knights, repeated for sliders and kings, CC07. |
| Investigates repeated type dispatch | FAIL | CC07 shows matching attack/move geometry and distinct pawn occupancy requirements. |
| Polymorphism where beneficial | NOT APPLICABLE | No demonstrated benefit from a hierarchy for six stable pieces. Small shared geometry suffices. |
| Avoid hierarchy for stylistic reasons | PASS | Enum dispatch is bounded. CC10 concerns branch intent only. |
| Minimum reasonable arguments | PARTIAL | CC05. |
| Prefer zero or one argument where appropriate | PARTIAL | Public coordinate API is useful. Private move/preview forwarding still invites a grouped value, CC05. |
| Clear relationships for two arguments | PASS | Board.getPieceAt(row,col), rights predicates and move count flags have identifiable use. |
| Investigate three or more arguments | PARTIAL | Multiple private five-to-seven-argument calls, CC05. Board.castle packages a single coordinated operation. |
| Group related arguments when beneficial | PARTIAL | CC05. |
| Understandable argument order | PARTIAL | Source before destination is consistent, but all-int forwarding creates avoidable transposition risk, CC05. |
| Avoid boolean flags combining responsibilities | PARTIAL | Config flag superKnights is legitimate. Private enPassant flag changes validation and preview, CC05. |
| Avoid output arguments | PASS | Board copies return values. applyMove intentionally commands a named board. |
| Names communicate how to call | PARTIAL | Board setup has an implicit fresh-board precondition, CC02. |
| No unexpected side effects | PARTIAL | CC01/CC02 allow unintended external mutation. |
| Queries do not mutate application state | PASS | Game.evaluateOutcome and DrawHistory eligibility computations read only. |
| Validation does not mutate board | PASS | Game uses Board previews. Preservation tests compare original references. |
| Names communicate side effects | PARTIAL | CC04 and CC11. |
| Separate commands and queries | PARTIAL | Actual paths are separate, but DrawHistory naming blurs the distinction, CC04. |
| Exceptions for exceptional failures | PASS | Missing king, missing key and pre-start action are exceptions. Illegal candidate is a normal false result. |
| Extract complex try/catch when useful | NOT APPLICABLE | No complex production catch blocks. |
| Error handling independent of main flow | PASS | Guard clauses communicate rejection, with two API edges CC02/CC03. |
| Focused error functions | PASS | requireStartedGame and test exception assertions isolate the relevant path. |
| Consolidate repeated business logic | FAIL | CC07 and CC08. |
| Investigate repeated movement validation | FAIL | Same ray scan implemented twice, CC07. Full move and attack semantics must remain distinct. |
| Investigate repeated coordinate validation | PARTIAL | Bounds checks repeat across domain. For Board raw array lookup the exception is an intentional contrasting contract. CC08. |
| Investigate repeated initialization | PASS | Game.startNewGame centralizes setup/reset. Controller and window perform different levels of initialization. |
| Straightforward flow | PARTIAL | Game move/claim sequencing requires careful reading, CC05. |
| Evaluate multiple returns on readability | PASS | Early returns in validators and safety checks improve clarity. |
| Early returns reduce nesting | PASS | Exemplified by CastlingRules.isLegalCastling. |

### Chapter 4

| Checklist item | Status | Evidence |
| --- | --- | --- |
| Retain required legal notices | PASS | Source review found no missing Java header required by the local convention. Asset attribution is separately recorded in the resource NOTICE. |
| Informative comments add information | PASS | GameOutcomeEvaluator explains probe binding. GameDrawTest explains independent knight cycle lengths. |
| Explain non-obvious design decisions | PARTIAL | BoardStub split-storage hazard lacks a local warning, CC14. |
| Clarify surprising behavior | PARTIAL | SetupView documents canceled promotion, but Board setup precondition is off-code, CC02. |
| Warn about consequential behavior | FAIL | getBoard lacks a warning for mutation against game history, CC01. |
| Genuine TODOs | NOT APPLICABLE | No Java TODO requiring triage was identified. |
| Explain significant implementation details | PARTIAL | Sparse fixture has mechanics comment but lacks its retained-history contract, CC16. |
| Useful, accurate public API Javadoc | PARTIAL | Public rules and accessor contracts mostly live in BVA. Add targeted javadoc for surprising preconditions, CC02. |
| No vague comments | PASS | Most comments are tied to an explicit branch, assertion or BVA entry. |
| Avoid restating code | PARTIAL | Some BVA comments restate the assertion but carry IDs. Keep trace IDs, trim repeated prose, CC19. |
| No misleading comments | PARTIAL | Public default/setup assumptions deserve precision, CC02/CC11. |
| No outdated comments | PASS | No confirmed stale explanatory Java comment. Retired BVA references are documentation outside this Java audit. |
| No meaningless mandated comments | PASS | No filler parameter docs or routine catch banners. |
| No journal comments | PASS | No embedded commit/author history. |
| No boilerplate or noise | PARTIAL | Some test comments repeat scenario wording, CC19. |
| No comments compensating for poor names | PARTIAL | King branch comment is required to interpret default, CC10. |
| No position markers or section banners | PASS | No material Java section banner problem. |
| No closing-brace comments | PASS | No closing-brace labels found. |
| No redundant author attribution | PASS | No Java author tags identified. |
| No commented-out production | PASS | No disabled Java block identified. |
| No unnecessary HTML in ordinary comments | PASS | No such formatting identified. |
| No distant/unrelated comments | PASS | Comments sampled against their immediate statements and test actions. |
| No excessive irrelevant information | PASS | Fixture comment is relevant. Keep only useful mechanics and preconditions. |
| Clear relationship to nearby code | PASS | BVA IDs identify the corresponding test and local scenario. |
| Headers do not compensate for unclear methods | PASS | Methods generally self-identify. CC10 is an inline branch comment. |
| No boilerplate private Javadoc | PASS | None identified. |
| Parameter docs match actual arguments | NOT APPLICABLE | No parameter-tag Javadocs to reconcile. |
| Return docs match behavior | PARTIAL | Empty-square and cancellation contracts exist in BVA/comments. CC04 warrants explicit naming. |
| Exception docs match behavior | PARTIAL | Board bounds and missing-king behavior are tested. API preconditions are mostly external to Java, CC02. |
| Documented pre/postconditions are accurate | PARTIAL | Board BVA describes setup on fresh boards, public method has no local precondition. |
| Javadocs accurate after refactor | UNVERIFIED | Sparse existing Javadocs. No guarantees from history beyond audited version. |

### Chapter 5

| Checklist item | Status | Evidence |
| --- | --- | --- |
| Readable file size | PARTIAL | KnightTurnViewTest grew into a multi-feature suite, CC17. Game size is assessed by responsibilities. |
| High-level before details | PARTIAL | Game and selected test helper ordering, CC06/CC19. |
| Blank lines between concepts | PARTIAL | PieceType declaration lacks the package separator used in Color, CC19. |
| Group related statements | PARTIAL | CastlingRulesTest helpers interrupt case groups, CC19. |
| Locals near first use | PASS | Game resolves candidates before reading mover. Views declare labels near construction. |
| Fields near class start | PASS | Game, Board, BoardView and SetupWindow. |
| Related dependent functions nearby | PARTIAL | Repetition preview and normal rule applicability are separated in Game, CC05. |
| Callers generally above callees | PARTIAL | Most controller and GUI helpers follow this pattern. Game.finishDraw interrupts public commands, CC06. |
| Group conceptually related functions | PARTIAL | CC05, CC06 and CC19. |
| Organize public API and private helpers | PARTIAL | Public query/command boundary in Game crosses helper ordering, CC06. |
| Order helps comprehension | PARTIAL | CastlingRulesTest and MovementValidatorTest could group test helpers, CC19. |
| Lines reasonably short | PASS | Configured 120-character check, supported by identical-source reports. |
| Configured maximum line length | PASS | Checkstyle LineLength, no project line-length suppressions. |
| Whitespace communicates operations | PASS | Configured whitespace rules and readable operators. |
| No artificial column alignment | PASS | No production cosmetic alignment found. Parameter tables may align explicit test coordinates. |
| Consistent indentation | PASS | Four-space Checkstyle rule. |
| Clear nested scopes | PASS | Swing and domain loops consistently braced. |
| Empty scopes visible | PASS | SetupView default no-ops have optionality comments. Main constructor is private and empty. |
| Consistent brace convention | PASS | Curly and NeedBraces gates. |
| Production formatting consistency | PARTIAL | Small vertical deviations in CC19. |
| Test formatting consistency | PARTIAL | Helper placement and some fixture wording differ, CC19. |
| Checkstyle reflects standards | PASS | Names, whitespace, imports, line length and magic numbers are enforced. Documentation calls the standard proposed. |
| Narrow justified Checkstyle suppressions | PASS | Only MagicNumber within the Java test tree. Explicit boundary inputs help traceability. |
| No concealed formatting violations | PASS | No formatting filter found. SpotBugs suppresses behavioral warnings only. |

### Chapter 6

| Checklist item | Status | Evidence |
| --- | --- | --- |
| Hide unnecessary representation | FAIL | Game exposes live mutable Board, CC01. |
| Meaningful public abstractions | PARTIAL | Board lookup is meaningful. Public mutable setup is usable through the Game view boundary, CC01. |
| Representation can change independently | PARTIAL | Identity assertions G03/G04 bind consumers to live Board identity, CC01. |
| Avoid automatic field getters/setters | PASS | Game rights/history have no raw public accessors. Piece exposes only intentional value data. |
| Mutable internal state protected | FAIL | CC01. |
| Callers cannot bypass invariants | FAIL | CC01 reproduces duplicate pawns and stale state. |
| Intentional behavioral/data design | PARTIAL | Game is behavioral and Piece value-like. Board is deliberately stateful, but exposure is unsafe. |
| Behavioral objects expose meaningful operations | PARTIAL | Use Game's explicit actions; Board alias breaks boundary, CC01. |
| Data structures expose data intentionally | PASS | Piece exposes type/color without mutators. |
| Avoid awkward hybrids | PARTIAL | Game behavior plus mutable Board alias, CC01. |
| Responsibilities placed intentionally | PARTIAL | Draw history is separate, but repeated castling and geometry knowledge remains, CC07/CC08. |
| Avoid unrelated internal knowledge | PARTIAL | Castling coordinates replicated in multiple classes, CC08. |
| Investigate long object navigation | PASS | View traverses Swing metadata and intentional Piece data. Traversal is appropriate there. |
| Avoid train wrecks exposing internals | PARTIAL | game.getBoard().setupStartingPosition can alter internals, CC01. |
| Avoid manipulating objects returned by unrelated objects | FAIL | Public API permits this. Tests intentionally use the alias for fixtures, which demonstrates its reach. |
| Behavior lives with responsible owner | PARTIAL | Board state changes can bypass Game metadata, CC01. |
| Distinguish intentional data chaining | PASS | BoardView reading Piece.getType after lookup is justified rendering data access. |
| DTO purpose legitimate | NOT APPLICABLE | No separate production DTO layer. |
| DTOs avoid unrelated business logic | NOT APPLICABLE | No separate DTO layer. |
| Do not confuse representation and behavior | PARTIAL | Coordinate and state coupling in CC01/CC05. |

### Chapter 7

| Checklist item | Status | Evidence |
| --- | --- | --- |
| Appropriate exceptions for exceptional failures | PASS | AttackDetector throws on missing king; Messages rejects nulls/missing keys. |
| Avoid complicating callers with error codes | PASS | No numeric error codes. Dialog indexes are translated to a domain choice or cancellation. |
| Separate negative results from faults | PARTIAL | CC03 exposes a presentation error on a rejected terminal command. |
| Illegal move false is normal | PASS | Game.tryMove and validators use expected predicates. |
| Exceptional behavior has automated tests | PARTIAL | Tested nulls, missing keys/kings and pre-start operations. Missing explicit fresh-setup misuse contract, CC02. |
| Failure paths considered before implementation | PARTIAL | Piece null rejection and move bounds have test-first diffs. Earliest histories remain incomplete, CC15. |
| Verify appropriate exception types | PASS | PieceTest, BoardTest, MessagesTest and SetupControllerTest. |
| Verify state after failures | PASS | Identity snapshots, active side, check and rights preservation tests. |
| Avoid unnecessary checked exceptions | PASS | Swing tests propagate harness exceptions. Chess domain methods have no unnecessary checked throws. |
| Exception propagation avoids coupling | PASS | External resource exceptions remain configuration errors at Messages. |
| Suitable exception types | PARTIAL | Raw Board bounds exception fits tested contract. Illegal setup state has no explicit guard, CC02. |
| Useful error messages | PARTIAL | Missing king and missing image give useful context. Some input preconditions are implicit. |
| Identify invalid input or operation | PASS | requireStartedGame, Objects.requireNonNull field names, and AttackDetector missing color. |
| Do not swallow exceptions | PASS | No swallowed production exceptions identified. |
| Preserve causes when useful | NOT APPLICABLE | No wrapping catches identified. |
| Types match distinctions callers need | PASS | IllegalStateException for lifecycle misuse, false for illegal candidate. |
| No repeated catch blocks | PASS | No duplicated production catches. |
| Translate external errors where useful | NOT APPLICABLE | Fatal missing resources remain diagnostic errors. No demonstrated recovery need. |
| Do not use exceptions for ordinary flow | PASS | Null for empty squares and canceled promotion is normal. |
| Represent common outcomes naturally | PASS | Enum outcomes, Boolean legal/illegal move. |
| Consider helpful special case representations | PASS | Enum outcomes and explicit no-en-passant sentinel. A general Optional rewrite would add churn. |
| Avoid unnecessary null returns | PASS | Empty squares, canceled choice, no owner of a non-home rank have conventional explicit handling. |
| Avoid unnecessary null arguments | PARTIAL | No-promotion null is isolated by the four-argument tryMove overload. Internal flag-heavy calls are CC05. |
| Validate required dependencies | PARTIAL | Piece, Messages and SetupController validate. Board's internal variant constructor and MovementValidator's public Board precondition are implicit, CC02. |
| Public null contracts clear | PARTIAL | MovementValidator null Board semantics depend on whether coordinate validation exits first. Document rather than invent semantics, CC02. |
| Potential null dereferences handled appropriately | PARTIAL | SetupWindow some callbacks guard boardView, others rely on call ordering, CC11. |
| Avoid unnecessary null checks | PASS | Lookup guards and target checks are purposeful. |
| Evaluate intentional null representations contextually | PASS | Empty square and cancel tests establish deliberate semantics. |
| Error handling does not obscure domain flow | PASS | Standard precondition guards. |
| Readable error handling | PARTIAL | Draw prompt shares error callback, CC03/CC11. |
| Invalid operations preserve invariants | FAIL | CC01/CC02 demonstrate public operations bypassing Game invariants. Normal tryMove rejection is covered. |

### Chapter 9 and CS 380 supplement

| Checklist item | Status | Evidence |
| --- | --- | --- |
| Failing unit test precedes implementation | PARTIAL | Verified replay samples span all authors, but include integration paths. Original Piece and early Black-pawn evidence incomplete, CC12/CC15. |
| Incremental tests only far enough to expose behavior | PARTIAL | Strong small cycles for rook/castling. Draw and GUI batches larger, CC15. |
| Production additions limited to current RED | PARTIAL | Historical small geometry increments support this. First Swing and draw increments span several behaviors. |
| Genuine RED/GREEN in Git | PASS | Replayed archived commits 41e9997, 73168d6 and 7458ee9. 14/14, 6/6 and 6/12 assertion failures. Later passing revisions and current regression evidence. |
| Refactor after passing when useful | PASS | 0b8212a and b93343c are concrete examples. No required artificial REFACTOR commits. |
| Historical proof stronger than labels | PARTIAL | Selected reproductions and diffs verified. 656b239 is a label without a pawn test diff, CC15. |
| Tests receive production-level care | PARTIAL | Strong assertions, but CC13/CC16–CC19 add maintenance cost. |
| Names state scenario and outcome | PARTIAL | Most names explicitly state rejection or result. KnightTurnViewTest scope and CC17 become misleading. |
| Understandable setup | PARTIAL | Sparse diagrams are helpful at call sites, CC16 has implicit prerequisites. |
| Assertions communicate expected results | PARTIAL | Many explicit equality and board assertions. CC18 shows negative-only/diagnostic gaps. |
| Avoid unnecessary test complexity | PARTIAL | Repeated storage/access utilities and EDT atomics, CC13/CC16/CC18. |
| Avoid excessive test duplication | FAIL | CC13 duplicates square snapshots and replay utilities across suites. |
| Helpers clarify behavior | PARTIAL | Named legal setup helps. Collection-level rearrangement CC16 is difficult to maintain. |
| Shared setup keeps scenario visible | PARTIAL | Diagrams expose squares, but state effects are implicit, CC16. |
| Establish initial state | PASS | BoardStub cases, Game sparse positions and parameter inputs. |
| Explicitly invoke action | PASS | Named sequence helpers and tryMove checks. |
| Explicit result assertions | PARTIAL | Isolated examples in CC18. Most assert state and identity. |
| Separate build, operate and check | PARTIAL | Clear in per-piece tests. Long UI tests interleave multiple stages, CC17. |
| Domain-specific helper language | PARTIAL | Algebraic sequences help. CC13 duplicates parsing and CC16 uses parking terminology. |
| Understandable positions | PASS | GameOutcomeBoards diagrams and BVA rows identify pieces and squares. |
| Avoid excessive mental reconstruction | PARTIAL | Long numeric Swing sequences and special rights context, CC16/CC17. |
| Do not hide boundary inputs/expected values | PASS | Explicit per-color and coordinate tables remain independent. |
| Readability over test runtime optimization | PASS | Small deterministic board scans are clear. Remove only useless waiting, CC18. |
| No unnecessary production performance demands | PASS | Full board snapshots intentionally favor clear preservation checks. |
| Explicit independent expected values | PASS | Named mate fixtures and mutation-sensitive geometries. Bundle-driven assertions only check presentation wiring in some GUI tests. |
| Meaningful explicit test numbers | PASS | Analyzer exception narrows to test MagicNumber and rows express chess coordinates. |
| One coherent behavioral concept | PARTIAL | Defense/capture state checks coherent. CC17 contains independent selection/retry/capture/reset portions. |
| Multiple assertions allowed within one concept | PASS | GameEnPassantTest verifies a single state transition with several identity assertions. |
| Avoid unrelated scenarios in one test | PARTIAL | CC17. |
| Avoid unnecessary assertions | PARTIAL | assertDoesNotThrow around a direct message lookup adds little, CC18. |
| Parameterize equivalent cases | PASS | Colors, directions, localization and edge partitions. |
| Failures identify broken behavior | PARTIAL | Snapshot messages often show coordinates. Some Swing assertions and sparse move loops lack move context, CC18. |
| Fast suite | PARTIAL | Domain tests focused. Swing doClick() adds press waits, CC18. |
| Avoid unnecessary delays/external actions | FAIL | Default Swing press delay and PNG artifact filesystem work in assertion paths, CC18. |
| Tests independent of order | PASS | New Game or fresh fixture per scenario. |
| Avoid unintended shared mutable state | PARTIAL | Locale default restored in finally but process-global within one test, CC18. |
| Tests run independently | PASS | Targeted history replays and explicit fixtures support independence. |
| Deterministic outcomes | PASS | Explicit fixtures and loops. No uncontrolled random path identified. |
| No uncontrolled randomness | PASS | No Random/ThreadLocalRandom usage in test suites. |
| Avoid machine configuration dependence | PARTIAL | Absolute demo appearance not asserted. Preview generation requires writable build output, CC18. |
| Local and CI consistency | PASS | Both passed at identical source. Full desktop modals are outside automated coverage. |
| Self-validating pass/fail | PASS | JUnit assertions, exceptions and mutation verification. |
| No console inspection required | PASS | Screenshot artifacts are auxiliary and assertions determine success. |
| Assertions verify correctness meaningfully | PASS | Black/White wins, legal defense, 64-square invariance and preserved rights. |
| Tests written at appropriate time | PARTIAL | Strong sampled cycles, historical exceptions CC15. |
| Evidence of tests before code | PARTIAL | Test-only/stub diffs distinguish paired cycles from mixed initial Swing commit. |
| CS 380 unit isolation | FAIL | Game, controller, evaluator and stub-backed movement tests execute real collaborators, CC12. Exact required scope is unverified. |
| Dependencies appropriately doubled | PARTIAL | Recording views, MoveProbe and lookup stub isolate selected boundaries. Real dependencies still execute, CC12/CC14. |
| Dependency injection enables isolation | PARTIAL | SetupView and MoveProbe injection present. Game and result evaluator construct concrete collaborators, CC12. |
| Identify integration tests honestly | PARTIAL | Several correctly named integration suites exist. GameTest and SetupControllerTest are mixed. Test suffix alone proves nothing. |
| Verify relevant collaborator behavior | PASS | Selection callbacks, move rejection and terminal presentation verified through recording views. |
| Stub controlled returns | PASS | Board lookup, move probe and dialog choices are controlled for specific cases. |
| Verify meaningful interactions | PASS | MoveProbe early stop and selected-state preservation test behavior rather than arbitrary call counts. |
| Verify invalid and boundary cases | PASS | Bounds, geometry, nulls, rights and draw thresholds. |
| Verify side effects and transitions | PASS | Turn, piece identity, terminal lockout and reset. |
| Assertions detect bad implementations | PASS | Mutation gate killed all generated mutants at the audited source. |
| No coverage-only tests | PASS | No evidence of artificial inflation. A few weak assertions merit tightening, CC18. |

### Chapter 10

| Checklist item | Status | Evidence |
| --- | --- | --- |
| Consistent field organization | PASS | Constants precede dependencies and mutable state. |
| Logical field categories | PASS | BoardView groups styles and Swing members. Game groups rule dependencies together. |
| Public/private method order clear | PARTIAL | CC06 and CC19. |
| High-level to detail | PARTIAL | Game sequences high-level actions and details but private helper placement can improve. |
| Private fields unless justified | PASS | Production fields protected by private visibility. |
| Narrowest appropriate method visibility | PARTIAL | Public Board setup leaks through Game. Game's package-private test seam is otherwise reasonable, CC01/CC04. |
| No private details exposed solely for tests | PARTIAL | Package-scope arbitrary-board legality supports position tests and internal rules. Avoid adding public fixture setters, CC16. |
| Protect mutable collections/arrays | PARTIAL | Rights copy uses a separate EnumSet. Board's array is private but mutation reachable through alias, CC01. |
| Public API preserves invariants | FAIL | CC01/CC02. |
| Size evaluated by responsibility | PASS | BoardView's length is largely cohesive render setup. Game risk derives from state/rule coupling. |
| Focused classes | PARTIAL | Game handles multiple changing concerns, CC05. |
| Accurate class names | PARTIAL | KnightTurnViewTest label understates current scope, CC17. |
| Investigate large classes for independent change | PARTIAL | Game's position/history metadata and move transactions can change independently. GUI layout/dialog separation is already intelligible. |
| Avoid unrelated features inside classes | PARTIAL | Game rules and history interactions are relevant, but excess detail is concentrated in one class, CC05. |
| One primary reason to change | PARTIAL | Game as coordinator is legitimate; representation details add reasons to change, CC05/CC08. |
| Separate domain and rendering | PASS | Rules live in domain. Swing forwards handlers and reads piece values. CC01 is an exposure at that boundary. |
| Movement separate from game management | PASS | MovementValidator computes basic legal geometry; Game coordinates full legality. |
| Focused outcome evaluator | PASS | Evaluator classifies and scans. Dependency isolation is separate, CC12. |
| Separate localization | PASS | Bundles and presentation wrappers, no translated strings in domain. |
| Controllers coordinate, rules in domain | PASS | SetupController delegates moves/claims. CC03 is an action-state guard, not chess rule logic. |
| Avoid arbitrary class splitting | PASS | No case for splitting BoardView by line count. |
| Fields support primary purpose | PASS | Board state, controller state and rights state fields relate to their owning responsibilities. |
| Methods use relevant state | PARTIAL | Game callers mix live and hypothetical board state; explicit preconditions help, CC05. |
| Investigate field subsets | PARTIAL | Game move resolution, draw claims, and lifecycle use different state subsets. |
| Extract unrelated responsibilities where beneficial | PARTIAL | Position-key construction is the strongest existing extraction candidate, CC05. |
| Coherent interfaces | PARTIAL | SetupView prompt routing, CC11. |
| Chess rule changes localized | PARTIAL | CC07/CC08 can require parallel edits. |
| Added language avoids domain edits | PASS | Registry plus bundles. Exact roster test changes are test expectations, not domain logic. |
| GUI changes avoid rules | PASS | Normal rendering and labels can change independently. |
| Minimize coupling | PARTIAL | Live Board alias and concrete dependency construction, CC01/CC12. |
| Changes reasonably localized | PARTIAL | Variant knight geometry is shared well. Promotion and castling knowledge remain duplicated. |
| Reduce change coupling through dependency organization | PARTIAL | SetupView and MoveProbe good seams. Evaluator's concrete attack dependency remains. |
| Isolate volatile implementation details | PARTIAL | Board storage private but publicly mutable via Game, CC01. |
| Abstractions justified | PASS | No suspect framework or hierarchy for stable six-piece rules. |
| DI when needed for testability | FAIL | Concrete collaborators prevent truly isolated orchestration paths, CC12. |
| No interfaces for pattern compliance alone | PASS | SetupView exists for production view substitution and tests. |
| Depend on appropriate abstractions | PARTIAL | Avoid a generic interface explosion. Prefer narrow role-based seams for CC01 and CC12. |

## 3. Individual findings

Effort is a rough implementation estimate excluding review and the full quality pipeline. Paths are repository-relative. Recommendations preserve behavior except where a stated defect requires a deliberate contract fix.

| ID and principle | Location and existing code | Why it matters and recommended change | Severity, effort and verification impact |
| --- | --- | --- | --- |
| CC01 · Ch. 6/10 · Encapsulation and invariants | `src/main/java/domain/Game.java:53–55` **return board;**. `src/main/java/domain/Board.java:25–36` **public void setupStartingPosition()** writes occupied starting ranks. `src/main/java/application/SetupController.java:118–120` **view.showGame(game.getBoard(), ...)**. | The public Game board reference allows a caller after e2–e4 to repopulate e2 while leaving e4 occupied. Turn, history, outcome and rights still describe the previous position. Give rendering a read-only board projection, and make the ownership/fixture boundary explicit before restricting public mutation. Keep identity tests accurate and update BVA if the accessor contract changes. | **P0**, 2–4 h. Real state corruption is reachable through public APIs even though the current view does not call setup. Add a regression, verify fixture and reset behavior, and retire the precise EI_EXPOSE_REP suppression only after fixing exposure. Rerun full JaCoCo and PIT. |
| CC02 · Ch. 3/4/7 · Hidden setup and input preconditions | `src/main/java/domain/Board.java:17–18,25–40` **this.knightMovement = knightMovement;**, **return squares[row][col];**. `src/main/java/domain/MovementValidator.java:8–14` **if (!isInBounds(...)) return false;** before Board lookup. | Setup's name sounds like a complete reset but its tested contract is for a fresh Board. Record that precondition, that empty lookup returns null and that invalid indices throw. If setup is narrowed as part of CC01, preserve deliberate fresh initialization. Document the required non-null board without casually altering the early out-of-bounds contract. Validate the internal variant dependency if warranted by actual callers. | **P1**, 20–60 min. Docs-only first step has no mutation effect. Any new validation branch needs dedicated positive/negative coverage. |
| CC03 · Ch. 3/7 · Rejected action produces a misleading prompt | `src/main/java/application/SetupController.java:50–69` **if (game.claimDraw()) ... else if (selectedRow == NO_SELECTION)**. | Direct offerDraw after termination is guarded. Direct claimDraw after termination is rejected by Game but still tells the user to select a piece. Swing currently prevents the normal click. Define a consistent no-op or explicit terminal response, then guard before prompting. | **P1**, 20–40 min. Recording-view test for a terminal direct call, retain ordinary failed/intended claim coverage and kill the guard mutant. |
| CC04 · Ch. 2/3 · Names blur queries and commands | `src/main/java/domain/DrawHistory.java:29–35` **GameOutcome claim()**, **claimWithMove**. `src/main/java/domain/Game.java:65–83,107–108,207–209` **return finishDraw(drawHistory.claim());**, two **isLegalMove** entries. | History computes eligibility without mutation while Game's claim can finish the game. The arbitrary-position overload expressly excludes live special rights and differs from the live query. Rename internal methods to describe eligibility and ordinary-position legality. Keep public Game commands intact. | **P2**, 20–45 min. Update BVA method names and verify no case semantics changed. |
| CC05 · Ch. 3/10 · Coordinate forwarding and mixed abstraction | `src/main/java/domain/Game.java:69–83,131–146,172–204,212–223,235–250` **applyMove(next, move, fromRow, fromCol, toRow, toCol, promotion);**, **boolean enPassant** controls geometry bypass and preview. | Each action composes a correct, ordered transaction, but preview callers must know which state and primitive flags establish legality. Keep Game as coordinator. First name the proposed move and its resolved kind/squares at the private boundary, or extract repetition-state computation if independent changes are needed. Preserve public APIs and make the validated-en-passant precondition explicit. | **P1**, 1–3 h if undertaken. All specials, promotion, history and pin cases must pass. Adding value objects can increase PIT obligations. Defer if no grading requirement presses it. |
| CC06 · Ch. 5/10 · Ordering and initialization | `src/main/java/domain/Game.java:38–50,86–105` **startNewGame();** inside the public constructor and **private boolean finishDraw** between public operations. | Constructor invokes an overridable method before subclasses finish initializing. No production override was found. Use a private initialization helper shared by constructor and public restart if moving these sections. Group public actions and queries before helpers. | **P2**, 20–45 min. Recheck initial setup and restart. No new branch required. |
| CC07 · Ch. 1/3/10 · Duplicated attack and move geometry | `src/main/java/domain/MovementValidator.java:81–105` and `src/main/java/domain/AttackDetector.java:51–84` both compute signed steps and iterate **while (row != toRow \|\| col != toCol)**. | One sliding rule change has two implementations. Extract traversal for already validated straight/diagonal rays. Reuse geometry only where equivalent. Attack pawn occupancy and pinned-piece semantics differ from legal moves. Do not call the complete move validator from attack detection. | **P1**, 45–90 min. Existing rook/bishop/queen, blocker, castling and pinned tests should exercise both paths. Verify all newly generated mutants. |
| CC08 · Ch. 2/3/10 · Replicated rule facts | `src/main/java/domain/{Board,MovementValidator,AttackDetector,Game,GameOutcomeEvaluator,DrawHistory}.java` class headers each define **BOARD_SIZE = 8**. `CastlingRights.java:10–14`, `CastlingRules.java:6–12`, `Game.java:8–10,185–189` repeat home-square facts. `Game.java:16–17` and `src/main/java/ui/SetupWindow.java:105–110` list the same promotion types. | Domain size/bounds and legal castle geometry are facts with multiple owners. Promotion options can drift from the validator. Localize actual shared rules incrementally. Retain explicit independent expected values in tests. Do not share UI styling constants merely because their values match. | **P2**, 1–2 h. Compile and run all move/attack and promotion tests. UI option ordering and focus must remain stable. |
| CC09 · Ch. 2/6 · Rights versus legality and representation | `src/main/java/domain/CastlingRights.java:24–29` **boolean canCastleKingside** only queries saved rights. `src/main/java/domain/DrawHistory.java:12,79–93` **bishopColor** represents square parity. | Readers can mistake saved rights for complete permission. Bishop color may mean piece ownership elsewhere. Consider **hasKingsideRight** and **bishopSquareColor**, including the sentinel name. | **P2**, 15–30 min. Rename BVA references. No new coverage expected. |
| CC10 · Ch. 2/3/4 · Implicit king dispatch | `src/main/java/domain/MovementValidator.java:66–77` **default: // KING. Pawns are validated before this switch.** | A future piece can silently inherit king geometry. Prefer explicit king dispatch or author a short invariant explanation if JVM switch coverage requires preserving current structure. Stable enum does not need polymorphism. | **P2**, 20–45 min. Explicit defensive defaults can introduce unreachable measured branches. Evaluate generated bytecode and gates before accepting the change. |
| CC11 · Ch. 2/7/10 · UI callback contracts | `src/main/java/application/SetupController.java:64–68` **view.showInvalidMove(messages.text("draw.selectPiece"));**. `src/main/java/ui/SetupWindow.java:81–101` guards selection/errors but directly calls **boardView.showCheck(message)** and **boardView.showOutcome(message)**. `BoardView.java:116–118` displays all these messages using error styling. | A normal instruction is routed through an error API. Frame callbacks have inconsistent observable expectations before rendering. Document and consistently enforce the presentation order, and use a neutral status channel for actual prompts if changing UI. | **P2**, 30–60 min. Preserve existing localized error/result precedence. Test recording view and check Swing prompt style separately if it changes. |
| CC12 · Ch. 9/10 and CS 380 · Incomplete strict isolation | `src/main/java/domain/Game.java:18–24` **new MovementValidator()**, **new AttackDetector()**, and other concrete dependencies. `GameOutcomeEvaluator.java:5,18–21` **new AttackDetector()**. `src/main/java/application/SetupController.java:28–39` injects view but uses **new Game(superKnights)** and **new Messages(locale)**. Representative tests `src/test/java/domain/GameTest.java:13–75`, `GameOutcomeEvaluatorTest.java:119–154`, `src/test/java/application/SetupControllerTest.java:52–105`. | Game setup tests execute Board/Piece/history. Controller's recording view controls presentation only. The evaluator's recording MoveProbe does not replace attack classification on no-legal-move paths. Preserve integration evidence, label it honestly and add a narrow package-level attack predicate or Game/model factory only where required. Handwritten doubles suffice when they isolate the actual collaborator. | **P1**, 1–3 h per necessary seam. If the instructor requires full isolated coverage for these classes, move to P0. Exercise real defaults and injected branches to preserve complexity and PIT. |
| CC13 · Ch. 1/9 · Duplicated test support | `src/test/java/domain/{AttackDetectorTest,BishopMovementTest,CastlingRulesTest,GameCastlingTest,GameEnPassantTest,GameMovementTest,GameOutcomeIntegrationTest,GamePromotionTest,KingMovementTest,MovementValidatorIntegrationTest,QueenMovementTest,RookMovementTest}.java` each defines or wraps snapshot logic, e.g. RookMovementTest.java:336–351 **pieces[row][col] = board.getPieceAt(row, col);**. `GameOutcomeBoards.java:103–110` already has a reusable snapshot. Controller snapshot examples `src/test/java/application/{KnightTurnControllerTest,SetupControllerCastlingTest}.java`. Move replay/parsing duplicates also appear at GameOutcomeIntegrationTest.java:236–247, GameCastlingTest.java:262–266 and CastlingViewTest.java:65–74. | Consolidate only identical snapshot and square-specific assertion behavior, retaining tests' distinct changed-square exceptions. Reuse domain move parsing if it increases diagnosis. Avoid a generic fixture framework. | **P2**, 45–90 min for selected extraction. Keep IDs, original test names and independent expectations. Verify all relevant mutants still killed. |
| CC14 · Ch. 4/6/9 and CS 380 · Stub only overrides part of Board | `src/test/java/domain/BoardStub.java:3–25` **extends Board**, own **Piece[][] pieces**, overrides **getPieceAt** and rejects setup. `src/main/java/domain/Board.java:21–22,43–55` inherits policy and preview behavior against different storage. | A preview or copy on this stub operates on the real inherited array, not fixture pieces. Current geometry tests use lookup and some real Piece getters/knight policy, so it is partial isolation. Give the stub a contract comment or fail unsupported inherited behavior explicitly if doing so is safe. A lookup-only role is useful if strict isolation is required. Use a real Board for all preview integration cases. | **P1**, 20–45 min for labeling and guard, longer if changing API boundaries. Recheck all stub fixtures and KnightMovement mutants. |
| CC15 · Ch. 9 · Incomplete original TDD evidence | `src/main/java/domain/Piece.java:5–19` and `src/test/java/domain/PieceTest.java:9–24` current rejection assertions. `docs/bva/Piece.md` records original order. Commit **656b239** titled failing pawn setup contains no new pawn assertion. Initial GUI frame and test introduced together at **32843c5**. | Existing history demonstrates legitimate test-first work but cannot establish those particular initial cycles. Link authentic evidence if found. Preserve the later Piece null-contract test-first evidence 1a9a642→d9a2674 and audited replay results. | **P1 evidence gap**, 15–30 min to annotate. No code or quality-gate changes. Never rewrite the historical record. |
| CC16 · Ch. 2/4/9 · Synthetic position mutation contract | `src/test/java/domain/GameOutcomeBoards.java:20–45,48–74` **int sink = targets.keySet().iterator().next();**, then **move(board, square, sink)**. Used after a real turn by `GameDrawTest.java:78–93` and `GameOutcomeIntegrationTest.java:113–138`. | The diagram is readable but the helper consumes pieces from the existing board, requires available parking/piece inventory, and does not reset active turn or recorded history. Duplicate targets silently overwrite a map entry. Explain the synthetic fixture contract, reject duplicate/out-of-range diagram squares, and keep deliberate history manipulation visible at call sites. Do not add a public Board setter for tests. | **P2**, 30–60 min. Keep exact legal-defense/rights outcomes and the reset fixture. Test helpers are outside production PIT targets. |
| CC17 · Ch. 2/9/10 · Test suite and scenario scope | `src/test/java/ui/KnightTurnViewTest.java:30–100,104–351` **playsCapturesAndResetsThroughRealSquareButtons** covers selection/deselection, invalid retry, capture, check, restart. Same class also tests pawn, queen, rook, bishop, promotion and en passant. | The long smoke path is useful end-to-end evidence, but the class name and bundled independently meaningful stages slow diagnosis. Keep one complete flow. Split or rename targeted cases by feature when touching them and preserve BVA cross-references. | **P2**, 45–90 min. Avoid removing equivalent-looking assertions that kill different mutants. |
| CC18 · Ch. 9 · Fast, repeatable, diagnostic assertions | `src/test/java/ui/{BoardViewTest,CastlingViewTest,KnightTurnViewTest}.java` use **doClick()** rather than explicit zero press duration. BoardViewTest.java:96–115 performs **ImageIO.write(...)**. KnightTurnViewTest.java:66,93 asserts only **assertFalse(...equals(error))** for cleared feedback. `src/test/java/application/MessagesTest.java:41–45,84–93` wraps lookup in **assertDoesNotThrow** and temporarily calls **Locale.setDefault(...)**. | Delays add no event-dispatch coverage. Required screenshot artifacts and behavior assertion need separate intent. Strengthen reset assertions to expected localized prompt, preserve static-locale restoration, and isolate the locale test from future parallel scheduling if enabled. A direct equality assertion already fails on exceptions. | **P2**, 30–75 min. Use doClick(0) on EDT, keep preview production for CI, verify stronger assertions and configured Java test behavior. |
| CC19 · Ch. 2/4/5/9 · Local readability and organization | `src/main/java/domain/PieceType.java:1–2` omits the package/declaration separator used in Color. `src/test/java/domain/CastlingRulesTest.java:211–231,268–293` and `MovementValidatorTest.java:125–151` place helpers between test groups. `src/test/java/ui/DrawViewTest.java:35–102` uses **Fixture f** across multi-step tests. Some scenario comments duplicate assertions, e.g. MessagesTest.java:72–85. | Small speed bumps while reading. Rename f to fixture, group test helpers after cases, add the blank line, retain BVA IDs and non-obvious rationale when trimming comments. | **P2**, 15–40 min. Formatting/names only should have no behavioral impact. |

### Analyzer exception decisions

- **Checkstyle** filters precisely the fully qualified MagicNumber check within the Java test tree, in `config/checkstyle/suppressions.xml:8`. Other rules continue to run. This preserves independent BVA values and is defensible. The global allowed literals in `config/checkstyle/checkstyle.xml:64` are a rule setting. The 120-character limit and four-space indentation remain enforced. Team acceptance is not independently documented.
- **SpotBugs** has two narrowly scoped entries. `config/spotbugs/exclude.xml:4–10` suppresses only EI_EXPOSE_REP on Game.getBoard and its Board field. The documented renderer rationale is accurate, but the issue is real, CC01. Lines 12–17 only suppress ignored return values in two named BoardTest exception lambdas. Their assertions intentionally observe exceptions and the suppression is justified. Neither entry is permission to relax the rules more broadly.

## 4. Prioritized remediation

| Priority | Smallest legitimate work |
| --- | --- |
| P0 | Reproduce and fix CC01 if submission time permits or instructor assessment requires it. Use a read-only presentation seam, preserve tested reset and piece semantics, and provide a small mutation-sensitive regression. Confirm instructor scope for CC12 before treating a blanket lack of isolation as a P0 requirement. |
| P1 | Fix CC03 with an isolated view interaction assertion. Clarify setup and stub contracts CC02/CC14. Label existing integration honestly and add at most one high-value test seam per confirmed isolation requirement. Record authentic historical evidence for CC15. Extract the shared ray only if allocating time for regression and mutation verification. |
| P2 | Small naming, fixture and test-readability improvements when modifying adjacent code. Start with CC04 and removing redundant Swing press delays in CC18. Avoid changing every test at once, and preserve BVA references. |
| P3 | Defer one-interface-per-rule designs, a controller/GUI rewrite, fully generalized test builders, new mocking frameworks solely for aesthetics, and mechanical method-length changes. |

After each behavior change, run the affected targeted tests first and then `bash gradlew clean build pitest` on Java 11. Compare the reports for missed complexity, mutation totals and findings. Preserve explanatory BVA IDs and update references for any renamed methods. Maintain the current Checkstyle/SpotBugs settings.

## 5. File-level summary

All paths below are relative to the repository. IDs point to the confirmed issues above. A dash means no separate confirmed violation in that file. Calling a dependency as part of intended integration does not count as a violation by itself.

| File | Chapters violated | Confirmed issues | Highest severity | Recommended action |
| --- | --- | --- | --- | --- |
| `src/main/java/application/Messages.java` | — | — | — | Retain locale-aware bundle formatting and null checks. |
| `src/main/java/application/SetupController.java` | 2, 3, 7, 9, 10 | CC03, CC11, CC12 | P1 | Guard terminal draw claims. |
| `src/main/java/application/SetupView.java` | — | — | — | Retain optional view and cancel contracts. |
| `src/main/java/domain/AttackDetector.java` | 1, 2, 3, 10 | CC07, CC08 | P1 | Share validated ray traversal. |
| `src/main/java/domain/Board.java` | 2, 3, 4, 6, 7, 10 | CC01, CC02, CC08 | P0 | Protect the rendering boundary. |
| `src/main/java/domain/CastlingRights.java` | 2, 3, 6, 10 | CC08, CC09 | P2 | Localize shared rule facts. |
| `src/main/java/domain/CastlingRules.java` | 2, 3, 9, 10 | CC08, CC12 | P1 | Classify integration and isolate only required paths. |
| `src/main/java/domain/Color.java` | — | — | — | Keep focused enum. |
| `src/main/java/domain/DrawHistory.java` | 2, 3, 6, 10 | CC04, CC08, CC09 | P2 | Clarify internal query names. |
| `src/main/java/domain/Game.java` | 2, 3, 5, 6, 9, 10 | CC01, CC04, CC05, CC06, CC08, CC12 | P0 | Protect the rendering boundary. |
| `src/main/java/domain/GameOutcome.java` | — | — | — | Keep explicit terminal outcomes. |
| `src/main/java/domain/GameOutcomeEvaluator.java` | 2, 3, 9, 10 | CC08, CC12 | P1 | Classify integration and isolate only required paths. |
| `src/main/java/domain/KnightMovement.java` | — | — | — | Keep shared standard/variant jump predicate. |
| `src/main/java/domain/MovementValidator.java` | 1, 2, 3, 4, 7, 10 | CC02, CC07, CC08, CC10 | P1 | Clarify fresh-board and input contracts. |
| `src/main/java/domain/Piece.java` | 9 | CC15 | P1 | Preserve honest history. |
| `src/main/java/domain/PieceType.java` | 2, 4, 5, 9 | CC19 | P2 | Tidy local names and ordering. |
| `src/main/java/ui/BoardView.java` | 2, 7, 10 | CC11 | P2 | Clarify presentation contracts. |
| `src/main/java/ui/Main.java` | — | — | — | Keep launcher focused on the EDT. |
| `src/main/java/ui/SetupWindow.java` | 2, 3, 7, 10 | CC08, CC11 | P2 | Localize shared rule facts. |
| `src/test/java/application/KnightTurnControllerTest.java` | 1, 9 | CC13 | P2 | Reuse identical test helpers. |
| `src/test/java/application/MessagesTest.java` | 2, 4, 5, 9 | CC18, CC19 | P2 | Remove press delays or strengthen UI/locale checks. |
| `src/test/java/application/SetupControllerCastlingTest.java` | 1, 9 | CC13 | P2 | Reuse identical test helpers. |
| `src/test/java/application/SetupControllerOutcomeTest.java` | 9, 10 | CC12 | P1 | Classify integration and isolate only required paths. |
| `src/test/java/application/SetupControllerTest.java` | 9, 10 | CC12 | P1 | Classify integration and isolate only required paths. |
| `src/test/java/domain/AttackDetectorTest.java` | 1, 9 | CC13 | P2 | Reuse identical test helpers. |
| `src/test/java/domain/BishopMovementTest.java` | 1, 9 | CC13 | P2 | Reuse identical test helpers. |
| `src/test/java/domain/BoardStub.java` | 4, 6, 9 | CC14 | P1 | Document lookup-only stub behavior. |
| `src/test/java/domain/BoardTest.java` | — | — | — | Retain intentional bounds and full-layout assertions. |
| `src/test/java/domain/CastlingRightsTest.java` | — | — | — | Retain isolated rights and preview checks. |
| `src/test/java/domain/CastlingRulesTest.java` | 1, 2, 4, 5, 9 | CC13, CC19 | P2 | Reuse identical test helpers. |
| `src/test/java/domain/DrawHistoryTest.java` | — | — | — | Retain real Board tests as mixed-level tests. |
| `src/test/java/domain/GameCastlingTest.java` | 1, 9 | CC13 | P2 | Reuse identical test helpers. |
| `src/test/java/domain/GameDrawTest.java` | 2, 4, 9 | CC16 | P2 | Make sparse fixture assumptions explicit. |
| `src/test/java/domain/GameEnPassantTest.java` | 1, 9 | CC13 | P2 | Reuse identical test helpers. |
| `src/test/java/domain/GameMovementTest.java` | 1, 9 | CC13 | P2 | Reuse identical test helpers. |
| `src/test/java/domain/GameOutcomeBoards.java` | 2, 4, 9 | CC16 | P2 | Make sparse fixture assumptions explicit. |
| `src/test/java/domain/GameOutcomeEvaluatorTest.java` | 9, 10 | CC12 | P1 | Classify integration and isolate only required paths. |
| `src/test/java/domain/GameOutcomeIntegrationTest.java` | 1, 2, 4, 9 | CC13, CC16 | P2 | Reuse identical test helpers. |
| `src/test/java/domain/GameOutcomePositionTest.java` | — | — | — | Retain position integration and named defenses. |
| `src/test/java/domain/GamePromotionTest.java` | 1, 9 | CC13 | P2 | Reuse identical test helpers. |
| `src/test/java/domain/GameTest.java` | 9, 10 | CC12 | P1 | Classify integration and isolate only required paths. |
| `src/test/java/domain/KingMovementTest.java` | 1, 9 | CC13 | P2 | Reuse identical test helpers. |
| `src/test/java/domain/KingSafetyTest.java` | — | — | — | Retain real move/attack integration. |
| `src/test/java/domain/MovementValidatorIntegrationTest.java` | 1, 9 | CC13 | P2 | Reuse identical test helpers. |
| `src/test/java/domain/MovementValidatorTest.java` | 2, 4, 5, 9 | CC19 | P2 | Tidy local names and ordering. |
| `src/test/java/domain/PawnMovementTest.java` | — | — | — | Keep explicit boundaries and stub-backed classification. |
| `src/test/java/domain/PieceTest.java` | 9 | CC15 | P1 | Preserve honest history. |
| `src/test/java/domain/QueenMovementTest.java` | 1, 9 | CC13 | P2 | Reuse identical test helpers. |
| `src/test/java/domain/RookMovementTest.java` | 1, 9 | CC13 | P2 | Reuse identical test helpers. |
| `src/test/java/domain/SuperKnightTest.java` | — | — | — | Keep mode and attack interactions as mixed-level tests. |
| `src/test/java/ui/BoardViewTest.java` | 9 | CC18 | P2 | Remove press delays or strengthen UI/locale checks. |
| `src/test/java/ui/CastlingViewTest.java` | 1, 9 | CC13, CC18 | P2 | Reuse identical test helpers. |
| `src/test/java/ui/DrawViewTest.java` | 2, 4, 5, 9 | CC19 | P2 | Tidy local names and ordering. |
| `src/test/java/ui/GameEndingViewTest.java` | — | — | — | Keep real Swing integration and zero press duration. |
| `src/test/java/ui/KnightTurnViewTest.java` | 2, 9, 10 | CC17, CC18 | P2 | Separate scenario concerns. |
| `src/test/java/ui/SuperKnightViewTest.java` | — | — | — | Keep frame-independent variant-and-reset check. |

## 6. Targeted remediation

The original findings, counts, and checklist describe source at 13da71f. The
following records the subsequent changes and residual risks. Source and tests
are left as working-tree changes. The team can review them before committing.

| ID | Status | Remediation or reason for deferral |
| --- | --- | --- |
| CC01 | Addressed at the public boundary | Board.setupStartingPosition is now package-private, like the other Board mutators. The view retains live read access and identity. GameBoardAccessTest and G64 exercise the reported corruption path. Trusted domain code can still modify Board, so this is package encapsulation rather than an immutable view. |
| CC02 | Addressed | Documented fresh-board setup, zero-based bounds, empty squares, required board input, and move validation scope. Null semantics and exception behavior stay unchanged. |
| CC03 | Addressed | A terminal controller claim returns without prompting. Added the Fool's Mate recording-view regression, C34. |
| CC04 | Addressed | Renamed DrawHistory eligibility queries and Game's arbitrary-position ordinary legality query. Public Game commands and the shared live probe retain their names and behavior. |
| CC05 | Deferred | Transaction ordering is already tested. A new move model or history design is beyond this pass. |
| CC06 | Addressed | Construction uses a private reset implementation also used by New Game. Reset and draw helpers follow the Game API. |
| CC07 | Addressed | The Board ray scan is shared once geometry is established. Movement and attack occupancy, pawn and pin semantics remain separate. |
| CC08 | Partially addressed | Shared the domain board dimension and common castle coordinates. Left Swing board constants and promotion option ordering in place to avoid widening the public API. |
| CC09 | Addressed | Named stored castling rights and bishop square color distinctly. |
| CC10 | Deferred | Existing finite dispatch is tested. No imminent new piece type justifies changing the king default in this pass. |
| CC11 | Deferred | The terminal prompt bug is fixed under CC03. Neutral versus invalid-move styling and top-level callback ordering are separate concerns. |
| CC12 | Partially addressed | The outcome evaluator accepts a package-private check predicate. GE42 controls check and move dependencies with an empty lookup stub, and verifies queried position and color. Existing real-board decision tests remain. The stub still runs Board construction. Game, SetupController after start, and CastlingRules still lack fully isolated orchestration paths. The instructor's required breadth of strict isolation remains the key open question. |
| CC13 | Deferred | Broad snapshot or replay consolidation would add churn across otherwise passing suites. |
| CC14 | Addressed | BoardStub describes lookup-only storage. Copy, setup, and execution fail immediately. Shared rays read fixture squares through the overridden lookup. |
| CC15 | Historical gap retained | Prior test-first evidence and known gaps are unchanged. The new RED results below are from this remediation only. |
| CC16 | Deferred | No fixture-builder rewrite. Real preview tests and deliberate sparse positions remain. |
| CC17 | Deferred | Existing comprehensive Swing scenarios retained. |
| CC18 | Partially addressed | Swing tests now click with zero press delay on the EDT. Preserved screenshot artifacts and existing assertions. Global locale test still restores the prior default. |
| CC19 | Addressed in touched files | Kept helper ordering consistent in castling and movement tests, renamed the draw fixture variable, and separated the PieceType declaration from its package line. |

### Verification evidence

- CC03 RED ran SetupControllerOutcomeTest. One of four tests failed because the recording view received an unexpected draw-selection prompt after checkmate. The Phase 1 targeted GREEN run covered 905 tests successfully.
- CC01 RED was reproduced on an unchanged source archive with the new GameBoardAccessTest using Java 11. The one targeted assertion failed because the public setup method restored a pawn to e2. In Phase 2 the same test passed along with the targeted domain and Swing suites.
- A stricter temporary SpotBugs run without the existing Game getter suppression still reported exactly EI_EXPOSE_REP on that getter. Its Java caller boundary is now read-only. The existing narrow match is retained with an updated rationale. The project added no new suppression.
- Phase 1 Java 11 `bash gradlew clean build pitest` succeeded. JUnit 998 passed, zero failures or skips. JaCoCo covered 364 cyclomatic complexity units with zero missed. PIT killed 477 of 477 generated mutants. Checkstyle and SpotBugs reported zero findings in main and test.
- Final Java 11 `bash gradlew clean build pitest` succeeded on a separate, source-identical copy so the phase-one reports stayed available. JUnit 1,002 passed, zero failures or skips. JaCoCo covered 3,031 instructions, 463 branches and 361 cyclomatic complexity units with zero missed in each counter. PIT generated and killed 466 mutants, with zero survivors or uncovered mutants and 100% test strength. Checkstyle and SpotBugs reported zero findings in main and test. No existing automated test or assertion was removed.

Restricting Board mutation to the domain preserves the existing getter identity. A
separate immutable rendering abstraction and broader injection into Game or
SetupController remain decisions for the team if the instructor requires them.
