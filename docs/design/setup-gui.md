# Setup GUI

## Scope

Select English or Spanish before starting. Display the standard 8x8 board with
Black at the top, White at the bottom, rank/file labels, and the active player.
New Game resets the existing Game model and redraws the new starting position.
This increment does not add piece movement or game results.

## Responsibilities

- `domain.Game`, `Board`, and `Piece` retain the existing game state and setup rules.
- `application.SetupController` owns Game, handles start/reset, and presents model state.
- `application.SetupView` is the view callback implemented by the Swing window.
- `application.Messages` reads localized resources and formats UI text.
- `ui.SetupWindow` handles the language screen and window layout.
- `ui.BoardView` renders the board and localized controls/accessibility text.
- `ui.Main` launches Swing on the event-dispatch thread.

The class Swing example informs rendering and provides piece images; its model
is not copied over the tested project model. Views must not change the board
directly. The existing live-board API remains unchanged for this increment.

## Verification and course rules

Document BVA before controller/localization implementation. Commit meaningful
failing tests and implementation separately. Keep Checkstyle, SpotBugs, zero
missed cyclomatic complexity, and 100% mutation coverage for applicable code.
Extend PIT to the application package and keep controller tests in scope.
Only the concrete Swing View classes, their nested classes, and Main are
excluded from JaCoCo under the rubric; they remain checked by static analysis.

Controller/model integration tests verify all starting squares and reset.
They cover one main feature. Later move/capture integration remains separate.
Offscreen Swing checks and an actual desktop smoke check verify rendering,
language selection, and the New Game button; record the actual results.

Localized text lives in ResourceBundles. Adding a language requires a bundle
and a supported-locale configuration entry, not Java edits. Future gameplay
messages must follow the same approach. Plans still need team/project-board
coordination; this document does not claim a discussion occurred.
