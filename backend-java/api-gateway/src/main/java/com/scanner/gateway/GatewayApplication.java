package com.scanner.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principale de l'application API Gateway.
 * Point d'entrée de la passerelle REST pour le Smart Document Scanner.
 * 
 * Cette passerelle expose des endpoints REST et communique avec
 * le service de traitement d'images via TCP.
 */
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        System.out.println("🚀 Démarrage de l'API Gateway...");
        SpringApplication.run(GatewayApplication.class, args);
        System.out.println("✅ API Gateway démarrée sur http://localhost:8080");
        System.out.println("📡 Endpoints disponibles:");
        System.out.println("   - GET  /api/health");
        System.out.println("   - POST /api/upload");
        System.out.println("   - GET  /api/documents");
        System.out.println("   - GET  /api/documents/{id}");
    }
}
