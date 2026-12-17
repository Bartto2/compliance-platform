package com.compliance.engine.infrastructure.in.packs;

import com.compliance.engine.domain.port.in.ImportSectorPackUseCase;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Comparator;

/**
 * Importa al arrancar los sector packs YAML de {@code compliance.sector-packs.location}.
 * Primero los que no heredan de nadie (COMMON-ES), para que existan cuando los demás los referencien.
 * Desactivable con {@code compliance.sector-packs.load-on-startup=false}.
 */
@Component
class SectorPackLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SectorPackLoader.class);

    private final ImportSectorPackUseCase importer;
    private final String location;
    private final boolean enabled;
    private final ObjectMapper yaml = new ObjectMapper(new YAMLFactory())
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true);

    SectorPackLoader(ImportSectorPackUseCase importer,
                     @Value("${compliance.sector-packs.location}") String location,
                     @Value("${compliance.sector-packs.load-on-startup:true}") boolean enabled) {
        this.importer = importer;
        this.location = location;
        this.enabled = enabled;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        if (!enabled) {
            return;
        }
        Resource[] files = new PathMatchingResourcePatternResolver().getResources(location);
        Arrays.stream(files)
                .map(this::parse)
                .sorted(Comparator.comparingInt(pack -> pack.extendsPacks() == null ? 0 : pack.extendsPacks().size()))
                .forEach(pack -> {
                    importer.importPack(pack.toPack(), pack.toVersions());
                    log.info("Sector pack {} v{} importado ({} reglas)", pack.code(), pack.version(), pack.rules().size());
                });
    }

    SectorPackYaml parse(Resource file) {
        try (InputStream in = file.getInputStream()) {
            return yaml.readValue(in, SectorPackYaml.class);
        } catch (IOException e) {
            throw new UncheckedIOException("Sector pack no válido: " + file.getFilename(), e);
        }
    }
}
