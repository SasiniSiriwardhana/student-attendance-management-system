package com.sams.service;

import com.sams.entity.Attendance;
import com.sams.service.impl.AttendanceServiceImpl;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class AttendanceServiceTest {

    private final AttendanceService service = new AttendanceServiceImpl(null);

    @Test
    void percentageForEmptyOrNullIsZero() {
        assertEquals(0.0, service.calculateAttendancePercentage(null));
        assertEquals(0.0, service.calculateAttendancePercentage(List.of()));
    }

    @Test
    void percentageCountsPresentLateAndExcused() {
        Attendance a1 = new Attendance(null, null, "PRESENT", "");
        Attendance a2 = new Attendance(null, null, "LATE", "");
        Attendance a3 = new Attendance(null, null, "EXCUSED", "");
        Attendance a4 = new Attendance(null, null, "ABSENT", "");

        double pct = service.calculateAttendancePercentage(List.of(a1, a2, a3, a4));
        assertEquals(75.0, pct, 0.001);
    }

    @Test
    void percentageForAllAbsentIsZero() {
        Attendance a1 = new Attendance(null, null, "ABSENT", "");
        Attendance a2 = new Attendance(null, null, "ABSENT", "");
        assertEquals(0.0, service.calculateAttendancePercentage(List.of(a1, a2)), 0.001);
    }
}
