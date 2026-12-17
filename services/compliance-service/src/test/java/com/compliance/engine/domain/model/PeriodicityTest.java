package com.compliance.engine.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class PeriodicityTest {

    /** Calendario real del modelo 303: del 1 al 20, salvo enero (hasta el 30). */
    private static final Schedule VAT = new Schedule(List.of(), 1, 20, Map.of(1, 30));
    private static final DateRange YEAR_2027 = new DateRange(LocalDate.of(2027, 1, 1), LocalDate.of(2027, 12, 31));

    @Test
    void quarterlyDeclaresPreviousQuarter() {
        var occurrences = Periodicity.QUARTERLY.occurrences(VAT, YEAR_2027).toList();

        assertThat(occurrences).extracting(Occurrence::periodKey)
                .containsExactly("2026-Q4", "2027-Q1", "2027-Q2", "2027-Q3");
        assertThat(occurrences.getFirst().dueDate()).isEqualTo(LocalDate.of(2027, 1, 30));
        assertThat(occurrences.get(1).dueDate()).isEqualTo(LocalDate.of(2027, 4, 20));
    }

    @Test
    void monthlyClampsToShortMonths() {
        var social = new Schedule(List.of(), 1, 31, Map.of());
        var february = new DateRange(LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 28));

        var occurrence = Periodicity.MONTHLY.occurrences(social, february).findFirst().orElseThrow();

        assertThat(occurrence.periodKey()).isEqualTo("2027-01");
        assertThat(occurrence.dueDate()).isEqualTo(LocalDate.of(2027, 2, 28));
    }

    @Test
    void continuousObligationsHaveNoDates() {
        var occurrence = Periodicity.CONTINUOUS.occurrences(Schedule.NONE, YEAR_2027).findFirst().orElseThrow();
        assertThat(occurrence.isDated()).isFalse();
    }

    @Test
    void weekendDueDateMovesToNextWorkingDay() {
        var calendar = new WorkingDayCalendar(java.util.Set.of());
        // 30 de enero de 2027 cae en sábado: el plazo pasa al lunes 1 de febrero.
        assertThat(calendar.nextWorkingDay(LocalDate.of(2027, 1, 30))).isEqualTo(LocalDate.of(2027, 2, 1));
    }
}
