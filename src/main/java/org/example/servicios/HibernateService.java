package org.example.servicios;

import org.example.entidades.Cita;
import org.example.entidades.Cliente;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.math.BigDecimal;
import java.util.List;

public class HibernateService implements AutoCloseable {

    private final SessionFactory sessionFactory;

    public HibernateService() {
        this.sessionFactory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
    }

    public int guardarClienteConCitas(Cliente cliente) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            try {
                session.persist(cliente);
                tx.commit();
                return cliente.getId();
            } catch (RuntimeException e) {
                tx.rollback();
                throw e;
            }
        }
    }
    public Cliente buscarFichaCompleta(int id) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            "select distinct c from Cliente c left join fetch c.citas where c.id = :id", Cliente.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }

    @Override
    public void close() {
        sessionFactory.close();
    }
}