package com.scanner.translator;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Implémentation du service de traduction.
 * Cette version utilise une traduction simulée (mock) pour la démonstration.
 * 
 * TODO: Phase 2 - Intégrer l'API Google Translate ou DeepL pour une vraie traduction.
 */
public class TranslatorServiceImpl extends UnicastRemoteObject implements TranslatorService {

    private static final String[] SUPPORTED_LANGUAGES = {"fr", "en", "es", "de", "it", "pt", "ar", "zh"};

    /**
     * Constructeur qui exporte l'objet distant.
     *
     * @throws RemoteException si une erreur RMI survient lors de l'exportation.
     */
    public TranslatorServiceImpl() throws RemoteException {
        super();
        System.out.println("🌐 TranslatorServiceImpl initialisé (mode simulation)");
    }

    /**
     * Traduit un texte vers la langue cible.
     * Note: Cette implémentation est une simulation pour la démonstration académique.
     *
     * @param text Le texte à traduire.
     * @param targetLanguage Le code de la langue cible.
     * @return Le texte avec un préfixe de traduction simulée.
     * @throws RemoteException si une erreur de communication survient.
     */
    @Override
    public String translate(String text, String targetLanguage) throws RemoteException {
        System.out.println("🔄 Traduction demandée vers '" + targetLanguage + "'");
        
        if (text == null || text.isEmpty()) {
            System.err.println("❌ Texte vide ou null reçu");
            return "";
        }
        
        // Vérifier si la langue est supportée
        boolean languageSupported = false;
        for (String lang : SUPPORTED_LANGUAGES) {
            if (lang.equalsIgnoreCase(targetLanguage)) {
                languageSupported = true;
                break;
            }
        }
        
        if (!languageSupported) {
            System.out.println("⚠️ Langue non supportée: " + targetLanguage + ", utilisation de 'en' par défaut");
            targetLanguage = "en";
        }
        
        // Simulation de traduction - préfixe le texte avec un marqueur de langue
        // TODO: Phase 2 - Remplacer par un appel à Google Translate API
        // Exemple: TranslateOptions options = TranslateOptions.getDefaultInstance();
        //          Translate translate = options.getService();
        //          Translation translation = translate.translate(text, Translate.TranslateOption.targetLanguage(targetLanguage));
        //          return translation.getTranslatedText();
        
        String translatedText = "[TRANSLATED to " + targetLanguage.toUpperCase() + "] " + text;
        
        System.out.println("✅ Traduction simulée effectuée avec succès");
        return translatedText;
    }

    /**
     * Retourne la liste des langues supportées par le service.
     *
     * @return Tableau des codes de langues.
     * @throws RemoteException si une erreur de communication survient.
     */
    @Override
    public String[] getSupportedLanguages() throws RemoteException {
        System.out.println("📋 Liste des langues supportées demandée");
        return SUPPORTED_LANGUAGES.clone();
    }
}
