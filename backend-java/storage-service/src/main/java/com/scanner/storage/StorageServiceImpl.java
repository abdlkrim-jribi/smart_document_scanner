package com.scanner.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implémentation du service de stockage utilisant un HashMap en mémoire.
 * Les données sont volatiles et seront perdues au redémarrage du service.
 * 
 * TODO: Phase 2 - Implémenter la persistance PostgreSQL avec JDBC
 * Exemple:
 * - Ajouter la dépendance PostgreSQL dans pom.xml
 * - Créer une classe DatabaseConnection pour gérer la connexion
 * - Remplacer le ConcurrentHashMap par des requêtes SQL
 */
public class StorageServiceImpl extends UnicastRemoteObject implements StorageService {

    private final Map<String, DocumentRecord> storage = new ConcurrentHashMap<>();
    private static final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    /**
     * Constructeur qui exporte l'objet distant.
     *
     * @throws RemoteException si une erreur RMI survient lors de l'exportation.
     */
    public StorageServiceImpl() throws RemoteException {
        super();
        System.out.println("💾 StorageServiceImpl initialisé (stockage en mémoire)");
    }

    /**
     * Sauvegarde un document traité.
     *
     * @param text Le texte extrait du document.
     * @param imagePath Le chemin vers l'image.
     * @param metadata Les métadonnées JSON.
     * @return JSON avec l'ID et le statut.
     * @throws RemoteException si une erreur de communication survient.
     */
    @Override
    public String saveDocument(String text, String imagePath, String metadata) throws RemoteException {
        System.out.println("📥 Sauvegarde d'un nouveau document...");
        
        try {
            String id = UUID.randomUUID().toString();
            LocalDateTime now = LocalDateTime.now();
            
            DocumentRecord record = new DocumentRecord(id, text, imagePath, metadata, now);
            storage.put(id, record);
            
            System.out.println("✅ Document sauvegardé avec ID: " + id);
            System.out.println("   📊 Nombre total de documents: " + storage.size());
            
            return gson.toJson(Map.of(
                    "id", id,
                    "status", "saved",
                    "timestamp", record.getTimestampFormatted()
            ));
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la sauvegarde: " + e.getMessage());
            return gson.toJson(Map.of(
                    "status", "error",
                    "message", e.getMessage()
            ));
        }
    }

    /**
     * Récupère un document par son ID.
     *
     * @param documentId L'identifiant du document.
     * @return Le document au format JSON.
     * @throws RemoteException si une erreur de communication survient.
     */
    @Override
    public String getDocument(String documentId) throws RemoteException {
        System.out.println("🔍 Recherche du document: " + documentId);
        
        DocumentRecord record = storage.get(documentId);
        
        if (record == null) {
            System.out.println("⚠️ Document non trouvé: " + documentId);
            return gson.toJson(Map.of(
                    "status", "not_found",
                    "id", documentId
            ));
        }
        
        System.out.println("✅ Document trouvé: " + documentId);
        
        return gson.toJson(Map.of(
                "id", record.getId(),
                "text", record.getText(),
                "imagePath", record.getImagePath(),
                "metadata", record.getMetadata(),
                "timestamp", record.getTimestampFormatted()
        ));
    }

    /**
     * Liste tous les documents stockés.
     *
     * @return Liste des documents au format JSON.
     * @throws RemoteException si une erreur de communication survient.
     */
    @Override
    public String listDocuments() throws RemoteException {
        System.out.println("📋 Liste des documents demandée");
        
        List<Map<String, String>> documents = new ArrayList<>();
        
        for (DocumentRecord record : storage.values()) {
            documents.add(Map.of(
                    "id", record.getId(),
                    "imagePath", record.getImagePath(),
                    "timestamp", record.getTimestampFormatted()
            ));
        }
        
        System.out.println("✅ " + documents.size() + " document(s) listés");
        
        return gson.toJson(Map.of(
                "count", documents.size(),
                "documents", documents
        ));
    }

    /**
     * Supprime un document par son ID.
     *
     * @param documentId L'identifiant du document à supprimer.
     * @return Statut de la suppression au format JSON.
     * @throws RemoteException si une erreur de communication survient.
     */
    @Override
    public String deleteDocument(String documentId) throws RemoteException {
        System.out.println("🗑️ Suppression du document: " + documentId);
        
        DocumentRecord removed = storage.remove(documentId);
        
        if (removed == null) {
            System.out.println("⚠️ Document non trouvé pour suppression: " + documentId);
            return gson.toJson(Map.of(
                    "status", "not_found",
                    "id", documentId
            ));
        }
        
        System.out.println("✅ Document supprimé: " + documentId);
        
        return gson.toJson(Map.of(
                "status", "deleted",
                "id", documentId
        ));
    }
}
