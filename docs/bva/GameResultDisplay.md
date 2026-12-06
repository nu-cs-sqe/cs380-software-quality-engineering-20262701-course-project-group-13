# Game Result Display Boundary Value Analysis

The result display uses the outcome reported by the game model and the
language selected at setup. The final position remains visible. New Game
clears the result and restores the normal White-to-move display. See
[GameOutcome.md](GameOutcome.md) for move legality and terminal-state cases.

| ID | State or input | Expected result | Implemented? |
| --- | --- | --- | --- |
| GR01 | An ordinary turn or a turn in check, with at least one legal move | Show the localized turn or check indicator. There is no game result | No |
| GR02 | White delivers checkmate, in English or Spanish | Show the final board and the localized White wins message | No |
| GR03 | Black delivers checkmate, in English or Spanish | Show the final board and the localized Black wins message | No |
| GR04 | The last move causes stalemate, in English or Spanish | Show the final board and the localized stalemate draw message | No |
| GR05 | A square is clicked after checkmate or stalemate | The final position and result remain visible | No |
| GR06 | New Game is clicked after checkmate or stalemate | Show a fresh board, clear the result, and display White to move in the current language | No |

Exercise these cases through the setup controller and board view. Use the
existing `game.result.*` translations and the model's outcome for the result
message.
