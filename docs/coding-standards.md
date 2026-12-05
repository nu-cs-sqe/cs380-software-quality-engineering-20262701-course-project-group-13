# Proposed Java coding standards

Checkstyle applies these rules to production and test sources.

- Use UpperCamelCase for types, lowerCamelCase for methods, fields, parameters,
  and local variables, and UPPER_SNAKE_CASE for constants. Checkstyle’s default
  package pattern requires a lowercase first segment and permits mixed case
  in later segments.
- Indent blocks with four spaces, avoid tabs, and end files with a newline.
- Limit lines to 120 characters. Checkstyle's default exceptions cover package
  and import declarations.
- Use braces for control-flow bodies checked by `NeedBraces`. Place opening
  braces on the declaration or control statement line and align closing braces
  with the corresponding block.
- Use spaces around operators and braces and after separators where required.
  Keep one statement per line.
- Use explicit imports and remove unused or redundant imports.
- Use named constants for unexplained numerical literals in production code.
  The configured `MagicNumber` rule permits `-1`, `0`, `1`, and `2`.

For team review, the Checkstyle suppression permits explicit numerical inputs
and expected values for boundary value analysis (BVA). Coordinates such as
`7` and `8` are visible in the tests and remain independent of the production
board size. The suppression applies only to `MagicNumber` under
`src/test/java/`.

## SpotBugs

SpotBugs analyzes compiled Java bytecode for potential defects. For each
finding, read the report explanation and trace the relevant code and callers
against the documented contract. Fix behavior-preserving issues directly and
handle confirmed behavioral bugs in a separate test-first change. Bring API or
ownership changes to the team. If a finding reflects intentional behavior,
record the rationale and scope any suppression to the specific finding.

The `EI_EXPOSE_REP` finding on `Game.getBoard()` identifies a real ownership
concern. Callers can invoke `Board.setupStartingPosition()` on the live board.
The rendering design uses that board, and BVA cases G03 and G04 assert that
its identity persists until a new game starts. A defensive copy per call
would break G03 and could leave a renderer holding a stale position. A
read-only live view could let rendering observe updates while keeping gameplay
mutations within the domain. An immutable snapshot would require explicit
refreshes. Either option would require a separate API decision. The current
finding is excluded only for this getter and field.

The two `RV_RETURN_VALUE_IGNORED_NO_SIDE_EFFECT` findings are false positives
in the out-of-bounds assertion lambdas in `BoardTest`. Each call deliberately
checks for an exception, so its return value is irrelevant. The filter is
limited to that warning in those two lambdas.
