package com.compliance.engine.application;

import com.compliance.common.domain.DomainException;
import com.compliance.engine.domain.model.RuleVersion;
import com.compliance.engine.domain.model.SectorPack;
import com.compliance.engine.domain.port.in.ImportSectorPackUseCase;
import com.compliance.engine.domain.port.out.RuleCatalog;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Importa sector packs comprobando antes que los packs que hereda ya existen. */
@Service
@Transactional
class SectorPackService implements ImportSectorPackUseCase {

    private final RuleCatalog catalog;

    SectorPackService(RuleCatalog catalog) {
        this.catalog = catalog;
    }

    @Override
    public void importPack(SectorPack pack, List<RuleVersion> versions) {
        pack.extendsCodes().stream()
                .filter(parent -> catalog.findPack(parent).isEmpty())
                .findFirst()
                .ifPresent(missing -> {
                    throw new DomainException("PACK_PARENT_MISSING",
                            "El pack " + pack.code() + " hereda de " + missing + ", que no está importado");
                });
        catalog.savePack(pack, versions);
    }
}
