package com.compliance.common.domain;

/**
 * Error de negocio. Lleva un código estable para que el frontend pueda traducirlo
 * sin depender del texto del mensaje.
 */
public class DomainException extends RuntimeException {

    private final String code;

    public DomainException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String code() {
        return code;
    }
}
