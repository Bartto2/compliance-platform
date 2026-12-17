package com.compliance.engine.domain.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ConditionTest {

    private static final Map<String, Object> CLINIC = Map.of(
            "legalForm", "AUTONOMO", "employees", 2, "iva_exento", true, "tiene_radiologia", false);

    @Test
    void emptyConditionAlwaysApplies() {
        assertThat(Condition.parse(Map.of()).test(CLINIC)).isTrue();
    }

    @Test
    void numbersCompareRegardlessOfJsonType() {
        Condition atLeastOneEmployee = Condition.parse(Map.of("attr", "employees", "op", "gte", "value", 1.0));
        assertThat(atLeastOneEmployee.test(CLINIC)).isTrue();
    }

    @Test
    void combinesAllAnyAndNot() {
        Condition vatReturns = Condition.parse(Map.of("all", List.of(
                Map.of("any", List.of(
                        Map.of("attr", "legalForm", "op", "in", "value", List.of("autonomo", "SL")))),
                Map.of("not", Map.of("attr", "iva_exento", "op", "eq", "value", true)))));

        assertThat(vatReturns.test(CLINIC)).isFalse();
    }

    @Test
    void missingAttributeDoesNotMatch() {
        Condition hasTerrace = Condition.parse(Map.of("attr", "tiene_terraza", "op", "eq", "value", true));
        assertThat(hasTerrace.test(CLINIC)).isFalse();
    }

    @Test
    void roundTripsToJson() {
        Map<String, Object> json = Map.of("all", List.of(Map.of("attr", "employees", "op", "gte", "value", 1)));
        assertThat(Condition.parse(json).toJson()).isEqualTo(json);
    }
}
