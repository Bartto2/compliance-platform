package com.compliance.company.domain.model;

import com.compliance.common.domain.DomainException;
import com.compliance.common.domain.TenantId;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CompanyTest {

    private static final TenantId TENANT = new TenantId(UUID.randomUUID());
    private static final CompanyProfile CLINIC = new CompanyProfile(LegalForm.AUTONOMO, "SANIDAD-CLINICAS",
            "8690", "ES-AN", "14021", 2, Map.of("tiene_radiologia", false));

    @Test
    void registerNormalizesTaxIdAndName() {
        Company company = Company.register(TENANT, " 12345678z ", "  Clínica Podológica  ", CLINIC);

        assertThat(company.taxId()).isEqualTo("12345678Z");
        assertThat(company.legalName()).isEqualTo("Clínica Podológica");
        assertThat(company.id()).isNotNull();
    }

    @Test
    void rejectsInvalidTaxId() {
        assertThatThrownBy(() -> Company.register(TENANT, "123", "Clínica", CLINIC))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("NIF");
    }

    @Test
    void withProfileKeepsIdentity() {
        Company company = Company.register(TENANT, "12345678Z", "Clínica", CLINIC);
        CompanyProfile grown = new CompanyProfile(LegalForm.SL, "SANIDAD-CLINICAS", "8690", "ES-AN", "14021", 5, Map.of());

        Company updated = company.withProfile(grown);

        assertThat(updated.id()).isEqualTo(company.id());
        assertThat(updated.profile().employees()).isEqualTo(5);
    }

    @Test
    void rejectsNegativeEmployees() {
        assertThatThrownBy(() -> new CompanyProfile(LegalForm.SL, "X", null, "ES-MD", "28079", -1, null))
                .isInstanceOf(DomainException.class);
    }
}
