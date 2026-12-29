package com.sams.util;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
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
            System.err.println("Initial SessionFactory creation failed." + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}
