package me.x7.rune.entity;

import com.github.retrooper.packetevents.protocol.vector.positionpath.PositionPath;
import com.github.retrooper.packetevents.util.Vector3d;

class StraightGlide extends GlideState {

    private final Area area;
    private final Area target;

    StraightGlide(int arrivals, int steps, Area area, Area target) {
        super(arrivals, steps);
        this.area = area;
        this.target = target;
    }

    @Override
    GlideState arrive(PositionPath path) {
        Vector3d end = path.getEndPosition();

        return new StraightGlide(arrivals + 1, STEPS, reaching(area, end), Area.at(end));
    }

    @Override
    GlideState advance() {
        return steps == 0 ? this : new StraightGlide(arrivals, steps - 1, area.towards(target, 1.0 / steps), target);
    }

    @Override
    GlideState join(GlideState other) {
        return new StraightGlide(arrivals, steps, area.join(other.getArea()), target);
    }

    @Override
    Area getArea() {
        return area;
    }
}
