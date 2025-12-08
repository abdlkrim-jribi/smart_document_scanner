package com.scanner.ocr;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import java.io.File;
import java.rmi.Naming;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Implémentation du service de reconnaissance optique de caractères (OCR)
 * utilisant Tesseract.
 * Ce service fait partie de la chaîne de traitement: OCR → Translator → NLP →
 * Storage.
 */
public class OCRServiceImpl extends UnicastRemoteObject implements OCRService {

    private static final String TRANSLATOR_SERVICE_URL = "//localhost:1100/TranslatorService";
    private static final String NLP_SERVICE_URL = "//localhost:1101/NLPService";
    private static final String STORAGE_SERVICE_URL = "//localhost:1102/StorageService";

    private final ITesseract tesseract;

    /**
     * Constructeur qui initialise l'instance Tesseract.
     *
     * @throws RemoteException si une erreur RMI survient lors de l'exportation de
     *                         l'objet.
     */
    public OCRServiceImpl() throws RemoteException {
        super();
        this.tesseract = new Tesseract();

        // Auto-detect tessdata path with multiple fallback options
        String tessdataPath = findTessdataPath();
        if (tessdataPath == null) {
            System.err.println("❌ ERREUR CRITIQUE: Impossible de trouver le dossier tessdata!");
            System.err.println("   Veuillez installer Tesseract OCR ou définir TESSDATA_PREFIX.");
            System.err.println("   Emplacements vérifiés:");
            System.err.println("   - ./tessdata (local project folder - RECOMMENDED)");
            System.err.println("   - Variable d'environnement TESSDATA_PREFIX");
            System.err.println("   - C:\\Program Files\\Tesseract-OCR\\tessdata");
            throw new RemoteException(
                    "Cannot find tessdata directory. Please install Tesseract OCR or set TESSDATA_PREFIX environment variable.");
        }

        tesseract.setDatapath(tessdataPath);
        tesseract.setLanguage("eng"); // Langue anglaise
        System.out.println("🤖 Tesseract initialisé avec la langue 'eng'.");
        System.out.println("📂 Tessdata path: " + tessdataPath);
        System.out.println("🔗 Chaîne de services: OCR → Translator → NLP → Storage");
    }

    /**
     * Trouve le chemin vers le dossier tessdata en vérifiant plusieurs
     * emplacements.
     * Ordre de priorité:
     * 1. Variable d'environnement TESSDATA_PREFIX
     * 2. Installation Windows par défaut (C:\Program Files\Tesseract-OCR\tessdata)
     * 3. Dossier local ./tessdata
     *
     * @return Le chemin vers tessdata si trouvé, null sinon.
     */
    private String findTessdataPath() {
        String[] candidates = {
                // Priority 1: Local tessdata in current directory (where we downloaded the
                // file)
                System.getProperty("user.dir") + File.separator + "tessdata",
                ".\\tessdata",
                "./tessdata",
                // Priority 2: Environment variable
                System.getenv("TESSDATA_PREFIX"),
                // Priority 3: Standard Windows installations
                "C:\\Program Files\\Tesseract-OCR\\tessdata",
                "C:\\Program Files (x86)\\Tesseract-OCR\\tessdata"
        };

        for (String path : candidates) {
            if (path != null && !path.isEmpty()) {
                File tessdataDir = new File(path);
                File engTrainedData = new File(path, "eng.traineddata");

                if (tessdataDir.exists() && tessdataDir.isDirectory() && engTrainedData.exists()) {
                    System.out.println("✅ Tessdata trouvé: " + path);
                    return path;
                }
            }
        }

        return null;
    }

    /**
     * Extrait le texte d'une image et active la chaîne de traitement complète.
     *
     * @param imagePath Le chemin vers l'image.
     * @return Le texte extrait (ou traduit si le service est disponible).
     * @throws RemoteException si une erreur de communication RMI survient.
     */
    @Override
    public String extractText(String imagePath) throws RemoteException {
        System.out.println("🔍 Début de l'extraction de texte pour : " + imagePath);
        try {
            File imageFile = new File(imagePath);
            if (!imageFile.exists()) {
                System.err.println("❌ Fichier image non trouvé : " + imagePath);
                return "Erreur: Fichier image non trouvé.";
            }

            // Étape 1: Extraction OCR
            String ocrText = tesseract.doOCR(imageFile);
            System.out.println("✅ Texte OCR extrait avec succès (" + ocrText.length() + " caractères)");

            // Étape 2-4: Appeler la chaîne de services (Translator → NLP → Storage)
            String processedText = processServiceChain(ocrText, imagePath);

            return processedText;

        } catch (TesseractException e) {
            System.err.println("❌ Erreur lors de l'extraction de texte avec Tesseract: " + e.getMessage());
            return "Erreur OCR: " + e.getMessage();
        }
    }

    /**
     * Appelle la chaîne de services: Translator → NLP → Storage.
     * Si un service échoue, retourne le résultat partiel disponible.
     *
     * @param ocrText   Le texte extrait par OCR.
     * @param imagePath Le chemin de l'image originale.
     * @return Le texte traité (traduit si possible).
     */
    private String processServiceChain(String ocrText, String imagePath) {
        String currentText = ocrText;
        String nlpAnalysis = "{}";

        // Étape 2: Appeler le service de traduction via RMI
        try {
            System.out.println("🌐 Appel du service de traduction...");
            Remote translatorRemote = Naming.lookup(TRANSLATOR_SERVICE_URL);

            // Utiliser la réflexion pour appeler la méthode translate
            java.lang.reflect.Method translateMethod = translatorRemote.getClass()
                    .getMethod("translate", String.class, String.class);
            currentText = (String) translateMethod.invoke(translatorRemote, ocrText, "fr");

            System.out.println("✅ Traduction effectuée avec succès");
        } catch (Exception e) {
            System.err.println("⚠️ Service de traduction indisponible: " + e.getMessage());
            System.out.println("   Continuation avec le texte OCR original...");
        }

        // Étape 3: Appeler le service NLP via RMI
        try {
            System.out.println("🧠 Appel du service NLP...");
            Remote nlpRemote = Naming.lookup(NLP_SERVICE_URL);

            // Utiliser la réflexion pour appeler la méthode analyzeDocument
            java.lang.reflect.Method analyzeMethod = nlpRemote.getClass()
                    .getMethod("analyzeDocument", String.class);
            nlpAnalysis = (String) analyzeMethod.invoke(nlpRemote, currentText);

            System.out.println("✅ Analyse NLP effectuée avec succès");
        } catch (Exception e) {
            System.err.println("⚠️ Service NLP indisponible: " + e.getMessage());
            System.out.println("   Continuation sans analyse NLP...");
        }

        // Étape 4: Appeler le service de stockage via RMI
        try {
            System.out.println("💾 Appel du service de stockage...");
            Remote storageRemote = Naming.lookup(STORAGE_SERVICE_URL);

            // Utiliser la réflexion pour appeler la méthode saveDocument
            java.lang.reflect.Method saveMethod = storageRemote.getClass()
                    .getMethod("saveDocument", String.class, String.class, String.class);
            String saveResult = (String) saveMethod.invoke(storageRemote, currentText, imagePath, nlpAnalysis);

            System.out.println("✅ Document sauvegardé: " + saveResult);
        } catch (Exception e) {
            System.err.println("⚠️ Service de stockage indisponible: " + e.getMessage());
            System.out.println("   Le document n'a pas été sauvegardé.");
        }

        System.out.println("🏁 Chaîne de traitement terminée");
        return currentText;
    }
}
