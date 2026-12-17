package com.compliance.company.domain.port.in;

import com.compliance.common.domain.TenantId;
import com.compliance.company.domain.model.Company;
import com.compliance.company.domain.model.CompanyProfile;

/** Da de alta una empresa en un tenant. Un mismo NIF no puede repetirse dentro del tenant. */
public interface RegisterCompanyUseCase {

    Company register(RegisterCompanyCommand command);

    record RegisterCompanyCommand(TenantId tenantId, String taxId, String legalName, CompanyProfile profile) {
    }
}
