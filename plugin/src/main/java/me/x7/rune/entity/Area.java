package me.x7.rune.entity;

import com.github.retrooper.packetevents.util.Vector3d;

public class Area {

    static final Area EVERYWHERE = new Area(-3.2E7, -3.2E7, -3.2E7, 3.2E7, 3.2E7, 3.2E7);

    private final double minX;
    private final double minY;
    private final double minZ;
    private final double maxX;
    private final double maxY;
    private final double maxZ;

    private Area(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
    }

    static Area at(Vector3d place) {
        return new Area(place.x, place.y, place.z, place.x, place.y, place.z);
    }

    Area join(Area other) {
        return new Area(
                Math.min(minX, other.minX), Math.min(minY, other.minY), Math.min(minZ, other.minZ),
                Math.max(maxX, other.maxX), Math.max(maxY, other.maxY), Math.max(maxZ, other.maxZ)
        );
    }

    Area towards(Area target, double part) {
        return new Area(
                minX + (target.minX - minX) * part, minY + (target.minY - minY) * part, minZ + (target.minZ - minZ) * part,
                maxX + (target.maxX - maxX) * part, maxY + (target.maxY - maxY) * part, maxZ + (target.maxZ - maxZ) * part
        );
    }

    public Area grow(double side, double down, double up) {
        return new Area(minX - side, minY - down, minZ - side, maxX + side, maxY + up, maxZ + side);
    }

    private static double gap(double min, double max, double from, double to) {
        return Math.max(0, Math.max(min - to, from - max));
    }

    public double getDistance(double x, double lowY, double highY, double z) {
        double gapX = gap(minX, maxX, x, x);
        double gapY = gap(minY, maxY, lowY, highY);
        double gapZ = gap(minZ, maxZ, z, z);

        return Math.sqrt(gapX * gapX + gapY * gapY + gapZ * gapZ);
    }

    double getDistance(Vector3d place) {
        return getDistance(place.x, place.y, place.y, place.z);
    }

    public double getEntry(Vector3d eye, Vector3d look) {
        double[] range = {0, Double.POSITIVE_INFINITY};
        boolean isHit = cut(range, eye.x, look.x, minX, maxX) && cut(range, eye.y, look.y, minY, maxY) && cut(range, eye.z, look.z, minZ, maxZ);

        return isHit ? range[0] : Double.POSITIVE_INFINITY;
    }

    private static boolean cut(double[] range, double from, double step, double min, double max) {
        if(step == 0) {
            return from >= min && from <= max;
        }

        double first = (min - from) / step;
        double second = (max - from) / step;
        range[0] = Math.max(range[0], Math.min(first, second));
        range[1] = Math.min(range[1], Math.max(first, second));

        return range[0] <= range[1];
    }
}
