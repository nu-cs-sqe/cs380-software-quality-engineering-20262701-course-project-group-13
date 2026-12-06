package application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * BVA for Messages(Locale), text(key, arguments), and supportedLocales().
 * Every M case below is executable; valid locale domains and null/missing-key boundaries are covered.
 */
class MessagesTest {
    @ParameterizedTest
    @CsvSource({"en, Super Knights (2 × 1 and 3 × 2 jumps)", "es, Supercaballos (saltos de 2 × 1 y 3 × 2)"})
    void readsSuperKnightsOption(String language, String expected) {
        assertEquals(expected, new Messages(Locale.forLanguageTag(language)).text("welcome.superKnights"));
    }

    @ParameterizedTest
    @CsvSource({
        "en, game.result.whiteWins, White wins by checkmate.",
        "en, game.result.blackWins, Black wins by checkmate.",
        "en, game.result.stalemate, Draw by stalemate.",
        "es, game.result.whiteWins, Ganan las blancas por jaque mate.",
        "es, game.result.blackWins, Ganan las negras por jaque mate.",
        "es, game.result.stalemate, Tablas por ahogado."
    })
    void readsOutcomeText(String language, String key, String expected) {
        Messages messages = new Messages(Locale.forLanguageTag(language));
        String text = assertDoesNotThrow(() -> messages.text(key));

        assertEquals(expected, text);
    }

    @ParameterizedTest
    @CsvSource({
        "en, Pawn promotion, Choose a piece for your pawn.",
        "es, Promoción de peón, Elige una pieza para tu peón."
    })
    void readsPromotionText(String language, String title, String prompt) {
        Messages messages = new Messages(Locale.forLanguageTag(language));

        assertEquals(title, messages.text("promotion.title"));
        assertEquals(prompt, messages.text("promotion.prompt"));
    }

    @ParameterizedTest
    @CsvSource({
        "en, white, White to move (in check)", "en, black, Black to move (in check)",
        "es, white, Juegan las blancas (en jaque)", "es, black, Juegan las negras (en jaque)"
    })
    void formatsCheckText(String tag, String color, String expected) {
        Messages messages = new Messages(Locale.forLanguageTag(tag));

        assertEquals(expected, messages.text("turn.check", messages.text("color." + color)));
    }

    @Test
    void readsEnglishText() {
        // M01: English + app.title -> Chess.
        assertEquals("Chess", new Messages(Locale.ENGLISH).text("app.title"));
    }

    @Test
    void readsSpanishText() {
        // M02: Spanish + app.title -> Ajedrez.
        assertEquals("Ajedrez", new Messages(Locale.forLanguageTag("es")).text("app.title"));
    }

    @Test
    void unsupportedLocaleUsesEnglishBase() {
        // M03: unsupported locale -> English base, regardless of the machine's default locale.
        Locale previous = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("es"));
            assertEquals("Chess", new Messages(Locale.GERMAN).text("app.title"));
        } finally {
            Locale.setDefault(previous);
        }
    }

    @ParameterizedTest
    @CsvSource({
        "en, white, White to move",
        "en, black, Black to move",
        "es, white, Juegan las blancas",
        "es, black, Juegan las negras"
    })
    void formatsTurnText(String language, String color, String expected) {
        // M04: each language/color combination -> localized parameterized turn text.
        Messages messages = new Messages(Locale.forLanguageTag(language));

        assertEquals(expected, messages.text("turn", messages.text("color." + color)));
    }

    @Test
    void rejectsNullLocale() {
        // M05: null locale -> NullPointerException.
        assertThrows(NullPointerException.class, () -> new Messages(null));
    }

    @Test
    void rejectsNullKey() {
        // M06: null key -> NullPointerException.
        Messages messages = new Messages(Locale.ENGLISH);

        assertThrows(NullPointerException.class, () -> messages.text(null));
    }

    @Test
    void rejectsMissingKey() {
        // M07: unknown key -> MissingResourceException.
        Messages messages = new Messages(Locale.ENGLISH);

        assertThrows(MissingResourceException.class, () -> messages.text("missing.key"));
    }

    @Test
    void rejectsNullArguments() {
        // M08: null argument array -> NullPointerException.
        Messages messages = new Messages(Locale.ENGLISH);

        assertThrows(NullPointerException.class, () -> messages.text("turn", (Object[]) null));
    }

    @Test
    void readsConfiguredLocales() {
        // M09: production configuration -> English then Spanish, with no language-specific Java list.
        assertEquals(List.of(Locale.ENGLISH, Locale.forLanguageTag("es")), Messages.supportedLocales());
    }

    @Test
    void configuredLocalesAreReadOnly() {
        // M10: append to returned locale list -> UnsupportedOperationException.
        List<Locale> locales = Messages.supportedLocales();

        assertThrows(UnsupportedOperationException.class, () -> locales.add(Locale.GERMAN));
    }

    @Test
    void bundlesHaveMatchingKeys() throws Exception {
        // M11: compare actual files, not ResourceBundle's inherited keys, to detect missing translations.
        Properties english = loadProperties("/i18n/messages.properties");
        Properties spanish = loadProperties("/i18n/messages_es.properties");
        assertFalse(english.isEmpty());
        assertEquals(english.keySet(), spanish.keySet());
        for (String key : english.stringPropertyNames()) {
            assertFalse(english.getProperty(key).isBlank(), key);
            assertFalse(spanish.getProperty(key).isBlank(), key);
            assertNotNull(new Messages(Locale.ENGLISH).text(key));
            assertNotNull(new Messages(Locale.forLanguageTag("es")).text(key));
        }
    }

    @Test
    void loadsAdditionalBundleWithoutCodeChanges() {
        // M12: test-only French bundle -> French title; absent keys fall back to the English base.
        Messages messages = new Messages(Locale.FRENCH);

        assertEquals("Échecs", messages.text("app.title"));
        assertEquals("White", messages.text("color.white"));
    }

    private static Properties loadProperties(String name) throws Exception {
        Properties properties = new Properties();
        try (InputStream stream = MessagesTest.class.getResourceAsStream(name)) {
            assertNotNull(stream, name);
            try (InputStreamReader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                properties.load(reader);
            }
        }
        return properties;
    }
}
