package com.infomaximum.stats.io;

import java.nio.file.Path;

public final class FileTypeDetector {
    public enum FileFormat { CSV, JSON }

    public static FileFormat detect(Path path) {
        String name = path.getFileName().toString().toLowerCase();
        if (name.endsWith(".csv")) return FileFormat.CSV;
        if (name.endsWith(".json") || name.endsWith(".jsonl")) return FileFormat.JSON;
        throw new IllegalArgumentException("Неизвестное расширение файла: " + name + ". Ожидается .csv или .json");
    }
}


