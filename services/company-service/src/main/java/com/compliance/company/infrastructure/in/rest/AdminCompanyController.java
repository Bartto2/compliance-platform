package com.compliance.company.infrastructure.in.rest;

import com.compliance.company.domain.port.in.FindCompaniesQuery;
import com.compliance.company.infrastructure.in.rest.CompanyDtos.CompanyResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Administración de la plataforma: cartera de todos los clientes.
 * Separado de {@link CompanyController} para que el filtro por tenant de los clientes nunca tenga excepciones.
 */
@RestController
@RequestMapping("/admin/companies")
@PreAuthorize("hasRole('platform-admin')")
class AdminCompanyController {

    private final FindCompaniesQuery find;

    AdminCompanyController(FindCompaniesQuery find) {
        this.find = find;
    }

    @GetMapping
    List<CompanyResponse> list() {
        return find.allTenants().stream().map(CompanyResponse::from).toList();
    }
}
