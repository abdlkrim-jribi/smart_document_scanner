package com.scanner.nlp;

import org.omg.CORBA.ORB;
import org.omg.CosNaming.NamingContextExt;
import org.omg.CosNaming.NamingContextExtHelper;
import NLP.TextAnalyzer;
import NLP.TextAnalyzerHelper;
import java.util.Properties;

public class CorbaClient {
    private TextAnalyzer textAnalyzer;

    public CorbaClient() {
        try {
            // Initialize the ORB
            String[] args = {};
            Properties props = new Properties();

            // In a real scenario, you'd configure the ORB to point to the NameService
            // For this example, we assume local or configure via props
            // props.put("org.omg.CORBA.ORBInitialPort", "1050");
            // props.put("org.omg.CORBA.ORBInitialHost", "localhost");

            ORB orb = ORB.init(args, props);

            // BRIDGE MODE: Read IOR from shared file
            java.nio.file.Path iorPath = java.nio.file.Path.of("nlp_ior.txt");
            if (java.nio.file.Files.exists(iorPath)) {
                String ior = java.nio.file.Files.readString(iorPath).trim();
                System.out.println("CorbaClient: Found IOR file. Connecting...");
                org.omg.CORBA.Object objRef = orb.string_to_object(ior);
                textAnalyzer = TextAnalyzerHelper.narrow(objRef);
            } else {
                System.err.println("CorbaClient: IOR file not found. Is CorbaServer running?");
            }

        } catch (Exception e) {
            System.err.println("CORBA Client exception: " + e);
            e.printStackTrace();
        }
    }

    public String analyzeText(String text) {
        if (textAnalyzer != null) {
            try {
                return textAnalyzer.analyze(text);
            } catch (Exception e) {
                return "Error calling CORBA service: " + e.getMessage();
            }
        }
        return "CORBA Service unavailable";
    }

    public static void main(String[] args) {
        CorbaClient client = new CorbaClient();
        String result = client.analyzeText("Hello from Java Client!");
        System.out.println("Result from Bridge: " + result);
    }
}
