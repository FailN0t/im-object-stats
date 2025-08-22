package com.infomaximum.stats.processing;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.UUID;

public final class ExternalSortDuplicateCounter implements DuplicateCounter {
    private final Path workDir;
    private final Map<String, BufferedWriter> groupWriters = new HashMap<>();
    private final Map<String, Path> groupFiles = new HashMap<>();
    private final int maxLinesInMemory;

    public ExternalSortDuplicateCounter() throws IOException {
        this(getDefaultWorkDir(), 500_000); // ~500k строк в памяти на чанк
    }

    public ExternalSortDuplicateCounter(Path workDir, int maxLinesInMemory) throws IOException {
        this.workDir = workDir;
        this.maxLinesInMemory = Math.max(100_000, maxLinesInMemory);
        Files.createDirectories(workDir);
    }

    private static Path getDefaultWorkDir() throws IOException {
        String base = System.getProperty("java.io.tmpdir");
        Path p = Path.of(base, "im-object-stats-" + UUID.randomUUID());
        return p;
    }

    @Override
    public void accept(String group, String type) throws IOException {
        if (group == null || type == null) return;
        BufferedWriter w = groupWriters.get(group);
        if (w == null) {
            Path f = workDir.resolve(safe(group) + ".keys");
            w = Files.newBufferedWriter(f, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            groupWriters.put(group, w);
            groupFiles.put(group, f);
        }
        w.write(type);
        w.newLine();
    }

    @Override
    public DuplicatesReport snapshot() throws IOException {
        closeWriters();
        Map<String, Path> reportFiles = new HashMap<>();
        for (Map.Entry<String, Path> e : groupFiles.entrySet()) {
            String group = e.getKey();
            Path file = e.getValue();
            Path out = writeCounts(countSortedByExternalSort(file), safe(group));
            reportFiles.put(group, out);
        }
        cleanup();
        return new DuplicatesReport(reportFiles);
    }

    private Map<String, Long> countSortedByExternalSort(Path src) throws IOException {
        // 1) Разбить на отсортированные чанки
        List<Path> chunks = new ArrayList<>();
        try (BufferedReader r = Files.newBufferedReader(src, StandardCharsets.UTF_8)) {
            List<String> buffer = new ArrayList<>(maxLinesInMemory);
            String line;
            while ((line = r.readLine()) != null) {
                buffer.add(line);
                if (buffer.size() >= maxLinesInMemory) {
                    chunks.add(writeSortedChunk(buffer));
                    buffer.clear();
                }
            }
            if (!buffer.isEmpty()) {
                chunks.add(writeSortedChunk(buffer));
                buffer.clear();
            }
        }

        // 2) K-мердж отсортированных чанков и подсчет повторов
        Map<String, Long> counts = new HashMap<>();
        if (chunks.isEmpty()) return counts;
        if (chunks.size() == 1) {
            // Быстрый путь: один отсортированный чанк
            try (BufferedReader r = Files.newBufferedReader(chunks.get(0), StandardCharsets.UTF_8)) {
                String prev = null;
                long c = 0;
                String line;
                while ((line = r.readLine()) != null) {
                    if (!line.equals(prev)) {
                        if (prev != null) counts.put(prev, c);
                        prev = line;
                        c = 1;
                    } else {
                        c++;
                    }
                }
                if (prev != null) counts.put(prev, c);
            }
        } else {
            PriorityQueue<Head> pq = new PriorityQueue<>((a, b) -> a.value.compareTo(b.value));
            List<BufferedReader> readers = new ArrayList<>();
            try {
                for (Path ch : chunks) {
                    BufferedReader br = Files.newBufferedReader(ch, StandardCharsets.UTF_8);
                    readers.add(br);
                    String v = br.readLine();
                    if (v != null) pq.add(new Head(v, readers.size() - 1));
                }
                String prev = null;
                long c = 0;
                while (!pq.isEmpty()) {
                    Head h = pq.poll();
                    if (!h.value.equals(prev)) {
                        if (prev != null) counts.put(prev, c);
                        prev = h.value;
                        c = 1;
                    } else {
                        c++;
                    }
                    String nv = readers.get(h.readerIndex).readLine();
                    if (nv != null) pq.add(new Head(nv, h.readerIndex));
                }
                if (prev != null) counts.put(prev, c);
            } finally {
                for (BufferedReader br : readers) try { br.close(); } catch (IOException ignored) {}
            }
        }

        // удалить чанки и исходник
        for (Path p : chunks) safeDelete(p);
        safeDelete(src);
        return counts;
    }

    private Path writeCounts(Map<String, Long> counts, String groupSafe) throws IOException {
        Path out = workDir.resolve("dups-" + groupSafe + ".txt");
        List<Map.Entry<String, Long>> entries = new ArrayList<>(counts.entrySet());
        // Стабильный сорт по типу для детерминированного вывода
        entries.sort(Map.Entry.comparingByKey());
        try (BufferedWriter w = Files.newBufferedWriter(out, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (Map.Entry<String, Long> e : entries) {
                if (e.getValue() != null && e.getValue() > 1) {
                    w.write(e.getKey());
                    w.write(',');
                    w.write(Long.toString(e.getValue()));
                    w.newLine();
                }
            }
        }
        return out;
    }

    private Path writeSortedChunk(List<String> buffer) throws IOException {
        Collections.sort(buffer);
        Path chunk = workDir.resolve("chunk-" + UUID.randomUUID() + ".txt");
        try (BufferedWriter w = Files.newBufferedWriter(chunk, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (String s : buffer) {
                w.write(s);
                w.newLine();
            }
        }
        return chunk;
    }

    private void closeWriters() {
        for (BufferedWriter w : groupWriters.values()) {
            try { w.close(); } catch (IOException ignored) {}
        }
        groupWriters.clear();
    }

    private void cleanup() {
        for (Path p : groupFiles.values()) safeDelete(p);
        safeDelete(workDir);
        groupFiles.clear();
    }

    private static void safeDelete(Path p) {
        try { Files.deleteIfExists(p); } catch (IOException ignored) {}
    }

    private static String safe(String name) {
        return name.replaceAll("[^a-zA-Z0-9._-]", "_");
    }

    @Override
    public void close() throws IOException {
        closeWriters();
        cleanup();
    }

    private static final class Head {
        final String value;
        final int readerIndex;
        Head(String value, int readerIndex) { this.value = value; this.readerIndex = readerIndex; }
    }
}


