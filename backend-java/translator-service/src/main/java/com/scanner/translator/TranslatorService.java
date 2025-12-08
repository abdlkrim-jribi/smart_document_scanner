package com.scanner.translator;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interface RMI pour le service de traduction de texte.
 * Permet de traduire le texte extrait des documents vers différentes langues.
 */
public interface TranslatorService extends Remote {
    
    /**
     * Traduit un texte vers la langue cible spécifiée.
     *
     * @param text Le texte à traduire.
     * @param targetLanguage Le code de la langue cible (ex: "fr", "en", "es").
     * @return Le texte traduit.
     * @throws RemoteException si une erreur de communication RMI survient.
     */
    String translate(String text, String targetLanguage) throws RemoteException;
    
    /**
     * Retourne la liste des langues supportées.
     *
     * @return Un tableau des codes de langues supportées.
     * @throws RemoteException si une erreur de communication RMI survient.
     */
    String[] getSupportedLanguages() throws RemoteException;
}
