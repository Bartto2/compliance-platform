package com.compliance.company.infrastructure.in.rest;

import com.compliance.company.domain.model.Company;
import com.compliance.company.domain.model.CompanyProfile;
import com.compliance.company.domain.model.LegalForm;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.Map;
import java.util.UUID;

/** Contratos HTTP de company-service. Se mantienen separados del dominio para poder versionar la API. */
final class CompanyDtos {

    private CompanyDtos() {
    }

    record ProfileDto(
            @NotNull LegalForm legalForm,
            @NotBlank String sectorPack,
            String cnae,
            @NotBlank String regionCode,
            @NotBlank @Pattern(regexp = "\\d{5}", message = "código INE de 5 dígitos") String municipalityCode,
            @Min(0) int employees,
            Map<String, Object> attributes) {

        CompanyProfile toDomain() {
            return new CompanyProfile(legalForm, sectorPack, cnae, regionCode, municipalityCode, employees, attributes);
        }

        static ProfileDto from(CompanyProfile p) {
            return new ProfileDto(p.legalForm(), p.sectorPack(), p.cnae(), p.regionCode(),
                    p.municipalityCode(), p.employees(), p.attributes());
        }
    }

    record RegisterCompanyRequest(@NotBlank String taxId, @NotBlank String legalName, @Valid @NotNull ProfileDto profile) {
    }

    record CompanyResponse(UUID id, String taxId, String legalName, ProfileDto profile) {

        static CompanyResponse from(Company c) {
            return new CompanyResponse(c.id(), c.taxId(), c.legalName(), ProfileDto.from(c.profile()));
        }
    }
}
