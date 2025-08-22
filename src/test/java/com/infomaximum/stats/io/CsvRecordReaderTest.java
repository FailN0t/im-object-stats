package com.infomaximum.stats.io;

import com.infomaximum.stats.model.ObjectRecord;
import com.infomaximum.stats.testutil.DataStaircase;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

public class CsvRecordReaderTest {
    @Test
    void readsCsvStaircaseWithTiming() throws Exception {
        for (long count : DataStaircase.counts()) {
            Path gen = DataStaircase.ensureCsv(count);
            long t0 = System.currentTimeMillis();
            long rows = 0;
            try (CsvRecordReader r = new CsvRecordReader(gen)) {
                while (r.hasNext()) {
                    ObjectRecord rec = r.next();
                    assertNotNull(rec.getGroup());
                    assertNotNull(rec.getType());
                    rows++;
                }
            }
            long dt = System.currentTimeMillis() - t0;
            System.out.println("[CsvRecordReaderTest] count=" + count + ", rows=" + rows + ", timeMs=" + dt);
            assertTrue(rows > 0);
        }
    }
}


