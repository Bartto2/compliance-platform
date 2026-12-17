package com.compliance.engine.domain.model;

import com.compliance.common.domain.DomainException;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

/**
 * Condición de aplicabilidad de una regla, evaluada contra los datos ("facts") de una empresa.
 * Se escribe en JSON dentro del sector pack:
 * <pre>
 * {"all": [ {"attr": "employees", "op": "gte", "value": 1},
 *           {"not": {"attr": "iva_exento", "op": "eq", "value": true}} ]}
 * </pre>
 * Un objeto vacío {@code {}} significa "aplica siempre".
 */
public sealed interface Condition extends Predicate<Map<String, Object>> {

    /** Una interfaz sellada no admite lambdas, por eso "aplica siempre" es un record. */
    Condition ALWAYS = new Always();

    /** Lee la condición desde el mapa que sale del JSON. */
    @SuppressWarnings("unchecked")
    static Condition parse(Map<String, Object> json) {
        if (json == null || json.isEmpty()) {
            return ALWAYS;
        }
        if (json.containsKey("all")) {
            return new All(children((List<Map<String, Object>>) json.get("all")));
        }
        if (json.containsKey("any")) {
            return new Any(children((List<Map<String, Object>>) json.get("any")));
        }
        if (json.containsKey("not")) {
            return new Not(parse((Map<String, Object>) json.get("not")));
        }
        return new Compare((String) json.get("attr"), Operator.of((String) json.get("op")), json.get("value"));
    }

    /** Vuelve a JSON (como mapa) para guardarla en la columna jsonb {@code rule_version.condition}. */
    Map<String, Object> toJson();

    private static List<Condition> children(List<Map<String, Object>> nodes) {
        return nodes.stream().map(Condition::parse).toList();
    }

    record Always() implements Condition {
        @Override
        public boolean test(Map<String, Object> facts) {
            return true;
        }

        @Override
        public Map<String, Object> toJson() {
            return Map.of();
        }
    }

    record All(List<Condition> conditions) implements Condition {
        @Override
        public boolean test(Map<String, Object> facts) {
            return conditions.stream().allMatch(c -> c.test(facts));
        }

        @Override
        public Map<String, Object> toJson() {
            return Map.of("all", conditions.stream().map(Condition::toJson).toList());
        }
    }

    record Any(List<Condition> conditions) implements Condition {
        @Override
        public boolean test(Map<String, Object> facts) {
            return conditions.stream().anyMatch(c -> c.test(facts));
        }

        @Override
        public Map<String, Object> toJson() {
            return Map.of("any", conditions.stream().map(Condition::toJson).toList());
        }
    }

    record Not(Condition condition) implements Condition {
        @Override
        public boolean test(Map<String, Object> facts) {
            return !condition.test(facts);
        }

        @Override
        public Map<String, Object> toJson() {
            return Map.of("not", condition.toJson());
        }
    }

    record Compare(String attr, Operator op, Object value) implements Condition {
        @Override
        public boolean test(Map<String, Object> facts) {
            return op.matches(facts.get(attr), value);
        }

        @Override
        public Map<String, Object> toJson() {
            return value == null
                    ? Map.of("attr", attr, "op", op.name().toLowerCase())
                    : Map.of("attr", attr, "op", op.name().toLowerCase(), "value", value);
        }
    }

    /** Operadores admitidos. Cada uno es una lambda (valor de la empresa, valor esperado) → cumple o no. */
    enum Operator {
        EQ((actual, expected) -> actual != null && Operator.normalize(actual).equals(Operator.normalize(expected))),
        NEQ((actual, expected) -> !Operator.EQ.matches(actual, expected)),
        IN((actual, expected) -> expected instanceof Collection<?> list
                && list.stream().anyMatch(item -> Operator.EQ.matches(actual, item))),
        GTE((actual, expected) -> actual instanceof Number a && a.doubleValue() >= ((Number) expected).doubleValue()),
        LTE((actual, expected) -> actual instanceof Number a && a.doubleValue() <= ((Number) expected).doubleValue()),
        EXISTS((actual, expected) -> actual != null);

        private final BiPredicate<Object, Object> predicate;

        Operator(BiPredicate<Object, Object> predicate) {
            this.predicate = predicate;
        }

        public boolean matches(Object actual, Object expected) {
            return predicate.test(actual, expected);
        }

        static Operator of(String raw) {
            try {
                return valueOf(raw.toUpperCase());
            } catch (IllegalArgumentException | NullPointerException e) {
                throw new DomainException("INVALID_CONDITION", "Operador desconocido: " + raw);
            }
        }

        /** Iguala números (1 == 1.0) y textos sin distinguir mayúsculas. */
        private static Object normalize(Object value) {
            if (value instanceof Number n) {
                return n.doubleValue();
            }
            return value instanceof String s ? s.toUpperCase() : value;
        }
    }
}
