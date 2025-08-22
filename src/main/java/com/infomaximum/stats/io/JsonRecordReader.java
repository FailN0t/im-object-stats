package com.infomaximum.stats.io;

import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.infomaximum.stats.model.ObjectRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class JsonRecordReader implements RecordReader {
    private final JsonParser parser;
    private boolean endReached = false;
    private ObjectRecord next;

    public JsonRecordReader(Path path) throws IOException {
        JsonFactory factory = new JsonFactory();
        this.parser = factory.createParser(Files.newBufferedReader(path, StandardCharsets.UTF_8));
        JsonToken token = parser.nextToken();
        if (token == JsonToken.START_ARRAY) {
            // ok: array of objects
        } else if (token == JsonToken.START_OBJECT) {
            // JSON Lines: одна запись
            next = readObject();
            endReached = false;
        } else {
            throw new IOException("Некорректный JSON: ожидается массив объектов или объект");
        }
    }

    @Override
    public boolean hasNext() throws IOException {
        if (next != null) return true;
        if (endReached) return false;
        JsonToken token = parser.nextToken();
        if (token == null) {
            endReached = true;
            return false;
        }
        if (token == JsonToken.END_ARRAY) {
            endReached = true;
            return false;
        }
        if (token != JsonToken.START_OBJECT) {
            // пропускаем неожиданные токены
            return hasNext();
        }
        next = readObject();
        return true;
    }

    @Override
    public ObjectRecord next() throws IOException {
        if (next != null) {
            ObjectRecord r = next;
            next = null;
            return r;
        }
        if (!hasNext()) return null;
        ObjectRecord r = next;
        next = null;
        return r;
    }

    private ObjectRecord readObject() throws IOException {
        String group = null;
        String type = null;
        Long number = null;
        Long weight = null;
        while (parser.nextToken() != JsonToken.END_OBJECT) {
            String field = parser.currentName();
            parser.nextToken();
            if ("group".equals(field)) group = parser.getValueAsString();
            else if ("type".equals(field)) type = parser.getValueAsString();
            else if ("number".equals(field)) number = parser.getLongValue();
            else if ("weight".equals(field)) weight = parser.getLongValue();
            else parser.skipChildren();
        }
        if (group == null || type == null || number == null || weight == null) {
            throw new IOException("Invalid JSON object: missing required fields");
        }
        return new ObjectRecord(group, type, number, weight);
    }

    @Override
    public void close() throws IOException {
        parser.close();
    }
}


