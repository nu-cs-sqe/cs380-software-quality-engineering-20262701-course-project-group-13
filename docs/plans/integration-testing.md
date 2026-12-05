# Integration-testing plan

Prepared December 5, 2026. Proposed for team review; owner, dates, and
project-board link are pending. After discussion, record the agreed plan and
scenario ownership on the project board as required by Week 7 guidance.

## Scope and existing evidence

Test real collaborating classes, with observable results at their public APIs.
Do not mock the collaboration that the integration test is meant to exercise.
Unit tests may use mocks/stubs to isolate behavior where appropriate.

`GameTest` already exercises `Game` with a real `Board` and real `Piece`
objects: initialization, replacement of the board, representative starting
squares, and White active after reset. `BoardTest` verifies all 64 starting
squares. These tests cover part of new-game initialization, not two completed
main features or GUI integration.

## Proposed scenarios

| ID | Main feature | Collaborators | Scenario and expected result | State |
| --- | --- | --- | --- | --- |
| IT01 | Start a new game | Game, Board, Piece | Construct/reset a Game; obtain an initialized board and White active. Reset produces a different board. | Existing GameTest evidence; retain and map cases |
| IT02 | Start a new game | Controller, Game, view boundary | New Game triggers model reset, presents the new board, and updates the turn indicator from model state. | Planned; GUI/controller not implemented |
| IT03 | Play a turn | Game, Board, movement/capture logic | A legal move updates source/destination and switches the active color once. A legal capture removes the opponent's piece. | Planned; public contracts and movement rules must be agreed first |
| IT04 | Play a turn | Same as IT03 | An illegal move or attempt to move an opponent's piece leaves both board contents and active color unchanged. | Planned |
| IT05 | Multiple turns/reset | Game, Board, movement logic | A legal White turn followed by a legal Black turn preserves the resulting position and returns the turn to White; resetting then restores the start state. | Planned; requires movement and turn switching |

IT01 and IT02 belong to one main feature. IT03/IT04 target a second main
feature. Do not count two tests of initialization as two distinct features.
Reach capture/reset-after-play positions through agreed domain APIs and legal
move sequences; do not expose arbitrary state setters solely for tests.

## Execution and acceptance

- Use JUnit and the existing Gradle test workflow for domain integration tests.
  Keep them deterministic and runnable in headless CI.
- When adding GUI integration checks, decide separately how to verify real
  rendering. A mocked view can test controller calls but does not prove the
  Swing screen rendered correctly. Record any manual GUI check honestly.
- Tie each implemented scenario to requirements, a named test, and its PR.
  Maintain BVA for affected public methods. Review failed assertions before
  implementation so the history demonstrates the intended behavior change.
- The feature owner adds tests with the feature; another teammate reviews the
  scenario, assertions, and CI result. Specific owners remain unassigned.
- Completion means at least two main features have implemented integration
  scenarios with passing automated checks. Update this plan with the evidence;
  drafting the plan alone does not complete integration testing.
