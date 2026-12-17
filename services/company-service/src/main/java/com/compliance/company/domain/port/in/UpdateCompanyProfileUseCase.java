package com.compliance.company.domain.port.in;

import com.compliance.common.domain.TenantId;
import com.compliance.company.domain.model.Company;
import com.compliance.company.domain.model.CompanyProfile;

import java.util.UUID;

/**
 * Cambia el perfil de una empresa (empleados, municipio, atributos del sector...).
 * Un cambio de perfil puede añadir o quitar obligaciones, que compliance-service recalcula.
 */
public interface UpdateCompanyProfileUseCase {

    Company updateProfile(TenantId tenantId, UUID companyId, CompanyProfile profile);
}
