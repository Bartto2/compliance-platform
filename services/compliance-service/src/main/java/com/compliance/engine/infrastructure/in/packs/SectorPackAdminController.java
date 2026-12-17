package com.compliance.engine.infrastructure.in.packs;

import com.compliance.engine.domain.port.in.ImportSectorPackUseCase;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Importa o actualiza un sector pack enviando el YAML en el cuerpo de la petición.
 * Solo para el equipo de la plataforma: así se publican cambios normativos sin redesplegar.
 */
@RestController
@RequestMapping("/admin/sector-packs")
@PreAuthorize("hasRole('platform-admin')")
class SectorPackAdminController {

    private final ImportSectorPackUseCase importer;
    private final SectorPackLoader loader;

    SectorPackAdminController(ImportSectorPackUseCase importer, SectorPackLoader loader) {
        this.importer = importer;
        this.loader = loader;
    }

    @PostMapping(consumes = {"application/yaml", "text/plain"})
    @ResponseStatus(HttpStatus.ACCEPTED)
    Map<String, Object> importYaml(@RequestBody String body) {
        SectorPackYaml pack = loader.parse(new ByteArrayResource(body.getBytes(StandardCharsets.UTF_8)));
        importer.importPack(pack.toPack(), pack.toVersions());
        return Map.of("code", pack.code(), "version", pack.version(), "rules", pack.rules().size());
    }
}
