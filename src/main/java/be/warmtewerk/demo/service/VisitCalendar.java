package be.warmtewerk.demo.service;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import be.warmtewerk.demo.domain.VisitSlot;

/**
 * Fake installer diary: weekdays, two slots a day. Nothing is written to a
 * real calendar.
 */
@Component
public class VisitCalendar {

    private static final LocalTime MORNING_START = LocalTime.of(9, 30);
    private static final LocalTime MORNING_END = LocalTime.of(11, 0);
    private static final LocalTime AFTERNOON_START = LocalTime.of(14, 0);
    private static final LocalTime AFTERNOON_END = LocalTime.of(15, 30);

    private final Clock clock;
    private final Set<VisitSlot> booked = ConcurrentHashMap.newKeySet();

    public VisitCalendar(Clock clock) {
        this.clock = clock;
    }

    public synchronized VisitSlot bookNext() {
        LocalDate date = LocalDate.now(clock).plusDays(1);
        while (true) {
            DayOfWeek day = date.getDayOfWeek();
            if (day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY) {
                VisitSlot morning = new VisitSlot(date, MORNING_START, MORNING_END);
                if (booked.add(morning)) {
                    return morning;
                }
                VisitSlot afternoon = new VisitSlot(date, AFTERNOON_START, AFTERNOON_END);
                if (booked.add(afternoon)) {
                    return afternoon;
                }
            }
            date = date.plusDays(1);
        }
    }
}
