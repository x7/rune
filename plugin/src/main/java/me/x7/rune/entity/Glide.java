package me.x7.rune.entity;

import com.github.retrooper.packetevents.protocol.vector.positionpath.PositionPath;
import com.github.retrooper.packetevents.util.Vector3d;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

class Glide {

    private final boolean followsPaths;
    private final boolean hidesTicks;
    private final Deque<PositionPath> expected = new ArrayDeque<>();
    private List<GlideState> states;
    private int arrivals;

    Glide(Vector3d start, boolean followsPaths, boolean hidesTicks) {
        this.followsPaths = followsPaths;
        this.hidesTicks = hidesTicks;
        states = startAt(Area.at(start));
    }

    private List<GlideState> startAt(Area area) {
        return Collections.singletonList(followsPaths ? new PathGlide(arrivals, area) : new StraightGlide(arrivals, 0, area, area));
    }

    void lose() {
        states = startAt(Area.EVERYWHERE);
    }

    void expect(PositionPath path) {
        expected.add(path);
    }

    void arrive() {
        List<GlideState> before = withHidden(states);
        PositionPath path = expected.remove();
        arrivals++;
        List<GlideState> next = new ArrayList<>();
        for(GlideState state : before) {
            add(next, state.arrivals < arrivals ? state.arrive(path) : state);
        }

        states = next;
    }

    private static void add(List<GlideState> states, GlideState added) {
        for(int i = 0; i < states.size(); i++) {
            if(states.get(i).isLike(added)) {
                states.set(i, states.get(i).join(added));
                return;
            }
        }

        states.add(added);
    }

    private boolean isResting() {
        return expected.isEmpty() && states.size() == 1 && states.get(0).steps == 0;
    }

    void onTick() {
        if(isResting()) {
            return;
        }

        List<GlideState> next = new ArrayList<>();
        states.forEach(state -> advance(next, state));
        states = withHidden(next);
    }

    private void advance(List<GlideState> next, GlideState state) {
        add(next, state.advance());
        GlideState later = state;
        int number = arrivals;
        for(PositionPath path : expected) {
            number++;
            if(number <= state.arrivals) {
                continue;
            }

            later = later.arrive(path);
            add(next, later.advance());
        }
    }

    private List<GlideState> withHidden(List<GlideState> from) {
        if(!hidesTicks) {
            return from;
        }

        List<GlideState> ret = new ArrayList<>(from);
        for(int i = 0; i < GlideState.STEPS; i++) {
            new ArrayList<>(ret).forEach(state -> advance(ret, state));
        }

        return ret;
    }

    Area getArea() {
        List<GlideState> possible = withHidden(states);
        Area ret = possible.get(0).getArea();
        for(GlideState state : possible) {
            ret = ret.join(state.getArea());
        }

        for(PositionPath path : expected) {
            ret = GlideState.reaching(ret, path.getEndPosition());
        }

        return ret;
    }
}
