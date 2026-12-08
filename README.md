# Chess
![Gradle Build](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-13/actions/workflows/main.yml/badge.svg)

## Contributors
- Pranav Kota
- Evan Liang
- Rohan Sekhar

## Team collaboration

We worked together in person during the project. In those sessions, we reviewed
some changes together and shared feedback verbally. Some review discussions
therefore happened outside GitHub.

## Dependencies
- JDK 11
- JUnit 5.10.0
- Gradle 8.10
- JaCoCo 0.8.12
- PIT 1.15.0
- Checkstyle 10.17.0
- SpotBugs 4.8.6 (Gradle plugin 6.0.26)

## Play

```bash
bash gradlew run
```

Choose English or Spanish, optionally enable Super Knights, and start a game.
See the [game rules](docs/requirements/game-rules.md) for the variant, special
moves, and draw controls.

## Project evidence

- [Weekly planning and progress](docs/weekly-report/report.md)
- [Boundary value analysis](docs/bva/README.md)

## Testing

### Automated Tests

Run all automated tests:

```bash
bash gradlew test
```

### Code Coverage

Generate the JaCoCo coverage report:

```bash
bash gradlew test jacocoTestReport
```

The HTML report is available at:

`build/reports/jacoco/test/html/index.html`

The project requires zero missed cyclomatic complexity
for all non-exempt production classes.

### Mutation Testing

Run PIT mutation testing:

```bash
bash gradlew pitest
```

The HTML report is available at:

`build/reports/pitest/index.html`

The project targets 100% mutation coverage, excluding
documented equivalent mutants.

### Static Analysis

Checkstyle checks Java source conventions and SpotBugs analyzes compiled
bytecode for potential defects.

```bash
bash gradlew checkstyleMain checkstyleTest
bash gradlew spotbugsMain spotbugsTest
```

Checkstyle writes HTML and XML reports to `build/reports/checkstyle/`.
SpotBugs writes HTML reports to `build/reports/spotbugs/`.
See the [proposed coding standards](docs/coding-standards.md) for the rules
and guidance on reviewing findings.

### Full Quality Verification

```bash
bash gradlew clean build pitest
```

## Continuous Integration

GitHub Actions runs automated tests, cyclomatic coverage
verification, Checkstyle, SpotBugs, and mutation testing on pull requests
and pushes to main.

JUnit, JaCoCo, PIT, Checkstyle, and SpotBugs reports are uploaded as
GitHub Actions artifacts.

## Quality Baseline

Recorded December 5, 2026:

- Instruction coverage: 100%
- Branch coverage: 100%
- Cyclomatic coverage: 100% (0 missed complexity)
- Mutation coverage: 100% (9/9 mutants killed)
- Test strength: 100%

## Exceptions

### Code Coverage

The coverage gate excludes the `BoardView`, `SetupWindow`, and `Main`
classes and their nested classes. Domain and application code remains in scope.

### Mutation Testing

PIT targets the domain and application packages. The initial baseline found
no equivalent mutants.

### Checkstyle

The proposed `MagicNumber` exception applies only under `src/test/java/`.
Explicit numerical BVA inputs and expected values keep tests independent of
production constants.

### SpotBugs

The filter covers the live board getter used for public inspection and two
bounds-exception assertions that intentionally ignore return values. Board
mutation is restricted to the domain package.
[Finding rationale and scope](docs/coding-standards.md#spotbugs)
