package be.warmtewerk.demo.domain;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public record VisitSlot(LocalDate date, LocalTime start, LocalTime end) {

    public String label(String language) {
        Locale locale = "fr".equals(language) ? Locale.FRENCH : Locale.forLanguageTag("nl-BE");
        DateTimeFormatter day = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", locale);
        DateTimeFormatter time = DateTimeFormatter.ofPattern("HH:mm");
        return day.format(date) + ", " + time.format(start) + "–" + time.format(end);
    }
}
