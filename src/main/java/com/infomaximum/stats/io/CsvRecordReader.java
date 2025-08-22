package com.infomaximum.stats.io;

import com.infomaximum.stats.model.ObjectRecord;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class CsvRecordReader implements RecordReader {
    private final BufferedReader reader;
    private String nextLine;
    private long lineNumber = 0;

    public CsvRecordReader(Path path) throws IOException {
        this.reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
        // прочитать и проверить заголовок
        String header = reader.readLine();
        lineNumber++;
        if (header == null) throw new IOException("Пустой файл CSV");
        String[] h = parseCsvLine(header);
        if (h.length < 4 ||
                !"group".equalsIgnoreCase(h[0].trim()) ||
                !"type".equalsIgnoreCase(h[1].trim()) ||
                !"number".equalsIgnoreCase(h[2].trim()) ||
                !"weight".equalsIgnoreCase(h[3].trim())) {
            throw new IOException("Некорректный заголовок CSV. Ожидается: group,type,number,weight");
        }
        fillNext();
    }

    private void fillNext() throws IOException {
        nextLine = reader.readLine();
        if (nextLine != null) {
            lineNumber++;
            if (nextLine.isEmpty()) {
                fillNext();
            }
        }
    }

    @Override
    public boolean hasNext() {
        return nextLine != null;
    }

    @Override
    public ObjectRecord next() throws IOException {
        if (nextLine == null) return null;
        String line = nextLine;
        fillNext();
        try {
            String[] fields = parseCsvLine(line);
            if (fields.length != 4) {
                throw new IOException("CSV parse error at line " + lineNumber + ": expected 4 fields, got " + fields.length);
            }
            String group = fields[0].trim();
            String type = fields[1].trim();
            long number = Long.parseLong(fields[2].trim());
            long weight = Long.parseLong(fields[3].trim());
            return new ObjectRecord(group, type, number, weight);
        } catch (RuntimeException ex) {
            throw new IOException("CSV parse error at line " + lineNumber + ": " + ex.getMessage(), ex);
        }
    }

    private static String[] parseCsvLine(String line) throws IOException {
        // Простой CSV-парсер с поддержкой кавычек и удвоенных кавычек внутри
        String[] out = new String[4];
        int outIndex = 0;
        StringBuilder sb = new StringBuilder(64);
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    sb.append('"');
                    i++; // пропустить вторую кавычку
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                if (outIndex < out.length) out[outIndex++] = sb.toString();
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        if (outIndex < out.length) out[outIndex++] = sb.toString();
        if (outIndex != out.length) {
            // Если полей меньше 4, расширим массив до фактического количества
            String[] resized = new String[outIndex];
            System.arraycopy(out, 0, resized, 0, outIndex);
            return resized;
        }
        return out;
    }

    @Override
    public void close() throws IOException {
        reader.close();
    }
}

