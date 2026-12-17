package com.compliance.engine.domain.model;

import java.time.LocalDate;

/**
 * Una presentación concreta de una regla: periodo declarado y ventana de plazo.
 * Las obligaciones continuas (APPCC, registro de jornada…) no tienen fechas: windowFrom y dueDate son null.
 */
public record Occurrence(String periodKey, LocalDate windowFrom, LocalDate dueDate) {

    public static Occurrence ongoing() {
        return new Occurrence("ONGOING", null, null);
    }

    public boolean isDated() {
        return dueDate != null;
    }

    public Occurrence withDueDate(LocalDate newDueDate) {
        return new Occurrence(periodKey, windowFrom, newDueDate);
    }
}
