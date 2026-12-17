package com.compliance.engine.domain.port.out;

import com.compliance.common.domain.TenantId;
import com.compliance.engine.domain.model.DateRange;
import com.compliance.engine.domain.model.RuleVersion;
import com.compliance.engine.domain.model.SectorPack;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Catálogo de packs y reglas versionadas. */
public interface RuleCatalog {

    Optional<SectorPack> findPack(String code);

    /**
     * Versiones vigentes en algún momento del rango para los packs indicados: las reglas del pack
     * más las propias del tenant, sin las que el tenant ha desactivado.
     */
    List<RuleVersion> activeVersions(Collection<String> packCodes, TenantId tenantId, DateRange range);

    void savePack(SectorPack pack, List<RuleVersion> versions);
}
