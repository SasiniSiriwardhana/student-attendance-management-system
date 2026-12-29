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

    @Test
    void escapeCsvNeutralizesFormulaInjection() {
        assertEquals("'=SUM(A1:A2)", CsvExportUtil.escapeCsv("=SUM(A1:A2)"));
        assertEquals("'+cmd|' /C calc'!A0", CsvExportUtil.escapeCsv("+cmd|' /C calc'!A0"));
        assertEquals("'-2+3", CsvExportUtil.escapeCsv("-2+3"));
        assertEquals("'@SUM(1+1)", CsvExportUtil.escapeCsv("@SUM(1+1)"));
    }
}
