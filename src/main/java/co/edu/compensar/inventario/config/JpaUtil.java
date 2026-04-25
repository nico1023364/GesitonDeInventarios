package co.edu.compensar.inventario.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

/**
 * Singleton para acceder al EntityManagerFactory definido en persistence.xml.
 * Como Tomcat NO es un servidor de aplicaciones Java EE completo,
 * gestionamos JPA en modo RESOURCE_LOCAL manualmente.
 */
public class JpaUtil {

    private static final String PU_NAME = "inventarioPU";
    private static EntityManagerFactory emf;

    static {
        try {
            emf = Persistence.createEntityManagerFactory(PU_NAME);
        } catch (Throwable ex) {
            System.err.println("Error inicializando EntityManagerFactory: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    private JpaUtil() {}

    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }

    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}
