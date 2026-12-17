package com.compliance.engine.domain.model;

import com.compliance.common.domain.DomainException;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.stream.Stream;

/** Intervalo cerrado [from, to] sobre el que se calculan las obligaciones. */
public record DateRange(LocalDate from, LocalDate to) {

    public DateRange {
        if (from == null || to == null || to.isBefore(from)) {
            throw new DomainException("INVALID_RANGE", "Rango de fechas no válido");
        }
    }

    public boolean contains(LocalDate day) {
        return !day.isBefore(from) && !day.isAfter(to);
    }

    /** Meses que toca el rango, en orden. */
    public Stream<YearMonth> months() {
        YearMonth last = YearMonth.from(to);
        return Stream.iterate(YearMonth.from(from), month -> !month.isAfter(last), month -> month.plusMonths(1));
    }
}
