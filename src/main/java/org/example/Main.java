package org.example;

import org.example.statistics.ClassStatistics;
import org.example.statistics.JarStatisticsReport;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import static org.objectweb.asm.Opcodes.*;

public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Нужны jar-ники");
            System.exit(1);
        }

        for (String jarPath : args) {
            try {
                Map<String, ClassNode> graph = readClasses(jarPath);
                var report = calculateJarMetrics(jarPath, graph);
                String json = report.toJson();
                String jarName = Path.of(jarPath).getFileName().toString();
                String reportName = jarName.replaceFirst("\\.jar$", "") + ".json";
                System.out.print(json);
                Files.writeString(Path.of(reportName), json);
            } catch (IOException e) {
                System.err.println("Ошибка в " + jarPath + ": " + e.getMessage());
                System.exit(1);
            }
        }
    }

    private static JarStatisticsReport calculateJarMetrics(String jarPath, Map<String, ClassNode> graph) {
        List<ClassStatistics> statistics = new ArrayList<>();
        for (var node : graph.values()) {
            if ((node.access & Opcodes.ACC_INTERFACE) != 0) {
                continue;
            }
            statistics.add(calculateClassMetrics(node, graph));
        }
        return new JarStatisticsReport(jarPath, statistics);
    }

    private static ClassStatistics calculateClassMetrics(ClassNode node, Map<String, ClassNode> graph) {
        var statistics = new ClassStatistics(node.name);
        statistics.fieldCount = node.fields.size();
        statistics.inheritanceDepth = calculateInheritanceDepth(node, graph);
        statistics.assignments = calculateAssignments(node);
        statistics.branches = calculateBranches(node);
        statistics.conditions = calculateConditions(node);
        statistics.overriddenMethodCount = calculateOverriddenMethods(node, graph);
        return statistics;
    }

    private static int calculateOverriddenMethods(ClassNode node, Map<String, ClassNode> graph) {
        int overriddenMethods = 0;
        int excluded = ACC_STATIC | ACC_PRIVATE | ACC_SYNTHETIC | ACC_BRIDGE;
        for (var method : node.methods) {
            if (method.name.equals("<init>") || (method.access & excluded) != 0) {
                continue;
            }
            if (findBaseMethod(method, node.name, node, graph)
                    || hasOverridingBridge(method, node, graph)) {
                overriddenMethods += 1;
            }
        }
        return overriddenMethods;
    }

    private static boolean hasOverridingBridge(MethodNode method, ClassNode node,
                                               Map<String, ClassNode> graph) {
        for (var bridge : node.methods) {
            if ((bridge.access & ACC_BRIDGE) == 0
                    || (bridge.access & (ACC_PRIVATE | ACC_STATIC)) != 0) {
                continue;
            }
            for (var instruction : bridge.instructions) {
                if (instruction instanceof MethodInsnNode call
                        && call.owner.equals(node.name)
                        && call.name.equals(method.name)
                        && call.desc.equals(method.desc)
                        && findBaseMethod(bridge, node.name, node, graph)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean findBaseMethod(MethodNode childMethod, String childClassName,
                                          ClassNode node, Map<String, ClassNode> graph) {
        for (var inter : node.interfaces) {
            if (!graph.containsKey(inter)) {
                continue;
            }
            var interNode = graph.get(inter);
            if (findBaseMethod(childMethod, childClassName, interNode, graph)) {
                return true;
            }
            for (var interMethod : interNode.methods) {
                if (isMethodOverridden(childMethod, childClassName,
                        interMethod, interNode.name)) {
                    return true;
                }
            }
        }
        if (graph.containsKey(node.superName)) {
            var superNode = graph.get(node.superName);
            if (findBaseMethod(childMethod, childClassName, superNode, graph)) {
                return true;
            }
            for (var superMethod : superNode.methods) {
                if (isMethodOverridden(childMethod, childClassName,
                        superMethod, superNode.name)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean isMethodOverridden(MethodNode childMethod, String childClassName,
                                              MethodNode parentMethod, String parentClassName) {
        return isAccessibleForOverride(childClassName, parentMethod, parentClassName)
                && childMethod.name.equals(parentMethod.name)
                && Arrays.equals(
                Type.getArgumentTypes(childMethod.desc),
                Type.getArgumentTypes(parentMethod.desc));
    }

    private static boolean isAccessibleForOverride(String childClassName, MethodNode parentMethod,
                                                   String parentClassName) {
        int access = parentMethod.access;
        if ((access & (ACC_PRIVATE | ACC_STATIC)) != 0) {
            return false;
        }
        if ((access & (ACC_PUBLIC | ACC_PROTECTED)) != 0) {
            return true;
        }
        String parentPackage = parentClassName.substring(0, parentClassName.lastIndexOf('/') + 1);
        String childPackage = childClassName.substring(0, childClassName.lastIndexOf('/') + 1);
        return parentPackage.equals(childPackage);
    }

    private static int calculateConditions(ClassNode node) {
        int conditions = 0;
        Set<Integer> conditionsInstructions = Set.of(IFNULL, IFNONNULL, TABLESWITCH, LOOKUPSWITCH);
        for (var method : node.methods) {
            for (var instruction : method.instructions) {
                int opcode = instruction.getOpcode();
                if (conditionsInstructions.contains(opcode) || (153 <= opcode && opcode <= 166)) {
                    conditions += 1;
                }
            }
        }
        return conditions;
    }

    private static int calculateBranches(ClassNode node) {
        int branches = 0;
        Set<Integer> branchesInstructions = Set.of(INVOKEVIRTUAL, INVOKESTATIC, INVOKESPECIAL, INVOKEINTERFACE, INVOKEDYNAMIC);
        for (var method : node.methods) {
            for (var instruction : method.instructions) {
                if (branchesInstructions.contains(instruction.getOpcode())) {
                    branches += 1;
                }
            }
        }
        return branches;
    }

    private static int calculateAssignments(ClassNode node) {
        int assignments = 0;
        Set<Integer> assignmentsInstructions = Set.of(ISTORE, LSTORE, FSTORE, DSTORE, ASTORE);
        for (var method : node.methods) {
            for (var instruction : method.instructions) {
                if (assignmentsInstructions.contains(instruction.getOpcode())) {
                    assignments += 1;
                }
            }
        }
        return assignments;
    }

    private static int calculateInheritanceDepth(ClassNode node, Map<String, ClassNode> graph) {
        if (graph.containsKey(node.superName)) {
            return calculateInheritanceDepth(graph.get(node.superName), graph) + 1;
        }
        return 0;
    }

    private static Map<String, ClassNode> readClasses(String jarPath) throws IOException {
        Map<String, ClassNode> graph = new HashMap<>();
        try (JarFile jar = new JarFile(jarPath)) {
            Enumeration<JarEntry> enumeration = jar.entries();
            while (enumeration.hasMoreElements()) {
                JarEntry entry = enumeration.nextElement();
                if (!entry.isDirectory() && entry.getName().endsWith(".class")) {
                    try (InputStream input = jar.getInputStream(entry)) {
                        ClassReader cr = new ClassReader(input);
                        ClassNode node = new ClassNode();
                        cr.accept(node, 0);
                        if (!node.name.equals("module-info")
                                && !node.name.equals("package-info")
                                && !node.name.endsWith("/package-info")) {
                            graph.put(node.name, node);
                        }
                    } catch (RuntimeException e) {
                        throw new IOException("Не удалось разобрать .class " + entry.getName() + ": " + e, e);
                    }
                }
            }
        }
        return graph;
    }
}
