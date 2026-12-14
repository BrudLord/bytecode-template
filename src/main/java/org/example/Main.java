package org.example;

import org.example.statistics.ClassStatistics;
import org.example.statistics.JarStatisticsReport;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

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
                System.out.print(report.toJson());
                Files.writeString(Path.of("report.json"), report.toJson());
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
        return statistics;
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
                    }
                }
            }
        }
        return graph;
    }
}
