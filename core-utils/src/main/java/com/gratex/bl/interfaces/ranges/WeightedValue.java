package com.gratex.bl.interfaces.ranges;

public class WeightedValue<T> {

    private final T value;

    private final int weight;

    public WeightedValue(T value, int weight) {
        this.value = value;
        this.weight = weight;
    }

    public T getValue() {
        return value;
    }

    public int getWeight() {
        return weight;
    }

    @Override
    public String toString() {
        return "WeightedValue{" +
                "value=" + value +
                ", weight=" + weight +
                '}';
    }
}
