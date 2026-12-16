package org.example.statistics;

public class ClassStatisticsReport {
    public final String className;
    public final int inheritanceDepth;
    public final int overriddenMethodCount;
    public final int fieldCount;
    public final int assignments;
    public final int branches;
    public final int conditions;
    public final double abc;

    public ClassStatisticsReport(ClassStatistics statistics) {
        className = statistics.className;
        inheritanceDepth = statistics.inheritanceDepth;
        overriddenMethodCount = statistics.overriddenMethodCount;
        fieldCount = statistics.fieldCount;
        assignments = statistics.assignments;
        branches = statistics.branches;
        conditions = statistics.conditions;
        abc = statistics.calculateAbc();
    }
}
