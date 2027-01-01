package me.x7.rune.config;

import java.util.ArrayList;
import java.util.List;

public class Problems {

    private final List<String> all = new ArrayList<>();

    public void add(String file, int line, String text) {
        all.add(file + (line > 0 ? " line " + line : "") + ": " + text);
    }

    public List<String> all() {
        return new ArrayList<>(all);
    }
}
