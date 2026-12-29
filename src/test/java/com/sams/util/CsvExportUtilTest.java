package com.sams.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CsvExportUtilTest {

    @Test
    void escapeCsvHandlesPlainAndSpecialValues() {
        assertEquals("", CsvExportUtil.escapeCsv(null));
        assertEquals("Present", CsvExportUtil.escapeCsv("Present"));
        assertEquals("\"Perera, Kamal\"", CsvExportUtil.escapeCsv("Perera, Kamal"));
        assertEquals("\"He said \"\"Late\"\"\"", CsvExportUtil.escapeCsv("He said \"Late\""));
        assertEquals("\"Line 1\nLine 2\"", CsvExportUtil.escapeCsv("Line 1\nLine 2"));
    }
}
