package com.compliance.engine.domain.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Regla tal y como está vigente entre {@code validFrom} (incluido) y {@code validTo} (excluido; null = sin fin).
 * Un cambio normativo no edita la versión: cierra esta y abre otra, así el histórico sigue siendo correcto.
 */
public record RuleVersion(
        Long id,
        Rule rule,
        LocalDate validFrom,
        LocalDate validTo,
        Periodicity periodicity,
        Condition condition,
        Schedule schedule,
        String legalRef) {

    public RuleVersion {
        Objects.requireNonNull(rule, "rule");
        Objects.requireNonNull(validFrom, "validFrom");
        Objects.requireNonNull(periodicity, "periodicity");
        condition = condition == null ? Condition.ALWAYS : condition;
        schedule = schedule == null ? Schedule.NONE : schedule;
    }

    public boolean isValidOn(LocalDate day) {
        return !day.isBefore(validFrom) && (validTo == null || day.isBefore(validTo));
    }

    /**
     * Presentaciones de esta versión en el rango. Solo cuentan las que vencen mientras la versión está vigente;
     * así dos versiones consecutivas de una misma regla nunca duplican un plazo.
     */
    public Stream<Occurrence> occurrences(DateRange range) {
        return periodicity.occurrences(schedule, range)
                .filter(occurrence -> !occurrence.isDated() || isValidOn(occurrence.dueDate()));
    }
}
