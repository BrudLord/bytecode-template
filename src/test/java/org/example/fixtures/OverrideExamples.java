package org.example.fixtures;

class OverrideParent {
    public void save(int value) {}

    public Object get() {
        return null;
    }
}

class OverrideChild extends OverrideParent {
    @Override
    public void save(int value) {}

    public void save(String value) {}

    @Override
    public String get() {
        return "text";
    }
}

class Grandchild extends OverrideChild {}
