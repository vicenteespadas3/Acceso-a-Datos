package controlador;

import org.hibernate.HibernateException;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {

    private static final SessionFactory sessionFactory;
// Este bloque se ejecuta una única vez, al cargar la clase

    static {
        try {
// configure() busca hibernate.cfg.xml en src/main/resources
            sessionFactory = new Configuration().configure().buildSessionFactory();
        } catch (HibernateException ex) {
            System.err.println("Fallo al crear la SessionFactory. "
                    + ex.getLocalizedMessage());
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
// Llamar al cerrar la aplicación

    public static void shutdown() {
        sessionFactory.close();
    }
}
