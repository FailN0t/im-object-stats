package com.infomaximum.stats.processing;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.*;

public class GroupAndMinMaxTest {
    @Test
    void minMaxWorksFast() {
        long t0 = System.currentTimeMillis();
        MinMaxTracker t = new MinMaxTracker();
        t.accept(5);
        t.accept(1);
        t.accept(10);
        long dt = System.currentTimeMillis() - t0;
        System.out.println("[GroupAndMinMaxTest] minMax timeMs=" + dt);
        assertTrue(t.hasValue());
        assertEquals(1, t.getMin());
        assertEquals(10, t.getMax());
    }

    @Test
    void groupSumBigIntegerNoOverflow() {
        GroupWeightAggregator ga = new GroupWeightAggregator();
        ga.accept("G", Long.MAX_VALUE);
        ga.accept("G", Long.MAX_VALUE);
        BigInteger sum = ga.snapshot().get("G");
        System.out.println("[GroupAndMinMaxTest] bigSum=" + sum);
        assertEquals(new BigInteger("18446744073709551614"), sum);
    }
}


