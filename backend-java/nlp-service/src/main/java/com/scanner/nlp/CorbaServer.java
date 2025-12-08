package com.scanner.nlp;

import org.omg.CORBA.ORB;
import org.omg.PortableServer.POA;
import org.omg.PortableServer.POAHelper;
import NLP.TextAnalyzer;
import NLP.TextAnalyzerHelper;

public class CorbaServer {

    public static void main(String[] args) {
        // CRITICAL: Set GMBAL/JMX disable flags BEFORE any CORBA classes are loaded
        // This is required for Java 17+ compatibility with Glassfish CORBA
        System.setProperty("org.glassfish.gmbal.no.jmx", "true");
        System.setProperty("org.glassfish.gmbal.noJMX", "true");
        System.setProperty("org.glassfish.gmbal.skipJMX", "true");
        System.setProperty("com.sun.corba.ee.ORBDisableJmx", "true");
        System.setProperty("glassfish.corba.ORBDisableJmx", "true");

        try {
            // create and initialize the ORB
            // Use port 1050 for NameService to avoid conflict
            java.util.Properties props = new java.util.Properties();
            props.put("org.omg.CORBA.ORBInitialPort", "1050");
            props.put("org.omg.CORBA.ORBInitialHost", "localhost");

            // Exhaustive JMX disable
            props.put("com.sun.corba.ee.ORBDisableJmx", "true");
            props.put("glassfish.corba.ORBDisableJmx", "true");
            props.put("org.glassfish.gmbal.noJMX", "true");
            props.put("org.glassfish.gmbal.skipJMX", "true");
            props.put("glassfish.gmbal.noJMX", "true");
            // Disable GMBAL completely to avoid Java 9+ reflection issues
            props.put("org.glassfish.gmbal.ManagedObjectManagerFactory",
                    "org.glassfish.gmbal.impl.NoopManagedObjectManagerFactory");

            ORB orb = ORB.init(args, props);

            // get reference to rootpoa and activate the POAManager
            POA rootpoa = POAHelper.narrow(orb.resolve_initial_references("RootPOA"));
            rootpoa.the_POAManager().activate();

            // create servant and register it with the ORB
            TextAnalyzerImpl textAnalyzerImpl = new TextAnalyzerImpl();

            // get object reference from the servant
            org.omg.CORBA.Object ref = rootpoa.servant_to_reference(textAnalyzerImpl);
            TextAnalyzer href = TextAnalyzerHelper.narrow(ref);

            // For this bridge, we will just print the IOR so the client can use it directly
            String ior = orb.object_to_string(href);
            System.out.println("CORBA SERVER READY.");
            System.out.println("IOR:" + ior);

            // Write IOR to file for Client to read (shared file mechanism)
            java.nio.file.Files.writeString(java.nio.file.Path.of("nlp_ior.txt"), ior);

            // wait for invocations from clients
            System.out.println("CorbaServer waiting for requests...");
            orb.run();
        } catch (Exception e) {
            System.err.println("ERROR: " + e);
            e.printStackTrace(System.out);
        }
    }
}
