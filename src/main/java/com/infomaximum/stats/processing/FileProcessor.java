package com.infomaximum.stats.processing;

import com.infomaximum.stats.io.CsvRecordReader;
import com.infomaximum.stats.io.FileTypeDetector;
import com.infomaximum.stats.io.JsonRecordReader;
import com.infomaximum.stats.io.RecordReader;
import com.infomaximum.stats.model.ObjectRecord;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.math.BigInteger;
import java.util.Map;

public final class FileProcessor {
    public Result process(Path path) {
        long total = 0;
        long errors = 0;
        try {
            if (!Files.exists(path)) {
                return Result.error("Файл не найден: " + path);
            }
            FileTypeDetector.FileFormat format;
            try {
                format = FileTypeDetector.detect(path);
            } catch (IllegalArgumentException ex) {
                return Result.error(ex.getMessage());
            }
            try (RecordReader reader = openReader(path, format);
                 StatsCollector stats = new StatsCollector(new ExternalSortDuplicateCounter())) {
                while (true) {
                    ObjectRecord rec;
                    try {
                        if (!reader.hasNext()) break;
                        rec = reader.next();
                    } catch (IOException ex) {
                        errors++;
                        continue;
                    }
                    total++;
                    try {
                        stats.accept(rec);
                    } catch (IOException ex) {
                        errors++;
                    }
                }
                DuplicatesReport dups = stats.duplicates();
                return Result.success(
                        total,
                        errors,
                        stats.hasMinMax() ? stats.getMinWeight() : null,
                        stats.hasMinMax() ? stats.getMaxWeight() : null,
                        stats.groupSums(),
                        dups
                );
            }
        } catch (Exception ex) {
            return Result.error("Ошибка обработки: " + ex.getMessage());
        }
    }

    private RecordReader openReader(Path path, FileTypeDetector.FileFormat format) throws IOException {
        switch (format) {
            case CSV:
                return new CsvRecordReader(path);
            case JSON:
                return new JsonRecordReader(path);
            default:
                return new CsvRecordReader(path);
        }
    }

    public static final class Result {
        public final boolean ok;
        public final String error;
        public final long total;
        public final long errors;
        public final Long minWeight;
        public final Long maxWeight;
        public final Map<String, BigInteger> groupSums;
        public final DuplicatesReport duplicates;

        private Result(boolean ok, String error, long total, long errors, Long minWeight, Long maxWeight,
                        Map<String, BigInteger> groupSums, DuplicatesReport duplicates) {
            this.ok = ok;
            this.error = error;
            this.total = total;
            this.errors = errors;
            this.minWeight = minWeight;
            this.maxWeight = maxWeight;
            this.groupSums = groupSums;
            this.duplicates = duplicates;
        }

        public static Result success(long total, long errors, Long minWeight, Long maxWeight,
                                      Map<String, BigInteger> groupSums, DuplicatesReport duplicates) {
            return new Result(true, null, total, errors, minWeight, maxWeight, groupSums, duplicates);
        }

        public static Result error(String msg) {
            return new Result(false, msg, 0, 0, null, null, null, null);
        }
    }
}


