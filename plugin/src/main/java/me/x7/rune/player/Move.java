package me.x7.rune.player;

public class Move {

    public enum Kind {
        NORMAL,
        TELEPORT,
        DUPLICATE
    }

    public final Position from;
    public final Position to;
    public final Kind kind;
    public final boolean hasPosition;
    public final boolean hasRotation;

    Move(Position from, Position to, Kind kind, boolean hasPosition, boolean hasRotation) {
        this.from = from;
        this.to = to;
        this.kind = kind;
        this.hasPosition = hasPosition;
        this.hasRotation = hasRotation;
    }

    public double getDeltaX() {
        return to.x - from.x;
    }

    public double getDeltaY() {
        return to.y - from.y;
    }

    public double getDeltaZ() {
        return to.z - from.z;
    }

    public double getHorizontal() {
        return Math.hypot(getDeltaX(), getDeltaZ());
    }

    public boolean isNormal() {
        return kind == Kind.NORMAL;
    }
}
