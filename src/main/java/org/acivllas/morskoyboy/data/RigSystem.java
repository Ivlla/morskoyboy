package org.acivllas.morskoyboy.data;

public enum RigSystem {
    PANEL("Электрощиток"), ENGINE("Двигатель"), VALVE("Вентиль");

    public final String title;
    RigSystem(String title) { this.title = title; }
    public int bit() { return 1 << ordinal(); }
}
