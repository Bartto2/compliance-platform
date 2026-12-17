package com.compliance.engine.domain.model;

import java.util.List;
import java.util.Map;

/**
 * Cuándo se presenta una obligación: en qué meses y en qué ventana de días.
 * Ejemplo del modelo 303: meses [1,4,7,10], días 1–20, salvo enero, que llega hasta el 30.
 *
 * @param dueMonths     meses en los que vence (solo YEARLY lo exige; MONTHLY y QUARTERLY tienen valores por defecto)
 * @param fromDay       primer día de la ventana de presentación
 * @param toDay         último día; si el mes es más corto, se ajusta al último día del mes
 * @param toDayByMonth  excepciones de último día por mes (p. ej. {1: 30})
 */
public record Schedule(List<Integer> dueMonths, int fromDay, int toDay, Map<Integer, Integer> toDayByMonth) {

    public static final Schedule NONE = new Schedule(List.of(), 1, 31, Map.of());

    public Schedule {
        dueMonths = dueMonths == null ? List.of() : List.copyOf(dueMonths);
        toDayByMonth = toDayByMonth == null ? Map.of() : Map.copyOf(toDayByMonth);
    }

    public int lastDayFor(int month) {
        return toDayByMonth.getOrDefault(month, toDay);
    }
}
