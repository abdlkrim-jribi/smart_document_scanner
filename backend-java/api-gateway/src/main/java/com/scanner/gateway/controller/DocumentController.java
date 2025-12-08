package com.scanner.gateway.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.rmi.Naming;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import com.scanner.storage.StorageService;

/**
 * Contrôleur REST principal pour l'API Gateway.
 * Gère les requêtes HTTP et communique avec les services backend.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class DocumentController {

    private static final String IMAGE_PROCESSING_HOST = "localhost";
    private static final int IMAGE_PROCESSING_TCP_PORT = 9999;
    private static final String STORAGE_SERVICE_URL = "//localhost:1102/StorageService";

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    /**
     * Endpoint de vérification de santé du service.
     *
     * @return Statut de santé au format JSON.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        System.out.println("💓 Health check demandé");

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(gson.toJson(Map.of(
                        "status", "UP",
                        "service", "api-gateway",
                        "timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME))));
    }

    /**
     * Endpoint pour uploader et traiter un document image.
     * Le fichier est envoyé au service de traitement d'images via TCP.
     *
     * @param file Le fichier image à traiter.
     * @return Résultat du traitement au format JSON.
     */
    @PostMapping("/upload")
    public ResponseEntity<String> uploadDocument(@RequestParam("file") MultipartFile file) {
        System.out.println("📤 Upload de document reçu: " + file.getOriginalFilename());
        System.out.println("   📊 Taille: " + file.getSize() + " octets");

        if (file.isEmpty()) {
            System.err.println("❌ Fichier vide reçu");
            return ResponseEntity.badRequest()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(gson.toJson(Map.of(
                            "status", "error",
                            "message", "Le fichier est vide")));
        }

        try {
            // Read bytes FIRST before any other operation (stream can only be read once)
            byte[] imageBytes = file.getBytes();
            System.out.println("📦 Bytes lus: " + imageBytes.length);

            // Envoyer au service de traitement d'images via TCP
            String response = sendToImageProcessingService(imageBytes);

            System.out.println("✅ Traitement terminé avec succès");

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(response);

        } catch (IOException e) {
            System.err.println("❌ Erreur lors du traitement du fichier: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(gson.toJson(Map.of(
                            "status", "error",
                            "message", "Erreur de traitement: " + e.getMessage())));
        }
    }

    /**
     * Envoie les données de l'image au service de traitement via TCP.
     *
     * @param imageBytes Les octets de l'image.
     * @return La réponse JSON du service.
     * @throws IOException Si une erreur de communication survient.
     */
    private String sendToImageProcessingService(byte[] imageBytes) throws IOException {
        System.out.println("🔌 Connexion au service de traitement d'images (TCP:" + IMAGE_PROCESSING_TCP_PORT + ")...");

        try (Socket socket = new Socket(IMAGE_PROCESSING_HOST, IMAGE_PROCESSING_TCP_PORT);
                OutputStream out = socket.getOutputStream();
                InputStream in = socket.getInputStream()) {

            // Envoyer les données de l'image
            System.out.println("📡 Envoi de " + imageBytes.length + " octets...");
            out.write(imageBytes);
            out.flush();
            socket.shutdownOutput();

            // Lire la réponse
            ByteArrayOutputStream responseBuffer = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                responseBuffer.write(buffer, 0, bytesRead);
            }

            String response = responseBuffer.toString();
            System.out.println("✅ Réponse reçue du service de traitement");

            return response;

        } catch (IOException e) {
            System.err.println("❌ Erreur de connexion TCP: " + e.getMessage());
            throw new IOException("Impossible de se connecter au service de traitement d'images: " + e.getMessage());
        }
    }

    /**
     * Liste tous les documents stockés.
     *
     * @return Liste des documents au format JSON.
     */
    @GetMapping("/documents")
    public ResponseEntity<String> listDocuments() {
        System.out.println("📋 Liste des documents demandée");

        try {
            // Appel RMI au service de stockage
            StorageService storageService = (StorageService) Naming.lookup(STORAGE_SERVICE_URL);
            String result = storageService.listDocuments();

            System.out.println("✅ Liste récupérée avec succès");

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(result);

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la récupération des documents: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(gson.toJson(Map.of(
                            "status", "error",
                            "message", "Service de stockage indisponible: " + e.getMessage())));
        }
    }

    /**
     * Récupère un document par son ID.
     *
     * @param id L'identifiant du document.
     * @return Les détails du document au format JSON.
     */
    @GetMapping("/documents/{id}")
    public ResponseEntity<String> getDocument(@PathVariable String id) {
        System.out.println("🔍 Recherche du document: " + id);

        try {
            // Appel RMI au service de stockage
            StorageService storageService = (StorageService) Naming.lookup(STORAGE_SERVICE_URL);
            String result = storageService.getDocument(id);

            System.out.println("✅ Document récupéré");

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(result);

        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la récupération du document: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(gson.toJson(Map.of(
                            "status", "error",
                            "message", "Service de stockage indisponible: " + e.getMessage())));
        }
    }
}
