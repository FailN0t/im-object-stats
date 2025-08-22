package com.infomaximum.stats.processing;

import java.nio.file.Path;
import java.util.Map;

public final class DuplicatesReport {
    private final Map<String, Path> groupToReportPath;

    public DuplicatesReport(Map<String, Path> groupToReportPath) {
        this.groupToReportPath = Map.copyOf(groupToReportPath);
    }

    public Map<String, Path> groupReportPaths() {
        return groupToReportPath;
    }
}


