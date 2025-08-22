package com.infomaximum.stats.processing;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public final class InMemoryDuplicateCounter implements DuplicateCounter {
    private final Map<String, Map<String, Long>> groupTypeCounts = new HashMap<>();

    @Override
    public void accept(String group, String type) throws IOException {
        if (group == null || type == null) return;
        Map<String, Long> typeCounts = groupTypeCounts.computeIfAbsent(group, g -> new HashMap<>());
        typeCounts.merge(type, 1L, Long::sum);
    }

    @Override
    public DuplicatesReport snapshot() throws IOException {
        Map<String, Path> files = new HashMap<>();
        for (Map.Entry<String, Map<String, Long>> e : groupTypeCounts.entrySet()) {
            String group = e.getKey();
            Map<String, Long> counts = e.getValue();
            Path f = Files.createTempFile("dups-" + safe(group) + "-", ".txt");
            try (BufferedWriter w = Files.newBufferedWriter(f, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING)) {
                for (Map.Entry<String, Long> te : new TreeMap<>(counts).entrySet()) {
                    if (te.getValue() != null && te.getValue() > 1) {
                        w.write(te.getKey());
                        w.write(',');
                        w.write(Long.toString(te.getValue()));
                        w.newLine();
                    }
                }
            }
            files.put(group, f);
        }
        return new DuplicatesReport(files);
    }

    private static String safe(String name) {
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    @Override
    public void close() throws IOException {
        // no-op for in-memory
    }
}


