package com.compliance.company.domain.port.in;

import com.compliance.common.domain.TenantId;
import com.compliance.company.domain.model.Company;

import java.util.List;
import java.util.UUID;

/** Consultas de empresas, siempre filtradas por el tenant del usuario. */
public interface FindCompaniesQuery {

    Company byId(TenantId tenantId, UUID companyId);

    List<Company> all(TenantId tenantId);
}
