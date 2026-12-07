# Main boundary value analysis

`ui.Main.main(String[])` schedules creation and display of the Swing setup
window on the event-dispatch thread. The launcher does not parse arguments.
Run manual verification in a desktop session.

| ID | Method | State/input | Expected result | Implementation and verification status |
| --- | --- | --- | --- | --- |
| MAIN01 | `main(String[])` | Desktop available, start with no arguments using `bash gradlew run` | The setup window opens and offers the configured startup languages. | Implemented. [Weekly report](../weekly-report/report.md#submission-work) records a desktop setup smoke test. No automated launcher test. |
| MAIN02 | `main(String[])` | Desktop available, start with an unused argument using `bash gradlew run --args=unused` | The argument is ignored and the same setup window opens. | Implemented by inspection. Manual and automated verification pending. |

[BoardViewTest](../../src/test/java/ui/BoardViewTest.java) tests the board
panel after startup, without invoking this launcher.
