package com.sams.dao.impl;

import com.sams.dao.ClassScheduleDAO;
import com.sams.entity.ClassSchedule;
import com.sams.util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

public class ClassScheduleDAOImpl extends GenericDAOImpl<ClassSchedule, Integer> implements ClassScheduleDAO {
    public ClassScheduleDAOImpl() {
        super(ClassSchedule.class);
    }

    @Override
    public List<ClassSchedule> findByLecturerId(int lecturerId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM ClassSchedule cs WHERE cs.lecturer.lecturerId = :lecturerId ORDER BY cs.classDate DESC, cs.startTime ASC",
                    ClassSchedule.class)
                    .setParameter("lecturerId", lecturerId)
                    .list();
        }
    }
}
