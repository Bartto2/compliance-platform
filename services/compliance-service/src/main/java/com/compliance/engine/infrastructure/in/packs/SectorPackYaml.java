package com.compliance.engine.infrastructure.in.packs;

import com.compliance.engine.domain.model.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Formato YAML de un sector pack (ver {@code sector-packs/*.yaml}). Es un contrato de entrada:
 * se traduce al dominio con {@link #toPack()} y {@link #toVersions()}.
 */
record SectorPackYaml(
        String code,
        String name,
        String version,
        List<String> extendsPacks,
        List<String> coveredMunicipalities,
        Map<String, Object> attributes,
        List<RuleYaml> rules) {

    record RuleYaml(String code, Rule.Scope scope, String authority, String title, List<VersionYaml> versions) {
    }

    record VersionYaml(LocalDate validFrom, LocalDate validTo, Periodicity periodicity,
                       Map<String, Object> condition, Schedule schedule, String legalRef) {
    }

    SectorPack toPack() {
        boolean municipal = rules().stream().anyMatch(rule -> rule.scope() == Rule.Scope.MUNICIPAL);
        return new SectorPack(code, name, version, extendsPacks,
                coveredMunicipalities == null ? null : Set.copyOf(coveredMunicipalities),
                attributes, municipal);
    }

    List<RuleVersion> toVersions() {
        return rules().stream()
                .flatMap(rule -> {
                    Rule domainRule = new Rule(rule.code(), code, rule.scope(), rule.authority(), rule.title(), null);
                    return rule.versions().stream().map(v -> new RuleVersion(null, domainRule, v.validFrom(),
                            v.validTo(), v.periodicity(), Condition.parse(v.condition()), v.schedule(), v.legalRef()));
                })
                .toList();
    }

    @Override
    public List<RuleYaml> rules() {
        return rules == null ? List.of() : rules;
    }
}
