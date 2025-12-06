package com.scanner.ocr;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;

import java.io.File;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Implémentation du service de reconnaissance optique de caractères (OCR) utilisant Tesseract.
 */
public class OCRServiceImpl extends UnicastRemoteObject implements OCRService {

    private final ITesseract tesseract;

    /**
     * Constructeur qui initialise l'instance Tesseract.
     *
     * @throws RemoteException si une erreur RMI survient lors de l'exportation de l'objet.
     */
    public OCRServiceImpl() throws RemoteException {
        super();
        this.tesseract = new Tesseract();
        // Assurez-vous que le dossier 'tessdata' contenant les fichiers de langue (.traineddata)
        // est présent dans le répertoire d'exécution du service.
        // Ex: ./tessdata/eng.traineddata
        tesseract.setDatapath("./tessdata");
        tesseract.setLanguage("eng"); // Langue anglaise
        System.out.println("🤖 Tesseract initialisé avec la langue 'eng'.");
    }

    /**
     * Extrait le texte d'une image.
     *
     * @param imagePath Le chemin vers l'image.
     * @return Le texte extrait.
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
            String result = tesseract.doOCR(imageFile);
            System.out.println("✅ Texte extrait avec succès.");
            // TODO: Appeler le service de traduction via RMI ici si nécessaire.
            // Ex: String translatedText = callTranslatorService(result, "fr");
            return result;
        } catch (TesseractException e) {
            System.err.println("❌ Erreur lors de l'extraction de texte avec Tesseract: " + e.getMessage());
            return "Erreur OCR: " + e.getMessage();
        }
    }
}
