package com.sdet.utils;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CsvDataReader {

    /**
     * Reads a CSV file (with header row) and returns rows as Object[][]
     * suitable for a TestNG @DataProvider. Skips the header.
     */
    public static Object[][] readCsv(String path) {
        List<String[]> rows = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] line;
            boolean first = true;
            while ((line = reader.readNext()) != null) {
                if (first) {
                    first = false;
                    continue;
                }
                rows.add(line);
            }
        } catch (IOException | CsvValidationException e) {
            throw new RuntimeException("Failed to read CSV file: " + path, e);
        }
        return rows.toArray(new Object[0][]);
    }
}
