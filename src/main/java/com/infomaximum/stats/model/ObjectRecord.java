package com.infomaximum.stats.model;

import java.util.Objects;

public final class ObjectRecord {
    private final String group;
    private final String type;
    private final long number;
    private final long weight;

    public ObjectRecord(String group, String type, long number, long weight) {
        this.group = group;
        this.type = type;
        this.number = number;
        this.weight = weight;
    }

    public String getGroup() {
        return group;
    }

    public String getType() {
        return type;
    }

    public long getNumber() {
        return number;
    }

    public long getWeight() {
        return weight;
    }

    public static String duplicateKey(String group, String type) {
        return group + "\u0001" + type; // безопасный разделитель
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ObjectRecord that = (ObjectRecord) o;
        return number == that.number &&
                weight == that.weight &&
                Objects.equals(group, that.group) &&
                Objects.equals(type, that.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(group, type, number, weight);
    }

    @Override
    public String toString() {
        return "ObjectRecord{" +
                "group='" + group + '\'' +
                ", type='" + type + '\'' +
                ", number=" + number +
                ", weight=" + weight +
                '}';
    }
}


