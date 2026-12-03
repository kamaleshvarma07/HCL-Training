package com.hcltraining.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

final class TransactionCsv {
    private static final String HEADER = "accountId,type,category,amount,date,description";

    record Row(int line, int accountId, String type, String category, BigDecimal amount,
               LocalDate date, String description) { }
    record Batch(List<Row> rows, List<String> errors) { }

    private TransactionCsv() { }

    static Batch read(Reader source) throws IOException {
        List<Row> rows = new ArrayList<>();
        List<String> errors = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(source)) {
            String header = reader.readLine();
            if (header == null || !HEADER.equals(header.replaceFirst("^\uFEFF", ""))) {
                throw new IOException("Row 1: expected " + HEADER);
            }
            int number = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                number++;
                try {
                    rows.add(parse(number, line));
                } catch (IllegalArgumentException | java.time.DateTimeException failure) {
                    errors.add(error(number, failure.getMessage()));
                }
            }
        }
        return new Batch(rows, errors);
    }

    private static Row parse(int number, String line) {
        List<String> fields = fields(line);
        if (fields.size() != 6) {
            throw new IllegalArgumentException("expected six columns");
        }
        String category = fields.get(2).trim();
        if (category.isEmpty()) {
            throw new IllegalArgumentException("category is required");
        }
        return new Row(number, Integer.parseInt(fields.get(0).trim()), fields.get(1).trim(),
                category, new BigDecimal(fields.get(3).trim()), LocalDate.parse(fields.get(4).trim()),
                fields.get(5));
    }

    private static List<String> fields(String line) {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        boolean closed = false;
        for (int index = 0; index < line.length(); index++) {
            char character = line.charAt(index);
            if (quoted) {
                if (character != '"') {
                    field.append(character);
                } else if (index + 1 < line.length() && line.charAt(index + 1) == '"') {
                    field.append('"');
                    index++;
                } else {
                    quoted = false;
                    closed = true;
                }
            } else if (character == ',') {
                fields.add(field.toString());
                field.setLength(0);
                closed = false;
            } else if (character == '"' && field.isEmpty() && !closed) {
                quoted = true;
            } else if (character == '"' || closed) {
                throw new IllegalArgumentException("unexpected character near quoted field");
            } else {
                field.append(character);
            }
        }
        if (quoted) {
            throw new IllegalArgumentException("unclosed quoted field");
        }
        fields.add(field.toString());
        return fields;
    }

    static String error(int line, String reason) {
        return "Row " + line + ": " + reason;
    }
}
