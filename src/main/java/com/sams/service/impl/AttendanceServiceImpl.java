package com.sams.service.impl;

import com.sams.dao.AttendanceDAO;
import com.sams.dao.impl.AttendanceDAOImpl;
import com.sams.entity.Attendance;
import com.sams.service.AttendanceService;
import java.time.LocalDate;
import java.util.List;

public class AttendanceServiceImpl implements AttendanceService {
    private final AttendanceDAO attendanceDAO;

    public AttendanceServiceImpl() {
        this.attendanceDAO = new AttendanceDAOImpl();
    }

    public AttendanceServiceImpl(AttendanceDAO attendanceDAO) {
        this.attendanceDAO = attendanceDAO;
    }

    @Override public void addAttendance(Attendance attendance) { attendanceDAO.save(attendance); }
    @Override public void updateAttendance(Attendance attendance) { attendanceDAO.update(attendance); }
    @Override public void deleteAttendance(int id) { attendanceDAO.delete(id); }
    @Override public Attendance getAttendanceById(int id) { return attendanceDAO.findById(id); }
    @Override public List<Attendance> getAttendanceByClassId(int classId) { return attendanceDAO.findByClassId(classId); }
    @Override public Attendance getAttendanceByClassAndStudent(int classId, int studentId) { return attendanceDAO.findByClassAndStudent(classId, studentId); }
    @Override public void saveOrUpdateBatch(List<Attendance> records) { attendanceDAO.saveOrUpdateBatch(records); }
    @Override public List<Attendance> getFilteredAttendance(Integer studentId, Integer courseId, LocalDate fromDate, LocalDate toDate) {
        return attendanceDAO.findFiltered(studentId, courseId, fromDate, toDate);
    }

    @Override
    public double calculateAttendancePercentage(List<Attendance> records) {
        if (records == null || records.isEmpty()) {
            return 0.0;
        }
        long attended = records.stream()
                .filter(a -> {
                    String s = a.getStatus();
                    return "PRESENT".equalsIgnoreCase(s) || "LATE".equalsIgnoreCase(s) || "EXCUSED".equalsIgnoreCase(s);
                })
                .count();
        return (attended * 100.0) / records.size();
    }

    @Override public List<Attendance> getAllAttendances() { return attendanceDAO.findAll(); }
}
