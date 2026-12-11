package org.example;

import org.example.visitor.ClassPrinter;
import org.objectweb.asm.ClassReader;

import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class Example {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Нужны jar-ники");
            System.exit(1);
        }

        for (String jarPath : args) {
            try {
                printClasses(jarPath);
            } catch (IOException e) {
                System.err.println("Ошибка в " + jarPath + ": " + e.getMessage());
                System.exit(1);
            }
        }
    }

    private static void printClasses(String jarPath) throws IOException {
        try (JarFile jar = new JarFile(jarPath)) {
            Enumeration<JarEntry> enumeration = jar.entries();
            while (enumeration.hasMoreElements()) {
                JarEntry entry = enumeration.nextElement();
                if (!entry.isDirectory() && entry.getName().endsWith(".class")) {
                    try (InputStream input = jar.getInputStream(entry)) {
                        ClassPrinter cp = new ClassPrinter();
                        ClassReader cr = new ClassReader(input);
                        cr.accept(cp, 0);
                    }
                }
            }
        }
    }
}
