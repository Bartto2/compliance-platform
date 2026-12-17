package com.compliance.engine.domain.port.in;

import com.compliance.common.domain.TenantId;
import com.compliance.engine.domain.model.DateRange;
import com.compliance.engine.domain.model.Obligation;

import java.util.List;
import java.util.UUID;

/** Calcula las obligaciones de una empresa del tenant en un rango de fechas. */
public interface EvaluateObligationsUseCase {

    List<Obligation> obligationsFor(TenantId tenantId, UUID companyId, DateRange range);
}
