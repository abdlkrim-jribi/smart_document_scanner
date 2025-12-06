package com.scanner.ocr;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interface RMI pour le service d'Optical Character Recognition (OCR).
 */
public interface OCRService extends Remote {
    /**
     * Extrait le texte d'une image à partir de son chemin sur le disque.
     *
     * @param imagePath Le chemin complet vers le fichier image à traiter.
     * @return Le texte extrait de l'image.
     * @throws RemoteException si une erreur de communication RMI survient.
     */
    String extractText(String imagePath) throws RemoteException;
}
