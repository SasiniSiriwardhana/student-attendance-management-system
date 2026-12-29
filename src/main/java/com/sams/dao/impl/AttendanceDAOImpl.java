package com.sams.dao.impl;

import com.sams.dao.AttendanceDAO;
import com.sams.entity.Attendance;
import com.sams.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import java.time.LocalDate;
import java.util.List;

public class AttendanceDAOImpl extends GenericDAOImpl<Attendance, Integer> implements AttendanceDAO {
    public AttendanceDAOImpl() {
        super(Attendance.class);
    }

    @Override
    public List<Attendance> findByClassId(int classId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Attendance a WHERE a.classSchedule.classId = :classId",
                    Attendance.class)
                    .setParameter("classId", classId)
                    .list();
        }
    }

    @Override
    public Attendance findByClassAndStudent(int classId, int studentId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Attendance a WHERE a.classSchedule.classId = :classId AND a.student.studentId = :studentId",
                    Attendance.class)
                    .setParameter("classId", classId)
                    .setParameter("studentId", studentId)
                    .uniqueResult();
        }
    }

    @Override
    public void saveOrUpdateBatch(List<Attendance> records) {
        Transaction transaction = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            for (Attendance att : records) {
                Attendance existing = session.createQuery(
                        "FROM Attendance a WHERE a.classSchedule.classId = :classId AND a.student.studentId = :studentId",
                        Attendance.class)
                        .setParameter("classId", att.getClassSchedule().getClassId())
                        .setParameter("studentId", att.getStudent().getStudentId())
                        .uniqueResult();
                if (existing != null) {
                    existing.setStatus(att.getStatus());
                    existing.setRemarks(att.getRemarks());
                    session.merge(existing);
                } else {
                    session.persist(att);
                }
            }
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) transaction.rollback();
            throw new RuntimeException("Failed to save attendance records: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Attendance> findFiltered(Integer studentId, Integer courseId, LocalDate fromDate, LocalDate toDate) {
        StringBuilder hql = new StringBuilder("FROM Attendance a WHERE 1=1");
        if (studentId != null) {
            hql.append(" AND a.student.studentId = :studentId");
        }
        if (courseId != null) {
            hql.append(" AND a.classSchedule.course.courseId = :courseId");
        }
        if (fromDate != null) {
            hql.append(" AND a.classSchedule.classDate >= :fromDate");
        }
        if (toDate != null) {
            hql.append(" AND a.classSchedule.classDate <= :toDate");
        }
        hql.append(" ORDER BY a.classSchedule.classDate DESC, a.student.name ASC");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Attendance> query = session.createQuery(hql.toString(), Attendance.class);
            if (studentId != null) query.setParameter("studentId", studentId);
            if (courseId != null) query.setParameter("courseId", courseId);
            if (fromDate != null) query.setParameter("fromDate", fromDate);
            if (toDate != null) query.setParameter("toDate", toDate);
            return query.list();
        }
    }
}
