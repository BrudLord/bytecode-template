package org.example;

import org.example.statistics.ClassStatistics;
import org.example.statistics.JarStatisticsReport;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatisticsReportTest {
    @Test
    void calculatesSummaryFromClasses() {
        ClassStatistics parent = new ClassStatistics("Parent");
        parent.fieldCount = 1;
        parent.assignments = 3;
        ClassStatistics child = new ClassStatistics("Child");
        child.inheritanceDepth = 1;
        child.overriddenMethodCount = 1;
        child.fieldCount = 2;
        child.branches = 4;

        JarStatisticsReport report = new JarStatisticsReport("example.jar", List.of(parent, child));

        assertEquals(2, report.classCount);
        assertEquals(1, report.maxInheritanceDepth);
        assertEquals(0.5, report.averageInheritanceDepth);
        assertEquals(0.5, report.averageOverriddenMethodCount);
        assertEquals(1.5, report.averageFieldCount);
        assertEquals(3, report.assignments);
        assertEquals(4, report.branches);
        assertEquals(0, report.conditions);
        assertEquals(5.0, report.abc);
    }

    @Test
    void returnsZerosForEmptyJar() {
        JarStatisticsReport report = new JarStatisticsReport("empty.jar", List.of());

        assertEquals(0, report.classCount);
        assertEquals(0, report.classes.size());
        assertEquals(0, report.maxInheritanceDepth);
        assertEquals(0.0, report.averageInheritanceDepth);
        assertEquals(0.0, report.averageOverriddenMethodCount);
        assertEquals(0.0, report.averageFieldCount);
        assertEquals(0.0, report.abc);
    }
}
