package com.compliance.engine.infrastructure.in.rest;

import com.compliance.engine.domain.model.DateRange;
import com.compliance.engine.domain.model.Obligation;
import com.compliance.engine.domain.port.in.EvaluateObligationsUseCase;
import com.compliance.security.CurrentTenant;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Obligaciones de una empresa. Por defecto devuelve los próximos 12 meses,
 * que es lo que pinta el panel del frontend.
 */
@RestController
@RequestMapping("/companies/{companyId}/obligations")
class ObligationController {

    private final EvaluateObligationsUseCase evaluate;
    private final CurrentTenant tenant;

    ObligationController(EvaluateObligationsUseCase evaluate, CurrentTenant tenant) {
        this.evaluate = evaluate;
        this.tenant = tenant;
    }

    @GetMapping
    List<Obligation> list(@PathVariable UUID companyId,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        LocalDate start = from != null ? from : LocalDate.now();
        LocalDate end = to != null ? to : start.plusMonths(12);
        return evaluate.obligationsFor(tenant.get(), companyId, new DateRange(start, end));
    }
}
