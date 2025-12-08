package com.scanner.storage;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Classe représentant un enregistrement de document dans le système de stockage.
 * Contient toutes les informations relatives à un document traité.
 * 
 * TODO: Phase 2 - Ajouter les annotations JPA pour la persistance PostgreSQL
 * Exemple:
 * @Entity
 * @Table(name = "documents")
 */
public class DocumentRecord implements Serializable {
    
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    
    private final String id;
    private final String text;
    private final String imagePath;
    private final String metadata;
    private final LocalDateTime timestamp;

    /**
     * Constructeur pour créer un nouvel enregistrement de document.
     *
     * @param id Identifiant unique du document (UUID).
     * @param text Le texte extrait du document.
     * @param imagePath Le chemin vers l'image originale.
     * @param metadata Les métadonnées et analyse NLP (format JSON).
     * @param timestamp La date et heure de création.
     */
    public DocumentRecord(String id, String text, String imagePath, String metadata, LocalDateTime timestamp) {
        this.id = id;
        this.text = text;
        this.imagePath = imagePath;
        this.metadata = metadata;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public String getImagePath() {
        return imagePath;
    }

    public String getMetadata() {
        return metadata;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getTimestampFormatted() {
        return timestamp.format(FORMATTER);
    }

    @Override
    public String toString() {
        return "DocumentRecord{" +
                "id='" + id + '\'' +
                ", imagePath='" + imagePath + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
