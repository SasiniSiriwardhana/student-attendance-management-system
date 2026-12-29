package com.sams.util;

import com.sams.entity.Attendance;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class CsvExportUtil {
    private CsvExportUtil() {}

    public static void exportAttendanceToCsv(List<Attendance> records, File file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            writer.write("Date,Course,Subject,Student,Status,Remarks");
            writer.newLine();
            for (Attendance att : records) {
                String date = att.getClassSchedule().getClassDate().toString();
                String course = att.getClassSchedule().getCourse().getCourseCode();
                String subject = att.getClassSchedule().getSubject().getSubjectName();
                String student = att.getStudent().getName();
                String status = att.getStatus();
                String remarks = att.getRemarks() != null ? att.getRemarks() : "";

                writer.write(String.join(",",
                        escapeCsv(date),
                        escapeCsv(course),
                        escapeCsv(subject),
                        escapeCsv(student),
                        escapeCsv(status),
                        escapeCsv(remarks)));
                writer.newLine();
            }
        }
    }

    public static String escapeCsv(String value) {
        if (value == null) return "";
        String sanitized = neutralizeFormula(value);
        if (sanitized.contains(",") || sanitized.contains("\"") || sanitized.contains("\n") || sanitized.contains("\r")) {
            return "\"" + sanitized.replace("\"", "\"\"") + "\"";
        }
        return sanitized;
    }

    private static String neutralizeFormula(String value) {
        if (value.isEmpty()) {
            return value;
        }
        char first = value.charAt(0);
        if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r') {
            return "'" + value;
        }
        return value;
    }
}
