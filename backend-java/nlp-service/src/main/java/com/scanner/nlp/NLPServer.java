package com.scanner.nlp;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

/**
 * Classe principale pour démarrer le serveur RMI du service NLP.
 * Elle rend l'implémentation du service disponible pour les clients RMI.
 */
public class NLPServer {

    private static final int RMI_PORT = 1101;
    private static final String SERVICE_NAME = "NLPService";

    public static void main(String[] args) {
        try {
            System.out.println("🚀 Démarrage du NLP Service...");
            
            // Démarrer le registre RMI sur le port spécifié
            LocateRegistry.createRegistry(RMI_PORT);
            System.out.println("📡 Registre RMI démarré sur le port " + RMI_PORT);

            // Créer une instance de l'implémentation du service
            NLPServiceImpl service = new NLPServiceImpl();

            // Lier le service au registre RMI
            String bindUrl = "//localhost:" + RMI_PORT + "/" + SERVICE_NAME;
            Naming.rebind(bindUrl, service);
            
            System.out.println("✅ " + SERVICE_NAME + " est enregistré et prêt à l'emploi !");
            System.out.println("🔗 URL du service : " + bindUrl);
            System.out.println("🧠 Extraction de champs: date, montant, email, téléphone, numéro facture");

            // Garder le serveur en vie indéfiniment
            System.out.println("⏳ Serveur en attente de connexions...");
            Thread.sleep(Long.MAX_VALUE);

        } catch (Exception e) {
            System.err.println("❌ Erreur lors du démarrage du serveur NLP: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
