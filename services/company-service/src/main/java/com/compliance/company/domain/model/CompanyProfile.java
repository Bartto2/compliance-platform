package com.compliance.company.domain.model;

import com.compliance.common.domain.DomainException;

import java.util.Map;
import java.util.Objects;

/**
 * Lo que el motor de obligaciones necesita saber de una empresa.
 * Los campos fijos son comunes a todos los sectores; {@code attributes} lleva lo específico
 * de cada sector (p. ej. {@code tiene_radiologia}) y su forma la define el sector pack.
 */
public record CompanyProfile(
        LegalForm legalForm,
        String sectorPack,
        String cnae,
        String regionCode,
        String municipalityCode,
        int employees,
        Map<String, Object> attributes) {

    public CompanyProfile {
        Objects.requireNonNull(legalForm, "legalForm");
        Objects.requireNonNull(sectorPack, "sectorPack");
        Objects.requireNonNull(regionCode, "regionCode");
        Objects.requireNonNull(municipalityCode, "municipalityCode");
        if (employees < 0) {
            throw new DomainException("INVALID_EMPLOYEES", "El número de empleados no puede ser negativo");
        }
        attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
    }
}
