# Weekly planning and progress

Updated December 5, 2026. The earlier rows are a reconstruction from committed
reports and merge history. The dates identify course weeks. Team decisions and
meeting activity should be recorded from meeting notes or the project board.

| Week | Planning and progress evidence |
| --- | --- |
| 3 · Oct 12–18 | Repository setup began. The [earlier weekly report](../weekly-reports.md) records the team's repository and coordination tasks. |
| 4 · Oct 19–25 | Updated the contributor list and committed the first weekly report. The course work at this stage covered team setup. |
| 5 · Oct 26–Nov 1 | Course priorities were recording a plan, starting game setup, and documenting BVA and TDD in review. The repository has no separate progress entry for this week. |
| 6 · Nov 2–8 | Course priorities were game setup and configuring Checkstyle and SpotBugs. The repository has no separate progress entry for this week. |
| 7 · Nov 9–15 | The team added initial game requirements. Course priorities also included test tooling and plans for integration testing and i18n. |
| 8 · Nov 16–22 | Board initialization was the next tracked implementation step. The repository has no separate progress entry for this week. |
| 9 · Nov 23–29 | The board setup landed with the starting-position implementation, tests, and BVA. [PR #7][pr7] |
| 10 · Nov 30–Dec 6 | The team completed the playable board, check and special moves, and the quality gates. The submission branch integrates localized endings, Super Knights, the game-rules reference, and the remaining draw rules. [Game setup][pr8] · [Quality tooling][pr10] · [Lint][pr11] · [Localized GUI][pr14] · [Promotion][pr26] · [En passant][pr27] · [Castling][pr28] · [Super Knights][pr29] · [Game endings][pr30] · [Game rules][pr31] |

## Submission work

| Task | Evidence or completion check |
| --- | --- |
| Demonstrate New Game and Play a Turn | [BoardViewTest](../../src/test/java/ui/BoardViewTest.java) and [KnightTurnViewTest](../../src/test/java/ui/KnightTurnViewTest.java) exercise the real view, controller, and model. |
| Demonstrate language choice and extensibility | English and Spanish are selectable. [MessagesTest](../../src/test/java/application/MessagesTest.java) verifies resource-based extension with a French test bundle. |
| Document features and draw cases | See the [game rules](../requirements/game-rules.md), [BVA](../bva/README.md), and [draw BVA](../bva/DrawRules.md). |
| Record the final build | The consolidated test run passed 997 tests with zero missed cyclomatic complexity. The [delivery CI runs](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/actions/workflows/main.yml?query=branch%3Afeature%2Ffinal-chess-delivery) publish the test, coverage, lint, and mutation reports for the reviewed commit. |
| Smoke-test the desktop app | Tested setup, moves, a repetition claim, and restart in standard and Super Knights modes, in both English and Spanish. |
| Complete team process evidence | Link the project board and the team’s actual planning notes, and make sure the integration and i18n plans are recorded there. |

[pr7]: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/7
[pr8]: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/8
[pr10]: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/10
[pr11]: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/11
[pr14]: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/14
[pr26]: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/26
[pr27]: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/27
[pr28]: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/28
[pr29]: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/29
[pr30]: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/30
[pr31]: https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/31
