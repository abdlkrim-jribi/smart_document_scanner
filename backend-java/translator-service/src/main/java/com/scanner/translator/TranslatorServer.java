package com.scanner.translator;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

/**
 * Classe principale pour démarrer le serveur RMI du service de traduction.
 * Elle rend l'implémentation du service disponible pour les clients RMI.
 */
public class TranslatorServer {

    private static final int RMI_PORT = 1100;
    private static final String SERVICE_NAME = "TranslatorService";

    public static void main(String[] args) {
        try {
            System.out.println("🚀 Démarrage du Translator Service...");
            
            // Démarrer le registre RMI sur le port spécifié
            LocateRegistry.createRegistry(RMI_PORT);
            System.out.println("📡 Registre RMI démarré sur le port " + RMI_PORT);

            // Créer une instance de l'implémentation du service
            TranslatorServiceImpl service = new TranslatorServiceImpl();

            // Lier le service au registre RMI
            String bindUrl = "//localhost:" + RMI_PORT + "/" + SERVICE_NAME;
            Naming.rebind(bindUrl, service);
            
            System.out.println("✅ " + SERVICE_NAME + " est enregistré et prêt à l'emploi !");
            System.out.println("🔗 URL du service : " + bindUrl);
            System.out.println("🌐 Langues supportées : fr, en, es, de, it, pt, ar, zh");

            // Garder le serveur en vie indéfiniment
            System.out.println("⏳ Serveur en attente de connexions...");
            Thread.sleep(Long.MAX_VALUE);

        } catch (Exception e) {
            System.err.println("❌ Erreur lors du démarrage du serveur Translator: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
