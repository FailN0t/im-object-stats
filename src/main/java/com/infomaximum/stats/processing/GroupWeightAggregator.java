package com.infomaximum.stats.processing;

import java.math.BigInteger;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class GroupWeightAggregator {
    private final Map<String, BigInteger> groupToWeight = new HashMap<>();

    public void accept(String group, long weight) {
        if (group == null) return;
        BigInteger add = BigInteger.valueOf(weight);
        groupToWeight.merge(group, add, BigInteger::add);
    }

    public Map<String, BigInteger> snapshot() {
        return Collections.unmodifiableMap(new HashMap<>(groupToWeight));
    }
}


