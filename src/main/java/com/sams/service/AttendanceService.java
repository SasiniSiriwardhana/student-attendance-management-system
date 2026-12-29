package com.sams.service;

import com.sams.entity.Attendance;
import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    void addAttendance(Attendance attendance);
    void updateAttendance(Attendance attendance);
    void deleteAttendance(int id);
    Attendance getAttendanceById(int id);
    List<Attendance> getAttendanceByClassId(int classId);
    Attendance getAttendanceByClassAndStudent(int classId, int studentId);
    void saveOrUpdateBatch(List<Attendance> records);
    List<Attendance> getFilteredAttendance(Integer studentId, Integer courseId, LocalDate fromDate, LocalDate toDate);
    double calculateAttendancePercentage(List<Attendance> records);
    List<Attendance> getAllAttendances();
}
