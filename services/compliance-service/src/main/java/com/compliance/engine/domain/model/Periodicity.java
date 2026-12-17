package com.compliance.engine.domain.model;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.function.Function;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Tipos de periodicidad. Cada uno se define con dos lambdas:
 * en qué meses vence y cómo se llama el periodo que se declara.
 * Para añadir un tipo nuevo basta con una constante más; el resto del motor no cambia.
 */
public enum Periodicity {

    /** Vence cada mes y declara el mes anterior (p. ej. seguros sociales). */
    MONTHLY(schedule -> IntStream.rangeClosed(1, 12).boxed().toList(),
            due -> due.minusMonths(1).toString()),

    /** Vence en abril, julio, octubre y enero, y declara el trimestre anterior (303, 130, 111…). */
    QUARTERLY(schedule -> schedule.dueMonths().isEmpty() ? List.of(1, 4, 7, 10) : schedule.dueMonths(),
            due -> {
                YearMonth declared = due.minusMonths(1);
                return declared.getYear() + "-Q" + ((declared.getMonthValue() - 1) / 3 + 1);
            }),

    /** Vence en los meses indicados en el calendario (390 en enero, 200 en julio, 202 en abril/octubre/diciembre). */
    YEARLY(Schedule::dueMonths, YearMonth::toString),

    /** Se hace una vez (p. ej. licencia de actividad). No genera fechas por sí sola. */
    ONE_OFF(null, null),

    /** Obligación permanente sin plazo: APPCC, registro de jornada, RGPD… */
    CONTINUOUS(null, null),

    /** Vence cuando caduca un documento (autorización sanitaria, seguro RC, certificado digital). */
    ON_EXPIRY(null, null);

    private final Function<Schedule, List<Integer>> dueMonths;
    private final Function<YearMonth, String> periodKey;

    Periodicity(Function<Schedule, List<Integer>> dueMonths, Function<YearMonth, String> periodKey) {
        this.dueMonths = dueMonths;
        this.periodKey = periodKey;
    }

    public boolean isDated() {
        return dueMonths != null;
    }

    /**
     * Presentaciones cuyo plazo vence dentro del rango. Las periodicidades sin fecha devuelven una
     * única presentación "en curso".
     */
    public Stream<Occurrence> occurrences(Schedule schedule, DateRange range) {
        if (!isDated()) {
            return Stream.of(Occurrence.ongoing());
        }
        List<Integer> months = dueMonths.apply(schedule);
        return range.months()
                .filter(month -> months.contains(month.getMonthValue()))
                .map(month -> occurrenceIn(month, schedule))
                .filter(occurrence -> range.contains(occurrence.dueDate()));
    }

    private Occurrence occurrenceIn(YearMonth month, Schedule schedule) {
        int lastDay = Math.min(schedule.lastDayFor(month.getMonthValue()), month.lengthOfMonth());
        LocalDate from = month.atDay(Math.min(schedule.fromDay(), lastDay));
        return new Occurrence(periodKey.apply(month), from, month.atDay(lastDay));
    }
}
