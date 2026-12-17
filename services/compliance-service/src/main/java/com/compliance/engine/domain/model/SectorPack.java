package com.compliance.engine.domain.model;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Paquete de reglas de un sector. Es la pieza que hace la plataforma multi-sector:
 * un sector nuevo es un pack nuevo (YAML), no código nuevo.
 *
 * @param extendsCodes          packs que hereda (casi todos heredan COMMON-ES)
 * @param coveredMunicipalities municipios (código INE) cuyas reglas locales están cargadas
 * @param attributeSchema       atributos que el sector pide a la empresa (tiene_radiologia, tiene_terraza…)
 * @param hasMunicipalRules     si el sector tiene obligaciones municipales (licencias, tasas)
 */
public record SectorPack(
        String code,
        String name,
        String version,
        List<String> extendsCodes,
        Set<String> coveredMunicipalities,
        Map<String, Object> attributeSchema,
        boolean hasMunicipalRules) {

    public SectorPack {
        extendsCodes = extendsCodes == null ? List.of() : List.copyOf(extendsCodes);
        coveredMunicipalities = coveredMunicipalities == null ? Set.of() : Set.copyOf(coveredMunicipalities);
        attributeSchema = attributeSchema == null ? Map.of() : Map.copyOf(attributeSchema);
    }

    /**
     * Si el pack tiene reglas municipales y no conoce el municipio, la empresa tiene obligaciones
     * que no sabemos calcular: hay que decirlo, no callarlo.
     */
    public boolean leavesGapIn(String municipalityCode) {
        return hasMunicipalRules && !coveredMunicipalities.contains(municipalityCode);
    }
}
