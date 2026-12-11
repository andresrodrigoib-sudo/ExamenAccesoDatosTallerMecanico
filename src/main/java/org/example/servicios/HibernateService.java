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

    @Override
    public void close() {
        sessionFactory.close();
    }
}