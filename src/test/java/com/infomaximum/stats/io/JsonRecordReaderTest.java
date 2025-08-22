package com.infomaximum.stats.io;

import com.infomaximum.stats.model.ObjectRecord;
import com.infomaximum.stats.testutil.DataStaircase;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class JsonRecordReaderTest {
    @Test
    void readsJsonStaircaseWithTiming() throws Exception {
        for (long count : DataStaircase.counts()) {
            Path gen = DataStaircase.ensureJson(count);
            long t0 = System.currentTimeMillis();
            long rows = 0;
            try (JsonRecordReader r = new JsonRecordReader(gen)) {
                while (r.hasNext()) {
                    ObjectRecord rec = r.next();
                    assertNotNull(rec.getGroup());
                    assertNotNull(rec.getType());
                    rows++;
                }
            }
            long dt = System.currentTimeMillis() - t0;
            System.out.println("[JsonRecordReaderTest] count=" + count + ", rows=" + rows + ", timeMs=" + dt);
            assertTrue(rows > 0);
        }
    }
}


