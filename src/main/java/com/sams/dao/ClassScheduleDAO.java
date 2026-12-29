package com.sams.dao;

import com.sams.entity.ClassSchedule;
import java.util.List;

public interface ClassScheduleDAO extends GenericDAO<ClassSchedule, Integer> {
    List<ClassSchedule> findByLecturerId(int lecturerId);
}
