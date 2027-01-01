package me.x7.rune.config;

public class BadYaml extends Exception {

    private final int line;

    BadYaml(int line, String message) {
        super(message);
        this.line = line;
    }

    public int getLine() {
        return line;
    }
}
