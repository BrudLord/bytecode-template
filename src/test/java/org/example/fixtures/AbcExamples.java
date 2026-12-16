package org.example.fixtures;

class StoresExample {
    static void store(int i, long l, float f, double d, Object object, int[] array) {
        int integer = i;
        long longValue = l;
        float floatValue = f;
        double doubleValue = d;
        Object reference = object;
        integer++;
        array[0] = 1;
    }
}

class CallsExample {
    static int calls(Runnable action, Object value) {
        action.run();
        value.toString();
        return Integer.parseInt("1");
    }

    static String concat(int value) {
        return "x" + value;
    }

    static void construct() {
        new Object();
    }
}

class ConditionsExample {
    static boolean isPositive(int value) {
        if (value > 0) {
            return true;
        }
        return false;
    }

    static boolean isNull(Object value) {
        return value == null;
    }

    static int denseSwitch(int x) {
        return switch (x) {
            case 0 -> 1;
            case 1 -> 2;
            case 2 -> 3;
            default -> 4;
        };
    }

    static int sparseSwitch(int x) {
        return switch (x) {
            case 1 -> 2;
            case 1000 -> 3;
            default -> 4;
        };
    }
}

class StaticExample {
    static int value = initialize();

    static int initialize() {
        return 42;
    }
}
