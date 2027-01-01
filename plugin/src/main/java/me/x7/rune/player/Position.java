package me.x7.rune.player;

import com.github.retrooper.packetevents.util.Vector3d;

public class Position {

    public static final Position ZERO = new Position(0, 0, 0, 0, 0, false);
    private static final double LIMIT = 3.2E7;

    public final double x;
    public final double y;
    public final double z;
    public final float yaw;
    public final float pitch;
    public final boolean onGround;

    public Position(double x, double y, double z, float yaw, float pitch, boolean onGround) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
    }

    public static boolean isNumber(float yaw, float pitch) {
        return Float.isFinite(yaw) && Float.isFinite(pitch);
    }

    public static boolean isNumber(Vector3d place) {
        return Double.isFinite(place.x) && Double.isFinite(place.y) && Double.isFinite(place.z);
    }

    public static boolean isInWorld(Vector3d place) {
        return Math.abs(place.x) < LIMIT && Math.abs(place.y) < LIMIT && Math.abs(place.z) < LIMIT;
    }

    public boolean isSamePlace(Position other) {
        return x == other.x && y == other.y && z == other.z;
    }

    @Override
    public String toString() {
        return String.format("%.2f, %.2f, %.2f", x, y, z);
    }
}
