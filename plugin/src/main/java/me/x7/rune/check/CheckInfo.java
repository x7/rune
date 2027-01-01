package me.x7.rune.check;

public class CheckInfo {

    private final String name;
    private final CheckType type;
    private final String description;
    private final int setback;

    public CheckInfo(String name, CheckType type, String description, int setback) {
        this.name = name;
        this.type = type;
        this.description = description;
        this.setback = setback;
    }

    public String getName() {
        return name;
    }

    public CheckType getType() {
        return type;
    }

    public String getDescription() {
        return description;
    }

    public int getSetback() {
        return setback;
    }
}
