package com.scanner.storage;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interface RMI pour le service de stockage de documents.
 * Permet de sauvegarder, récupérer et lister les documents analysés.
 * 
 * This is a copy of the interface from storage-service module,
 * required for RMI client-side communication.
 */
public interface StorageService extends Remote {

    /**
     * Sauvegarde un document traité dans le système de stockage.
     *
     * @param text      Le texte extrait du document.
     * @param imagePath Le chemin vers l'image originale.
     * @param metadata  Les métadonnées et analyse NLP du document (format JSON).
     * @return Un JSON contenant l'ID du document et le statut de sauvegarde.
     * @throws RemoteException si une erreur de communication RMI survient.
     */
    String saveDocument(String text, String imagePath, String metadata) throws RemoteException;

    /**
     * Récupère un document par son ID.
     *
     * @param documentId L'identifiant unique du document.
     * @return Le document au format JSON, ou un message d'erreur si non trouvé.
     * @throws RemoteException si une erreur de communication RMI survient.
     */
    String getDocument(String documentId) throws RemoteException;

    /**
     * Liste tous les documents stockés.
     *
     * @return Un tableau JSON contenant les informations de tous les documents.
     * @throws RemoteException si une erreur de communication RMI survient.
     */
    String listDocuments() throws RemoteException;

    /**
     * Supprime un document par son ID.
     *
     * @param documentId L'identifiant unique du document à supprimer.
     * @return Un JSON contenant le statut de la suppression.
     * @throws RemoteException si une erreur de communication RMI survient.
     */
    String deleteDocument(String documentId) throws RemoteException;
}
