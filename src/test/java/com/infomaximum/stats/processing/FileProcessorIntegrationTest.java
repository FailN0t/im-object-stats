package com.infomaximum.stats.processing;

import com.infomaximum.stats.testutil.DataStaircase;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class FileProcessorIntegrationTest {
    @Test
    void processesCsvAndJsonStaircaseWithTiming() throws Exception {
        for (long count : DataStaircase.counts()) {
            Path csv = DataStaircase.ensureCsv(count);
            Path json = DataStaircase.ensureJson(count);
            FileProcessor p = new FileProcessor();

            long t0 = System.currentTimeMillis();
            FileProcessor.Result rc = p.process(csv);
            long dt = System.currentTimeMillis() - t0;
            System.out.println("[FileProcessorIntegrationTest] CSV count=" + count + ", total=" + rc.total + ", errors=" + rc.errors + ", timeMs=" + dt);
            assertTrue(rc.ok);
            assertTrue(rc.total > 0);

            t0 = System.currentTimeMillis();
            FileProcessor.Result rj = p.process(json);
            dt = System.currentTimeMillis() - t0;
            System.out.println("[FileProcessorIntegrationTest] JSON count=" + count + ", total=" + rj.total + ", errors=" + rj.errors + ", timeMs=" + dt);
            assertTrue(rj.ok);
            assertTrue(rj.total > 0);
        }
    }
}


