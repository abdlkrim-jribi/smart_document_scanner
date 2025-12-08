package com.scanner.nlp;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interface RMI pour le service de traitement du langage naturel (NLP).
 * Permet d'analyser le texte des documents et d'extraire les champs structurés.
 */
public interface NLPService extends Remote {
    
    /**
     * Analyse un document texte et extrait les informations structurées.
     * Identifie le type de document et extrait les champs pertinents
     * (dates, montants, emails, numéros de téléphone, etc.).
     *
     * @param text Le texte du document à analyser.
     * @return Une chaîne JSON contenant le type de document et les champs extraits.
     * @throws RemoteException si une erreur de communication RMI survient.
     */
    String analyzeDocument(String text) throws RemoteException;
}
