package com.compliance.company.domain.port.in;

import com.compliance.common.domain.TenantId;
import com.compliance.company.domain.model.Company;

import java.util.List;
import java.util.UUID;

/**
 * Consultas de empresas. Un cliente solo ve las de su tenant; el equipo de la plataforma ve todas
 * (solo a través de los endpoints de administración, protegidos con el rol platform-admin).
 */
public interface FindCompaniesQuery {

    Company byId(TenantId tenantId, UUID companyId);

    List<Company> all(TenantId tenantId);

    /** Cartera completa de clientes, para la administración de la plataforma. */
    List<Company> allTenants();
}
