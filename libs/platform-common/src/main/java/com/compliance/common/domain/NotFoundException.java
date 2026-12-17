package com.compliance.common.domain;

/** El recurso pedido no existe o no pertenece al tenant del usuario (no lo distinguimos a propósito). */
public class NotFoundException extends DomainException {

    public NotFoundException(String resource, Object id) {
        super("NOT_FOUND", resource + " no encontrado: " + id);
    }
}
