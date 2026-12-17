package com.compliance.engine.domain.model;

import com.compliance.common.domain.TenantId;

/**
 * Identidad estable de una obligación ("IVA trimestral", "renovar la autorización sanitaria").
 * Lo que cambia con la normativa va en {@link RuleVersion}.
 *
 * @param tenantId null si es una regla del sector pack; con valor si la ha creado un cliente para sí mismo
 */
public record Rule(String code, String packCode, Scope scope, String authority, String title, TenantId tenantId) {

    /** Ámbito administrativo de la obligación. */
    public enum Scope { STATE, REGIONAL, MUNICIPAL, SECTOR, INTERNAL }
}
