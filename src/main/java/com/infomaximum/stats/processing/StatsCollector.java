package com.infomaximum.stats.processing;

import com.infomaximum.stats.model.ObjectRecord;

import java.io.IOException;
import java.math.BigInteger;
import java.util.Map;

public final class StatsCollector implements AutoCloseable {
    private final MinMaxTracker minMaxTracker = new MinMaxTracker();
    private final GroupWeightAggregator groupWeightAggregator = new GroupWeightAggregator();
    private final DuplicateCounter duplicateCounter;

    public StatsCollector(DuplicateCounter duplicateCounter) {
        this.duplicateCounter = duplicateCounter;
    }

    public void accept(ObjectRecord record) throws IOException {
        if (record == null) return;
        minMaxTracker.accept(record.getWeight());
        groupWeightAggregator.accept(record.getGroup(), record.getWeight());
        duplicateCounter.accept(record.getGroup(), record.getType());
    }

    public boolean hasMinMax() {
        return minMaxTracker.hasValue();
    }

    public long getMinWeight() {
        return minMaxTracker.getMin();
    }

    public long getMaxWeight() {
        return minMaxTracker.getMax();
    }

    public Map<String, BigInteger> groupSums() {
        return groupWeightAggregator.snapshot();
    }

    public DuplicatesReport duplicates() throws IOException {
        return duplicateCounter.snapshot();
    }

    @Override
    public void close() throws Exception {
        duplicateCounter.close();
    }
}


