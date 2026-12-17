package com.compliance.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Gateway de la plataforma. Las rutas están en application.yml; la seguridad (JWT de Keycloak)
 * la aporta platform-security, igual que en el resto de servicios.
 */
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
