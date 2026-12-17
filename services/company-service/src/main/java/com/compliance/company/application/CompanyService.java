package com.compliance.company.application;

import com.compliance.common.domain.DomainException;
import com.compliance.common.domain.NotFoundException;
import com.compliance.common.domain.TenantId;
import com.compliance.company.domain.model.Company;
import com.compliance.company.domain.model.CompanyProfile;
import com.compliance.company.domain.port.in.FindCompaniesQuery;
import com.compliance.company.domain.port.in.RegisterCompanyUseCase;
import com.compliance.company.domain.port.in.UpdateCompanyProfileUseCase;
import com.compliance.company.domain.port.out.CompanyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/** Implementa los casos de uso de empresas. Solo orquesta: las reglas viven en el dominio. */
@Service
@Transactional
class CompanyService implements RegisterCompanyUseCase, UpdateCompanyProfileUseCase, FindCompaniesQuery {

    private final CompanyRepository companies;

    CompanyService(CompanyRepository companies) {
        this.companies = companies;
    }

    @Override
    public Company register(RegisterCompanyCommand cmd) {
        Company company = Company.register(cmd.tenantId(), cmd.taxId(), cmd.legalName(), cmd.profile());
        if (companies.existsByTaxId(cmd.tenantId(), company.taxId())) {
            throw new DomainException("DUPLICATED_TAX_ID", "Ya existe una empresa con el NIF " + company.taxId());
        }
        return companies.save(company);
    }

    @Override
    public Company updateProfile(TenantId tenantId, UUID companyId, CompanyProfile profile) {
        return companies.save(byId(tenantId, companyId).withProfile(profile));
    }

    @Override
    @Transactional(readOnly = true)
    public Company byId(TenantId tenantId, UUID companyId) {
        return companies.findById(tenantId, companyId)
                .orElseThrow(() -> new NotFoundException("Empresa", companyId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Company> all(TenantId tenantId) {
        return companies.findAll(tenantId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Company> allTenants() {
        return companies.findAllTenants();
    }
}
