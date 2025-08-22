package com.infomaximum.stats.output;

import com.infomaximum.stats.processing.DuplicatesReport;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.math.BigInteger;
import java.util.Map;
import java.util.TreeMap;

public final class ConsoleRenderer {
    public void render(long total, long errors, Long minWeight, Long maxWeight,
                       Map<String, BigInteger> groupSums, DuplicatesReport duplicates) {
        System.out.println("Всего записей: " + total + ", ошибок: " + errors);
        if (minWeight != null && maxWeight != null) {
            System.out.println("Минимальный вес: " + minWeight + ", максимальный вес: " + maxWeight);
        } else {
            System.out.println("Файл пуст или не содержит корректных записей");
        }
        System.out.println("Суммарный вес по группам:");
        if (groupSums != null) {
            new TreeMap<>(groupSums).forEach((g, sum) -> System.out.println("  " + g + ": " + sum));
        }
        System.out.println("Дубликаты (group,type) с количеством повторов > 1:");
        if (duplicates != null) {
            for (Map.Entry<String, Path> e : new TreeMap<>(duplicates.groupReportPaths()).entrySet()) {
                String group = e.getKey();
                Path file = e.getValue();
                System.out.println("  Группа: " + group);
                try (BufferedReader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    String line;
                    while ((line = r.readLine()) != null) {
                        int idx = line.lastIndexOf(',');
                        if (idx <= 0) continue;
                        String type = line.substring(0, idx);
                        String count = line.substring(idx + 1);
                        System.out.println("    " + type + ": " + count);
                    }
                } catch (IOException ex) {
                    System.out.println("    [ошибка чтения отчёта дубликатов: " + ex.getMessage() + "]");
                }
            }
        }
    }
}


