package org.example.fixtures;

class FieldsParent {
    int inherited;
}

class FieldsChild extends FieldsParent {
    static long shared;
    private int value;
    final String name = "child";
}
