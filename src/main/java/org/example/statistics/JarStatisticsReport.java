package org.example.statistics;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.List;

public class JarStatisticsReport {
    public final String jarName;
    public final int classCount;
    public final int maxInheritanceDepth;
    public final double averageInheritanceDepth;
    public final double averageOverriddenMethodCount;
    public final double averageFieldCount;
    public final long assignments;
    public final long branches;
    public final long conditions;
    public final double abc;
    public final List<ClassStatisticsReport> classes;

    public JarStatisticsReport(String jarName, List<ClassStatistics> statistics) {
        this.jarName = jarName;
        classes = statistics.stream().map(ClassStatisticsReport::new).toList();
        classCount = classes.size();
        int maxDepth = 0;
        long totalInheritanceDepth = 0;
        long totalOverriddenMethods = 0;
        long totalFields = 0;
        long totalAssignments = 0;
        long totalBranches = 0;
        long totalConditions = 0;

        for (ClassStatisticsReport classReport : classes) {
            maxDepth = Math.max(maxDepth, classReport.inheritanceDepth);
            totalInheritanceDepth += classReport.inheritanceDepth;
            totalOverriddenMethods += classReport.overriddenMethodCount;
            totalFields += classReport.fieldCount;
            totalAssignments += classReport.assignments;
            totalBranches += classReport.branches;
            totalConditions += classReport.conditions;
        }

        maxInheritanceDepth = maxDepth;
        averageInheritanceDepth = classCount == 0 ? 0 : (double) totalInheritanceDepth / classCount;
        averageOverriddenMethodCount = classCount == 0 ? 0 : (double) totalOverriddenMethods / classCount;
        averageFieldCount = classCount == 0 ? 0 : (double) totalFields / classCount;
        assignments = totalAssignments;
        branches = totalBranches;
        conditions = totalConditions;
        abc = Math.sqrt((double) assignments * assignments
                + (double) branches * branches
                + (double) conditions * conditions);
    }

    public String toJson() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        return gson.toJson(this);
    }
}
