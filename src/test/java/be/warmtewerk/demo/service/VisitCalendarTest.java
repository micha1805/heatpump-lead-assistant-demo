package be.warmtewerk.demo.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

import be.warmtewerk.demo.domain.VisitSlot;

class VisitCalendarTest {

    private static final ZoneId BRUSSELS = ZoneId.of("Europe/Brussels");

    @Test
    void skipsWeekendAndBooksTwoSlotsPerWeekday() {
        Clock saturday = Clock.fixed(Instant.parse("2026-11-28T14:00:00Z"), BRUSSELS);
        VisitCalendar calendar = new VisitCalendar(saturday);

        VisitSlot first = calendar.bookNext();
        VisitSlot second = calendar.bookNext();
        VisitSlot third = calendar.bookNext();

        assertThat(first.date()).isEqualTo(LocalDate.of(2026, 11, 30));
        assertThat(first.start()).isEqualTo(LocalTime.of(9, 30));
        assertThat(first.end()).isEqualTo(LocalTime.of(11, 0));
        assertThat(first.label("nl")).contains("maandag").contains("09:30");
        assertThat(first.label("fr")).contains("lundi");

        assertThat(second.date()).isEqualTo(LocalDate.of(2026, 11, 30));
        assertThat(second.start()).isEqualTo(LocalTime.of(14, 0));

        assertThat(third.date()).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(third.start()).isEqualTo(LocalTime.of(9, 30));
    }

    @Test
    void fridayBooksMonday() {
        Clock friday = Clock.fixed(Instant.parse("2026-11-27T17:00:00Z"), BRUSSELS);
        VisitSlot slot = new VisitCalendar(friday).bookNext();
        assertThat(slot.date()).isEqualTo(LocalDate.of(2026, 11, 30));
    }
}
