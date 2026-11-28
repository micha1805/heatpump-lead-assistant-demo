package be.warmtewerk.demo.web;

import java.time.Clock;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.springframework.stereotype.Component;

@Component
public class TimeFormat {

    private final Clock clock;

    public TimeFormat(Clock clock) {
        this.clock = clock;
    }

    public String format(Instant instant, Locale locale) {
        Locale use = locale != null && "fr".equals(locale.getLanguage())
                ? Locale.FRENCH
                : Locale.forLanguageTag("nl-BE");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMM yyyy HH:mm", use);
        return formatter.format(instant.atZone(clock.getZone()));
    }
}
