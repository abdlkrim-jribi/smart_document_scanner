package com.scanner.storage;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

/**
 * Classe principale pour démarrer le serveur RMI du service de stockage.
 * Elle rend l'implémentation du service disponible pour les clients RMI.
 */
public class StorageServer {

    private static final int RMI_PORT = 1102;
    private static final String SERVICE_NAME = "StorageService";

    public static void main(String[] args) {
        try {
            System.out.println("🚀 Démarrage du Storage Service...");
            
            // Démarrer le registre RMI sur le port spécifié
            LocateRegistry.createRegistry(RMI_PORT);
            System.out.println("📡 Registre RMI démarré sur le port " + RMI_PORT);

            // Créer une instance de l'implémentation du service
            StorageServiceImpl service = new StorageServiceImpl();

            // Lier le service au registre RMI
            String bindUrl = "//localhost:" + RMI_PORT + "/" + SERVICE_NAME;
            Naming.rebind(bindUrl, service);
            
            System.out.println("✅ " + SERVICE_NAME + " est enregistré et prêt à l'emploi !");
            System.out.println("🔗 URL du service : " + bindUrl);
            System.out.println("💾 Mode de stockage: Mémoire (HashMap)");
            System.out.println("⚠️  Note: Les données seront perdues au redémarrage");

            // Garder le serveur en vie indéfiniment
            System.out.println("⏳ Serveur en attente de connexions...");
            Thread.sleep(Long.MAX_VALUE);

        } catch (Exception e) {
            System.err.println("❌ Erreur lors du démarrage du serveur Storage: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
