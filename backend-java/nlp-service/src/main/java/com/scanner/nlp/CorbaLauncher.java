package com.scanner.nlp;

/**
 * Launcher class that sets all necessary system properties BEFORE any CORBA
 * classes are loaded, then delegates to CorbaServer.
 * This is necessary because GMBAL reads system properties at class load time.
 */
public class CorbaLauncher {

    // Static initializer runs BEFORE any other code
    static {
        // CRITICAL: Set GMBAL/JMX disable flags before ANY CORBA classes are loaded
        System.setProperty("org.glassfish.gmbal.no.jmx", "true");
        System.setProperty("org.glassfish.gmbal.noJMX", "true");
        System.setProperty("org.glassfish.gmbal.skipJMX", "true");
        System.setProperty("com.sun.corba.ee.ORBDisableJmx", "true");
        System.setProperty("glassfish.corba.ORBDisableJmx", "true");
        System.setProperty("glassfish.gmbal.noJMX", "true");

        // Replace GMBAL ManagedObjectManagerFactory with a noop implementation
        System.setProperty("org.glassfish.gmbal.ManagedObjectManagerFactory.class",
                "org.glassfish.gmbal.GmbalMOMFactory");
    }

    public static void main(String[] args) {
        // Now it's safe to load CORBA classes
        CorbaServer.main(args);
    }
}
