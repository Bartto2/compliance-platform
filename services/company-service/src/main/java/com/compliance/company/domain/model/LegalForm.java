package com.compliance.company.domain.model;

/** Forma jurídica. Decide qué impuestos aplican (p. ej. IRPF/130 frente a Sociedades/200). */
public enum LegalForm {
    AUTONOMO, SL, SA, COOPERATIVA, CB, OTRA;

    public boolean isCompany() {
        return this == SL || this == SA || this == COOPERATIVA;
    }
}
