package com.infomaximum.stats.processing;

public final class MinMaxTracker {
    private boolean initialized;
    private long min;
    private long max;

    public void accept(long value) {
        if (!initialized) {
            initialized = true;
            min = value;
            max = value;
            return;
        }
        if (value < min) min = value;
        if (value > max) max = value;
    }

    public boolean hasValue() {
        return initialized;
    }

    public long getMin() {
        return min;
    }

    public long getMax() {
        return max;
    }
}


