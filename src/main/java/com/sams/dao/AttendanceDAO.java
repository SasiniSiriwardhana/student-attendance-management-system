package com.sams.dao;

import com.sams.entity.Attendance;
import java.time.LocalDate;
import java.util.List;

public interface AttendanceDAO extends GenericDAO<Attendance, Integer> {
    List<Attendance> findByClassId(int classId);
    Attendance findByClassAndStudent(int classId, int studentId);
    void saveOrUpdateBatch(List<Attendance> records);
    List<Attendance> findFiltered(Integer studentId, Integer courseId, LocalDate fromDate, LocalDate toDate);
}
