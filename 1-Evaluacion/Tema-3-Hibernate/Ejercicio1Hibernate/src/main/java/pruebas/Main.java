package pruebas;

import controlador.HibernateUtil;
import modelo.Usuario;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

/**
 * Main de pruebas para practicar en clase con Hibernate
 * (sesiones, transacciones, CRUD y consultas HQL) sin pasar por las vistas.
 */
public class Main {

    public static void main(String[] args) {
        SessionFactory sf = HibernateUtil.getSessionFactory();
        Transaction t = null;
        try(Session s = sf.openSession()){
            Usuario u1 = new Usuario("0000001");
            t = s.beginTransaction();
            s.persist(u1);
            t.commit();
        }

        
    }
}
