package com.scanner.nlp;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Implémentation du service NLP utilisant des expressions régulières
 * pour l'extraction de champs structurés à partir du texte des documents.
 */
public class NLPServiceImpl extends UnicastRemoteObject implements NLPService {

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    // Patterns regex pour l'extraction de champs
    private static final Pattern DATE_PATTERN = Pattern.compile(
            "(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})|(\\d{4}[/-]\\d{1,2}[/-]\\d{1,2})");

    private static final Pattern AMOUNT_PATTERN = Pattern.compile(
            "([\\$€£])\\s?(\\d+[,.]?\\d*)");

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "([a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,})");

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "(\\+?\\d{1,3}[-.\\s]?)?(\\(?\\d{2,3}\\)?[-.\\s]?)(\\d{3}[-.\\s]?\\d{2}[-.\\s]?\\d{2}|\\d{3}[-.\\s]?\\d{4})");

    private static final Pattern INVOICE_NUMBER_PATTERN = Pattern.compile(
            "(?i)(facture|invoice|inv)[\\s#:]*([A-Z0-9-]+)");

    /**
     * Constructeur qui exporte l'objet distant.
     *
     * @throws RemoteException si une erreur RMI survient lors de l'exportation.
     */
    public NLPServiceImpl() throws RemoteException {
        super();
        System.out.println("🧠 NLPServiceImpl initialisé avec extraction par regex");
    }

    /**
     * Analyse un document et extrait les informations structurées.
     *
     * @param text Le texte du document à analyser.
     * @return JSON contenant le type de document et les champs extraits.
     * @throws RemoteException si une erreur de communication survient.
     */
    @Override
    public String analyzeDocument(String text) throws RemoteException {
        System.out.println("📝 Analyse de document demandée (" + text.length() + " caractères)");

        // CORBA Integration: Call Python Service
        try {
            CorbaClient corbaClient = new CorbaClient();
            String corbaResult = corbaClient.analyzeText(text);
            System.out.println("🐍 Python CORBA Result: " + corbaResult);
        } catch (Exception e) {
            System.err.println("⚠️ Could not call CORBA service: " + e.getMessage());
        }

        if (text == null || text.isEmpty()) {
            System.err.println("❌ Texte vide ou null reçu");
            return gson.toJson(Map.of("error", "Empty or null text"));
        }

        Map<String, Object> result = new HashMap<>();

        // Classification du type de document
        String documentType = classifyDocument(text);
        result.put("type", documentType);
        System.out.println("📋 Type de document identifié: " + documentType);

        // Extraction des champs
        Map<String, Object> fields = extractFields(text);
        result.put("fields", fields);

        System.out.println("✅ Analyse terminée - " + fields.size() + " champs extraits");

        return gson.toJson(result);
    }

    /**
     * Classifie le type de document basé sur les mots-clés présents.
     *
     * @param text Le texte du document.
     * @return Le type de document identifié.
     */
    private String classifyDocument(String text) {
        String upperText = text.toUpperCase();

        if (upperText.contains("INVOICE") || upperText.contains("FACTURE")) {
            return "invoice";
        } else if (upperText.contains("RECEIPT") || upperText.contains("REÇU") || upperText.contains("TICKET")) {
            return "receipt";
        } else if (upperText.contains("CONTRACT") || upperText.contains("CONTRAT") || upperText.contains("AGREEMENT")) {
            return "contract";
        } else if (upperText.contains("RESUME") || upperText.contains("CV") || upperText.contains("CURRICULUM")) {
            return "resume";
        } else if (upperText.contains("LETTER") || upperText.contains("LETTRE") || upperText.contains("DEAR")) {
            return "letter";
        } else {
            return "unknown";
        }
    }

    /**
     * Extrait les champs structurés du texte à l'aide d'expressions régulières.
     *
     * @param text Le texte du document.
     * @return Map contenant les champs extraits.
     */
    private Map<String, Object> extractFields(String text) {
        Map<String, Object> fields = new HashMap<>();

        // Extraction des dates
        Matcher dateMatcher = DATE_PATTERN.matcher(text);
        if (dateMatcher.find()) {
            String date = dateMatcher.group();
            fields.put("date", date);
            System.out.println("   📅 Date trouvée: " + date);
        }

        // Extraction des montants
        Matcher amountMatcher = AMOUNT_PATTERN.matcher(text);
        if (amountMatcher.find()) {
            String currency = amountMatcher.group(1);
            String amount = amountMatcher.group(2);
            fields.put("amount", amount);
            fields.put("currency", currency);
            System.out.println("   💰 Montant trouvé: " + currency + amount);
        }

        // Extraction des emails
        Matcher emailMatcher = EMAIL_PATTERN.matcher(text);
        if (emailMatcher.find()) {
            String email = emailMatcher.group();
            fields.put("email", email);
            System.out.println("   📧 Email trouvé: " + email);
        }

        // Extraction des numéros de téléphone
        Matcher phoneMatcher = PHONE_PATTERN.matcher(text);
        if (phoneMatcher.find()) {
            String phone = phoneMatcher.group().trim();
            fields.put("phone", phone);
            System.out.println("   📞 Téléphone trouvé: " + phone);
        }

        // Extraction du numéro de facture
        Matcher invoiceMatcher = INVOICE_NUMBER_PATTERN.matcher(text);
        if (invoiceMatcher.find()) {
            String invoiceNumber = invoiceMatcher.group(2);
            fields.put("invoiceNumber", invoiceNumber);
            System.out.println("   🔢 Numéro de facture trouvé: " + invoiceNumber);
        }

        return fields;
    }
}
