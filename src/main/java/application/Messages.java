package application;

import java.text.MessageFormat;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class Messages {
    private final Locale locale;
    private final ResourceBundle bundle;

    public Messages(Locale locale) {
        this.locale = Objects.requireNonNull(locale, "locale");
        bundle = ResourceBundle.getBundle("i18n.messages", locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_DEFAULT));
    }

    public String text(String key, Object... arguments) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(arguments, "arguments");
        return new MessageFormat(bundle.getString(key), locale).format(arguments);
    }

    public static List<Locale> supportedLocales() {
        String languages = ResourceBundle.getBundle("i18n.locales", Locale.ROOT).getString("supported");
        return Arrays.stream(languages.split(","))
                .map(String::trim)
                .map(Locale::forLanguageTag)
                .collect(Collectors.toUnmodifiableList());
    }
}
