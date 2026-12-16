package org.example.fixtures;

abstract class Root {}

class Middle extends Root {}

class Leaf extends Middle implements Marker {}

interface Marker {
    int VALUE = 1;
}
