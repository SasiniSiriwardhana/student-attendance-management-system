package com.sams.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import java.util.logging.Level;
import java.util.logging.Logger;

public class HibernateUtil {
    private static final Logger LOGGER = Logger.getLogger(HibernateUtil.class.getName());
    private static final SessionFactory sessionFactory;

    static {
        try {
            Configuration configuration = new Configuration().configure();

            String envUrl = System.getenv("SAMS_DB_URL");
            if (envUrl != null && !envUrl.isBlank()) {
                configuration.setProperty("hibernate.connection.url", envUrl);
            }
            String envUser = System.getenv("SAMS_DB_USER");
            if (envUser != null && !envUser.isBlank()) {
                configuration.setProperty("hibernate.connection.username", envUser);
            }
            String envPassword = System.getenv("SAMS_DB_PASSWORD");
            if (envPassword != null) {
                configuration.setProperty("hibernate.connection.password", envPassword);
            }

            sessionFactory = configuration.buildSessionFactory();
        } catch (Throwable ex) {
            LOGGER.log(Level.SEVERE, "Initial SessionFactory creation failed.", ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    private HibernateUtil() {}

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}
