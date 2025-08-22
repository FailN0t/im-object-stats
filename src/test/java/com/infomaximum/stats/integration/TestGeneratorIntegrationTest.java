package com.infomaximum.stats.integration;

import com.infomaximum.stats.processing.FileProcessor;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.jupiter.api.Assertions.*;

public class TestGeneratorIntegrationTest {
    @Test
    void runsWithGeneratorFromEnvOrResources() throws Exception {
        String jarPath = System.getenv("TEST_GENERATOR_JAR");
        if (jarPath == null || jarPath.isBlank()) {
            URL url = Thread.currentThread().getContextClassLoader().getResource("test-generator.jar");
            Assumptions.assumeTrue(url != null, "No TEST_GENERATOR_JAR and no test-generator.jar in resources");
            jarPath = Paths.get(url.toURI()).toString();
        }

        Path out = Path.of("build", "gen.csv");
        out.toFile().getParentFile().mkdirs();
        Process p = new ProcessBuilder("java", "-jar", jarPath,
                "-file", out.toString(), "-format", "csv", "-count", "10000").inheritIO().start();
        int code = p.waitFor();
        assertEquals(0, code);

        FileProcessor proc = new FileProcessor();
        FileProcessor.Result r = proc.process(out);
        assertTrue(r.ok);
        assertTrue(r.total > 0);
    }
}


