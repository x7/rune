package me.x7.rune.entity;

import com.github.retrooper.packetevents.protocol.vector.positionpath.PositionPath;
import com.github.retrooper.packetevents.protocol.vector.positionpath.SteppedPositionPath;
import com.github.retrooper.packetevents.util.Vector3d;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

class PathGlide extends GlideState {

    private static final double PLAYER_WEIGHT = 2;
    private static final double MIN_WEIGHT = 1.0E-6;

    private static class Node {

        private final Area area;
        private final double weight;

        Node(Area area, double weight) {
            this.area = area;
            this.weight = Math.max(weight, MIN_WEIGHT);
        }
    }

    private final List<Node> nodes;
    private final double least;
    private final double most;

    private PathGlide(int arrivals, int steps, List<Node> nodes, double least, double most) {
        super(arrivals, steps);
        this.nodes = nodes;
        this.least = least;
        this.most = most;
    }

    PathGlide(int arrivals, Area start) {
        this(arrivals, 0, Collections.singletonList(new Node(start, 0)), 0, 0);
    }

    @Override
    GlideState arrive(PositionPath path) {
        Vector3d end = path.getEndPosition();
        SteppedPositionPath stepped = path instanceof SteppedPositionPath ? (SteppedPositionPath) path : null;
        boolean isCut = stepped != null && stepped.isStartImmediately();
        boolean isJump = isFar(getRest(), end);
        List<Node> next = new ArrayList<>(isCut ? Collections.singletonList(new Node(getRest(), 0)) : getOpenNodes());
        double added = add(next, stepped, end);
        double highest = isCut ? added : most + added;
        double lowest = isCut ? added : least + added;

        return new PathGlide(arrivals + 1, STEPS, next, isJump ? 0 : lowest, highest);
    }

    private double add(List<Node> next, SteppedPositionPath path, Vector3d end) {
        boolean isSamePlace = nodes.get(nodes.size() - 1).area.getDistance(end) == 0;
        if(path == null || isSamePlace) {
            next.add(new Node(Area.at(end), PLAYER_WEIGHT));
            return PLAYER_WEIGHT;
        }

        double ret = 0;
        for(SteppedPositionPath.Step step : path.getSteps()) {
            next.add(new Node(Area.at(step.position()), step.tickOffset()));
            ret += step.tickOffset();
        }

        return ret;
    }

    private List<Node> getOpenNodes() {
        int first = nodes.size() - 1;
        double left = most;
        while(first > 0 && left > 0) {
            left -= nodes.get(first).weight;
            first--;
        }

        return nodes.subList(first, nodes.size());
    }

    private Area getRest() {
        Area ret = at(most);
        for(Node node : getOpenNodes().subList(1, getOpenNodes().size())) {
            ret = ret.join(node.area);
        }

        return ret;
    }

    private Area at(double left) {
        int idx = nodes.size() - 1;
        while(idx > 0 && left >= nodes.get(idx).weight) {
            left -= nodes.get(idx).weight;
            idx--;
        }

        Node node = nodes.get(idx);

        return idx == 0 ? node.area : node.area.towards(nodes.get(idx - 1).area, left / node.weight);
    }

    @Override
    GlideState advance() {
        if(steps == 0) {
            return this;
        }

        double part = (steps - 1.0) / steps;

        return new PathGlide(arrivals, steps - 1, nodes, least * part, most * part);
    }

    @Override
    GlideState join(GlideState other) {
        PathGlide path = (PathGlide) other;
        List<Node> joined = path.most > most ? path.nodes : nodes;
        if(path.nodes.size() == nodes.size()) {
            joined = new ArrayList<>(joined);
            joined.set(0, new Node(nodes.get(0).area.join(path.nodes.get(0).area), 0));
        }

        return new PathGlide(arrivals, steps, joined, Math.min(least, path.least), Math.max(most, path.most));
    }

    @Override
    Area getArea() {
        Area ret = at(least).join(at(most));
        double left = 0;
        for(int i = nodes.size() - 1; i >= 0; i--) {
            if(left > least && left < most) {
                ret = ret.join(nodes.get(i).area);
            }

            left += nodes.get(i).weight;
        }

        return ret;
    }
}
