package me.x7.rune.entity;

import com.github.retrooper.packetevents.protocol.vector.positionpath.PositionPath;
import com.github.retrooper.packetevents.util.Vector3d;

abstract class GlideState {

    static final int STEPS = 3;
    private static final double FAR = 16;

    final int arrivals;
    final int steps;

    GlideState(int arrivals, int steps) {
        this.arrivals = arrivals;
        this.steps = steps;
    }

    abstract GlideState arrive(PositionPath path);

    abstract GlideState advance();

    abstract GlideState join(GlideState other);

    abstract Area getArea();

    boolean isLike(GlideState other) {
        return arrivals == other.arrivals && steps == other.steps;
    }

    static boolean isFar(Area area, Vector3d target) {
        return area.getDistance(target) > FAR;
    }

    static Area reaching(Area area, Vector3d target) {
        return isFar(area, target) ? area.join(Area.at(target)) : area;
    }
}
