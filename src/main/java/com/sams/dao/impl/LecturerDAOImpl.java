package com.sams.dao.impl;

import com.sams.dao.LecturerDAO;
import com.sams.entity.Lecturer;
import com.sams.util.HibernateUtil;
import org.hibernate.Session;

public class LecturerDAOImpl extends GenericDAOImpl<Lecturer, Integer> implements LecturerDAO {
    public LecturerDAOImpl() {
        super(Lecturer.class);
    }

    @Override
    public Lecturer findByUserId(int userId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Lecturer l WHERE l.user.userId = :userId", Lecturer.class)
                    .setParameter("userId", userId)
                    .uniqueResult();
        }
    }
}
