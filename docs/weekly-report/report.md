# Planning and progress

## December 5, 2026

Planning recorded by Evan Liang. This is a proposed plan for team review;
unassigned owners and dates still need agreement. It does not reconstruct
planning meetings or weekly reports that were not recorded at the time.

### Current progress

Repository baseline: `main` at `a77f35a`.

| Work | Status | Evidence |
| --- | --- | --- |
| Board lookup, complete starting position, and Board/Piece BVA | Merged | [PR #7](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/7) |
| Reject null piece arguments and name starting rows | Merged | PR #7, commits `1a9a642`, `d9a2674`, and `7e85714` |
| Game initialization, reset, White active, and Game BVA | Merged | [PR #8](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/8) |
| Pull-request reviews and Gradle CI | Used on PRs #7 and #8 | Both PRs received approval; PR #8's Gradle check passed |
| JaCoCo setup | In progress, reported by Evan on December 5 | Another teammate owns this work; name and branch/PR link pending |
| GUI and playable turns | Not implemented in the baseline | The UI entry point is empty; no movement or turn-switching API exists |
| Checkstyle, SpotBugs, and PIT | Not configured in the baseline | No corresponding plugins or configuration in `build.gradle.kts` |

The baseline has some genuine test-first sequences: board bounds, back ranks,
null rejection, and Game initialization. The original pawn tests and production
implementation first appear together in `ed97881`; the preceding commit title
does not demonstrate a failing pawn test. Preserve this distinction and ask the
instructor about any required remediation. Later tests do not establish TDD
for earlier implementation.

### Planned work

These are planning tasks, not claims that implementation is complete. Owners
marked unassigned are not commitments by a specific teammate. Each owner should
add a target date and issue/PR link when taking a task.

| ID | Task | Owner | Status | Done when |
| --- | --- | --- | --- | --- |
| P01 | Maintain this report and record team decisions | Evan | Draft prepared; team review pending | Owners, dates, progress, and evidence are current; proposed decisions are distinguished from agreed decisions |
| P02 | Finish JaCoCo setup | Assigned teammate; name pending | In progress, user-reported | Coverage reports run locally and in CI, exclusions are documented, and uncovered behavior has follow-up tasks |
| P03 | Set team coding standards and configure Checkstyle/SpotBugs | Unassigned | Planned | Configuration is reviewed, current code is cleaned up, and both checks run in CI |
| P04 | Configure PIT and improve mutation tests | Unassigned | Planned | Mutation reports run reproducibly; surviving mutants are investigated and equivalent mutants are documented |
| P05 | Record integration-testing plan on the project board | Unassigned | Proposed plan drafted | Team reviews [integration-testing.md](../plans/integration-testing.md), records it on the board, and assigns scenarios |
| P06 | Record i18n plan on the project board | Unassigned | Proposed plan drafted | Team agrees on languages and ownership, and records [i18n.md](../plans/i18n.md) on the board |
| P07 | Finish the setup GUI | Unassigned | Planned | New Game calls the existing Game model, renders all 64 squares, and shows White to move |
| P08 | Implement one legal turn | Unassigned | Planned | Agreed movement/capture rules are documented; legal moves update the board and active color; illegal moves leave both unchanged |
| P09 | Implement multiple turns and game results | Unassigned | Later phase | Alternating turns, check restrictions, special moves, and required game results are implemented and tested in small increments |
| P10 | Complete game rules and agree on the invented feature | Unassigned | Planned | `docs/requirements/game-rules.md` contains the rules or an agreed reference, and the extra feature has acceptance criteria |
| P11 | Review outstanding instructor feedback | Whole team | Pending | [PR #4](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/pull/4) is reviewed and acted on; all contributors are recorded in README |

### Order and coordination

1. Confirm owners, dates, and the project-board location. Record any existing
   work before creating duplicate tasks.
2. Let the assigned teammate finish JaCoCo. Coordinate changes to
   `build.gradle.kts` with that owner; do not create a second JaCoCo setup.
3. Configure Checkstyle/SpotBugs and bring the existing code into compliance
   before adding more feature code, as requested in Week 6 guidance. Planning
   and review can continue in parallel.
4. Add PIT and investigate coverage/mutation findings. The rubric's targets are
   100% cyclomatic coverage for applicable code and all non-equivalent mutants
   killed. Tool installation or line coverage alone does not establish this.
5. Finish setup GUI, then progress through one turn, multiple turns, one win
   condition, and additional required outcomes. Coordinate class contracts so
   teammates can work independently with suitable stubs/mocks.

The project-board URL, JaCoCo owner's name, and JaCoCo branch/PR are pending.
The two plan files are review drafts; their existence does not mean the team
has discussed or recorded them on the project board yet.

### Development and review process

- Create a feature branch from current `main`, document BVA, and open a draft
  PR before implementation.
- Write tests and minimal stubs, verify meaningful failures, then implement the
  smallest behavior that passes. Keep test-first evidence in commit history.
- Agree on collaborator signatures and behavior before mocking/stubbing them.
  Use real collaborators for integration tests.
- Bring `main` into feature branches frequently and coordinate shared build
  configuration changes.
- Review BVA, test assertions, commit history, design responsibilities, and CI.
  Under Week 5 guidance, do not approve work lacking the required TDD evidence;
  address the gap with its author and the instructor when needed.
- Mark completed PRs ready, obtain a teammate review, and preserve relevant
  development history when merging.

### Progress evaluation and next update

This entry records the baseline and a proposed catch-up plan. It does not mark
the planned tasks complete. At the next team check-in, record what changed,
what remains, blockers, and issue/PR evidence. Set that check-in date together.
Record future planning before work and progress after work, rather than
backdating entries.

### Guidance used

- [Week 5](https://canvas.northwestern.edu/courses/258102/assignments/1809931): planning, BVA/TDD review, and implementation phases.
- [Week 6](https://canvas.northwestern.edu/courses/258102/assignments/1809932): Checkstyle, SpotBugs, and code cleanup.
- [Week 7](https://canvas.northwestern.edu/courses/258102/assignments/1809933): JaCoCo, PIT, integration-testing plan, and i18n plan.

Earlier report content remains in [the legacy report](../weekly-reports.md).
No historical placeholders have been converted into claims of completed work.
