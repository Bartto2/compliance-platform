package com.compliance.engine.domain.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Calendario de días hábiles. Si un plazo administrativo acaba en sábado, domingo o festivo,
 * se traslada al siguiente día hábil (art. 30.5 de la Ley 39/2015).
 */
public record WorkingDayCalendar(Set<LocalDate> holidays) {

    public WorkingDayCalendar {
        holidays = holidays == null ? Set.of() : Set.copyOf(holidays);
    }

    public boolean isWorkingDay(LocalDate day) {
        DayOfWeek weekday = day.getDayOfWeek();
        return weekday != DayOfWeek.SATURDAY && weekday != DayOfWeek.SUNDAY && !holidays.contains(day);
    }

    public LocalDate nextWorkingDay(LocalDate day) {
        return Stream.iterate(day, d -> d.plusDays(1))
                .filter(this::isWorkingDay)
                .findFirst()
                .orElseThrow();
    }
}
