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

SpotBugs still reports `EI_EXPOSE_REP` on `Game.getBoard()` because the
returned board is live. Board setup and execution methods are package-private,
so outside the domain public clients can inspect pieces without changing the
position. G03 and G04 specify identity across calls and resets. G64 verifies
that application callers cannot reset the starting pieces during play. The
suppression remains scoped to this getter and field. Code in the domain
package must still use Game for live state transitions.

The two `RV_RETURN_VALUE_IGNORED_NO_SIDE_EFFECT` findings are false positives
in the out-of-bounds assertion lambdas in `BoardTest`. Each call deliberately
checks for an exception, so its return value is irrelevant. The filter is
limited to that warning in those two lambdas.
