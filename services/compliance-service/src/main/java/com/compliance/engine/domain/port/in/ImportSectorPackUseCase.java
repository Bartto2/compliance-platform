package com.compliance.engine.domain.port.in;

import com.compliance.engine.domain.model.RuleVersion;
import com.compliance.engine.domain.model.SectorPack;

import java.util.List;

/**
 * Carga o actualiza un sector pack con sus reglas. Es idempotente: importar dos veces el mismo YAML no duplica nada.
 * Una versión con la misma fecha de inicio se actualiza; una nueva se añade, y la base de datos rechaza los solapes.
 */
public interface ImportSectorPackUseCase {

    void importPack(SectorPack pack, List<RuleVersion> versions);
}
