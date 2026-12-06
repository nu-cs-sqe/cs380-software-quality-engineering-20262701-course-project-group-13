# Messages Boundary Value Analysis

## Contract

`application.Messages(Locale)` loads a Java ResourceBundle for that locale.
The base bundle is English and unsupported locales fall back to that base,
independently of the machine's default language. `text(String, Object...)`
looks up a key and formats it with the selected locale. Null locale/key/argument
arrays are rejected; unknown keys throw `MissingResourceException`.

`supportedLocales()` reads the supported language tags from the resource
configuration and returns an unmodifiable list. The startup selector uses this
list. A language is added with its bundle and a configuration entry, without
editing Java. The initial languages are English and Spanish.

## Cases

`Yes` means the named test is implemented and passing. `No` means pending or failing.

| ID | Method | State/input | Expected output | Implemented? | Test |
| --- | --- | --- | --- | --- | --- |
| M01 | Constructor, `text` | English, `app.title` | `Chess` | Yes | `readsEnglishText` |
| M02 | Constructor, `text` | Spanish, `app.title` | `Ajedrez` | Yes | `readsSpanishText` |
| M03 | Constructor, `text` | Unsupported German, `app.title` | Base English `Chess` | Yes | `unsupportedLocaleUsesEnglishBase` |
| M04 | `text` | Both languages, `turn` with translated White/Black | Correct localized active-player text for each color | Yes | `formatsTurnText` |
| M05 | Constructor | Null locale | Throws `NullPointerException` | Yes | `rejectsNullLocale` |
| M06 | `text` | Null key | Throws `NullPointerException` | Yes | `rejectsNullKey` |
| M07 | `text` | Unknown key | Throws `MissingResourceException` | Yes | `rejectsMissingKey` |
| M08 | `text` | Null argument array | Throws `NullPointerException` | Yes | `rejectsNullArguments` |
| M09 | `supportedLocales` | Production configuration | English and Spanish, in configured order | Yes | `readsConfiguredLocales` |
| M10 | `supportedLocales` | Attempt to append another locale | Throws `UnsupportedOperationException` | Yes | `configuredLocalesAreReadOnly` |
| M11 | Resource bundles | Compare English and Spanish files directly | Same complete key set, nonblank translations, every key loadable | Yes | `bundlesHaveMatchingKeys` |
| M12 | Constructor, `text` | Test-only French bundle | French title loaded without language-specific Java code; missing keys use base | Yes | `loadsAdditionalBundleWithoutCodeChanges` |
| M13 | `text` | Invalid move in English or Spanish | Localized retry message | Yes | `KnightTurnControllerTest.invalidDestinationKeepsSelection` |
| M14 | `text` | English and Spanish turn check message with either active color | Localized turn text marks the player in check | Yes | `MessagesTest.formatsCheckText` |
| M15 | `text` | English and Spanish promotion title and prompt | Both strings are present and localized | Yes | `MessagesTest.readsPromotionText` |
| M16 | `text` | English and Spanish white win, black win, and stalemate keys | Each terminal result has its localized text | Yes | `MessagesTest.readsOutcomeText` |

Tests are in `src/test/java/application/MessagesTest.java`. The French bundle
is a test fixture, not an advertised third production language.
