package org.example.statistics;

public class ClassStatistics {
    public final String className;
    public int inheritanceDepth;
    public int overriddenMethodCount;
    public int fieldCount;
    public int assignments;
    public int branches;
    public int conditions;

    public ClassStatistics(String className) {
        this.className = className;
    }

    public double calculateAbc() {
        return Math.sqrt((double) assignments * assignments
                + (double) branches * branches
                + (double) conditions * conditions);
    }
}
