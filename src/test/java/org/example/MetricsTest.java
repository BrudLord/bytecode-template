package org.example;

import org.example.statistics.ClassStatistics;
import org.example.statistics.JarStatisticsReport;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.ClassNode;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MetricsTest {
    @Test
    void countsOnlyDeclaredFields() throws IOException {
        ClassNode parent = readClass("FieldsParent");
        ClassNode child = readClass("FieldsChild");
        var graph = Map.of(parent.name, parent, child.name, child);

        assertEquals(1, Main.calculateClassMetrics(parent, graph).fieldCount);
        assertEquals(3, Main.calculateClassMetrics(child, graph).fieldCount);
    }

    @Test
    void calculatesInheritanceAndSkipsInterfaces() throws IOException {
        ClassNode root = readClass("Root");
        ClassNode middle = readClass("Middle");
        ClassNode leaf = readClass("Leaf");
        ClassNode marker = readClass("Marker");
        var graph = Map.of(root.name, root, middle.name, middle, leaf.name, leaf, marker.name, marker);

        JarStatisticsReport report = Main.calculateJarMetrics("example.jar", graph);

        assertEquals(3, report.classCount);
        assertEquals(0, Main.calculateClassMetrics(root, graph).inheritanceDepth);
        assertEquals(1, Main.calculateClassMetrics(middle, graph).inheritanceDepth);
        assertEquals(2, Main.calculateClassMetrics(leaf, graph).inheritanceDepth);
        assertEquals(2, report.maxInheritanceDepth);
        assertEquals(1.0, report.averageInheritanceDepth);
        assertEquals(0.0, report.averageFieldCount);
    }

    @Test
    void startsAtZeroWhenParentIsOutsideJar() throws IOException {
        ClassNode middle = readClass("Middle");
        ClassNode leaf = readClass("Leaf");
        var graph = Map.of(middle.name, middle, leaf.name, leaf);

        assertEquals(0, Main.calculateClassMetrics(middle, graph).inheritanceDepth);
        assertEquals(1, Main.calculateClassMetrics(leaf, graph).inheritanceDepth);
        assertEquals(0.5, Main.calculateJarMetrics("example.jar", graph).averageInheritanceDepth);
    }

    @Test
    void calculatesAbc() {
        ClassStatistics statistics = new ClassStatistics("Example");
        statistics.assignments = 1;
        statistics.branches = 2;
        statistics.conditions = 2;

        assertEquals(3.0, statistics.calculateAbc());
    }

    @Test
    void countsLocalStoresButNotIncrementOrArrayStores() throws IOException {
        ClassStatistics statistics = Main.calculateClassMetrics(
                readClass("StoresExample"), Map.of());

        assertEquals(5, statistics.assignments);
    }

    @Test
    void countsAllKindsOfMethodCalls() throws IOException {
        ClassStatistics statistics = Main.calculateClassMetrics(
                readClass("CallsExample"), Map.of());

        assertEquals(6, statistics.branches);
    }

    @Test
    void countsIfNullCheckAndBothSwitchInstructions() throws IOException {
        ClassStatistics statistics = Main.calculateClassMetrics(
                readClass("ConditionsExample"), Map.of());

        assertEquals(4, statistics.conditions);
    }

    @Test
    void includesConstructorAndStaticInitializer() throws IOException {
        ClassStatistics statistics = Main.calculateClassMetrics(
                readClass("StaticExample"), Map.of());

        assertEquals(2, statistics.branches);
    }

    @Test
    void countsOverridesButNotOverloadsOrInheritedMethods() throws IOException {
        ClassNode parent = readClass("OverrideParent");
        ClassNode child = readClass("OverrideChild");
        ClassNode grandchild = readClass("Grandchild");
        var graph = Map.of(parent.name, parent, child.name, child, grandchild.name, grandchild);

        assertEquals(0, Main.calculateClassMetrics(parent, graph).overriddenMethodCount);
        assertEquals(2, Main.calculateClassMetrics(child, graph).overriddenMethodCount);
        assertEquals(0, Main.calculateClassMetrics(grandchild, graph).overriddenMethodCount);
    }

    @Test
    void countsInterfaceMethodOnce() throws IOException {
        ClassNode action = readClass("Action");
        ClassNode left = readClass("Left");
        ClassNode right = readClass("Right");
        ClassNode actionImpl = readClass("ActionImpl");
        var graph = Map.of(action.name, action, left.name, left, right.name, right,
                actionImpl.name, actionImpl);

        assertEquals(1, Main.calculateJarMetrics("example.jar", graph).classCount);
        assertEquals(1, Main.calculateClassMetrics(actionImpl, graph).overriddenMethodCount);
    }

    @Test
    void countsGenericOverrideOnceDespiteSeveralBridges() throws IOException {
        ClassNode genericAction = readClass("GenericAction");
        ClassNode textAction = readClass("TextAction");
        ClassNode stringAction = readClass("StringAction");
        var graph = Map.of(genericAction.name, genericAction, textAction.name, textAction,
                stringAction.name, stringAction);

        assertEquals(1, Main.calculateClassMetrics(stringAction, graph).overriddenMethodCount);
    }

    @Test
    void checksAccessToParentMethods() throws IOException {
        ClassNode parent = readClass("Parent");
        ClassNode samePackage = readClass("SamePackageChild");
        ClassNode otherPackage = readClass("other/OtherPackageChild");
        var graph = Map.of(parent.name, parent, samePackage.name, samePackage, otherPackage.name, otherPackage);

        assertEquals(0, Main.calculateClassMetrics(parent, graph).overriddenMethodCount);
        assertEquals(3, Main.calculateClassMetrics(samePackage, graph).overriddenMethodCount);
        assertEquals(2, Main.calculateClassMetrics(otherPackage, graph).overriddenMethodCount);
    }

    @Test
    void includesEnumsRecordsAndGeneratedFields() throws IOException {
        ClassNode status = readClass("Status");
        ClassNode point = readClass("Point");
        var graph = Map.of(status.name, status, point.name, point);

        assertEquals(2, Main.calculateJarMetrics("example.jar", graph).classCount);
        assertEquals(3, Main.calculateClassMetrics(status, graph).fieldCount);
        assertEquals(2, Main.calculateClassMetrics(point, graph).fieldCount);
    }

    private ClassNode readClass(String name) throws IOException {
        ClassNode node = new ClassNode();
        try (InputStream input = getClass().getResourceAsStream("/org/example/fixtures/" + name + ".class")) {
            new ClassReader(input).accept(node, 0);
        }
        return node;
    }
}
