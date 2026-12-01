package com.oraculum.model;

public enum AnswerType {
    YES(1.0),
    PROBABLY(0.75),
    DONT_KNOW(0.5),
    PROBABLY_NOT(0.25),
    NO(0.0);

    private final double weight;

    AnswerType(double weight) {
        this.weight = weight;
    }

    public double getWeight() {
        return weight;
    }
}
