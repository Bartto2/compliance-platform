package com.compliance.company.infrastructure.out.persistence;

import com.compliance.company.domain.model.LegalForm;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/** Fila de la tabla {@code company}. Solo la usa el adaptador de persistencia: el dominio no la ve. */
@Entity
@Table(name = "company")
class CompanyEntity {

    @Id
    UUID id;
    UUID tenantId;
    String taxId;
    String legalName;
    @Enumerated(EnumType.STRING)
    LegalForm legalForm;
    String sectorPack;
    String cnae;
    String regionCode;
    String municipalityCode;
    int employees;

    /** Atributos del sector en JSONB: un atributo nuevo no necesita migración. */
    @JdbcTypeCode(SqlTypes.JSON)
    Map<String, Object> attributes;

    @Column(insertable = false, updatable = false)
    Instant createdAt;
    Instant updatedAt;

    protected CompanyEntity() {
    }

    @PrePersist
    @PreUpdate
    void touch() {
        updatedAt = Instant.now();
    }
}
