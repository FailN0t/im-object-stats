package com.infomaximum.stats.testutil;

import org.junit.jupiter.api.Assumptions;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public final class DataStaircase {
    private DataStaircase() {}

    public static List<Long> counts() {
        long start = parseLongOrDefault(System.getenv("GEN_START_COUNT"), 10_000);
        int steps = (int) parseLongOrDefault(System.getenv("GEN_STEPS"), 4);
        long mult = parseLongOrDefault(System.getenv("GEN_MULTIPLIER"), 10);
        List<Long> list = new ArrayList<>(steps);
        long v = start;
        for (int i = 0; i < steps; i++) {
            list.add(v);
            v = Math.multiplyExact(v, mult);
        }
        return list;
    }

    public static Path ensureCsv(long count) throws Exception {
        Path out = csvPath(count);
        ensureGenerated("csv", out, count);
        return out;
    }

    public static Path ensureJson(long count) throws Exception {
        Path out = jsonPath(count);
        ensureGenerated("json", out, count);
        return out;
    }

    public static Path csvPath(long count) {
        return Path.of("build", "gen-" + count + ".csv");
    }

    public static Path jsonPath(long count) {
        return Path.of("build", "gen-" + count + ".json");
    }

    private static void ensureGenerated(String format, Path out, long count) throws Exception {
        if (Files.exists(out)) return;
        String jarPath = System.getenv("TEST_GENERATOR_JAR");
        if (jarPath == null || jarPath.isBlank()) {
            URL url = Thread.currentThread().getContextClassLoader().getResource("test-generator.jar");
            Assumptions.assumeTrue(url != null, "No TEST_GENERATOR_JAR and no test-generator.jar in resources");
            jarPath = Paths.get(url.toURI()).toString();
        }
        Files.createDirectories(out.getParent());
        Process p = new ProcessBuilder("java", "-jar", jarPath,
                "-file", out.toString(), "-format", format, "-count", Long.toString(count))
                .inheritIO().start();
        int code = p.waitFor();
        if (code != 0) throw new IOException("Generator exited with code " + code + " for " + format + " count=" + count);
    }

    private static long parseLongOrDefault(String s, long def) {
        if (s == null || s.isBlank()) return def;
        try { return Long.parseLong(s.trim()); } catch (NumberFormatException e) { return def; }
    }
}


