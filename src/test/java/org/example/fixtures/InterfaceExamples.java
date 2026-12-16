package org.example.fixtures;

interface Action {
    void run();
}

interface Left extends Action {}

interface Right extends Action {}

class ActionImpl implements Left, Right {
    @Override
    public void run() {}
}

interface GenericAction<T> {
    void accept(T value);
}

interface TextAction<T extends CharSequence> {
    void accept(T value);
}

class StringAction implements GenericAction<String>, TextAction<String> {
    @Override
    public void accept(String value) {}

    public void accept(Integer value) {}
}
