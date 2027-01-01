package me.x7.rune.player;

import com.github.retrooper.packetevents.util.Vector3d;

public class Knockback {

    public enum Source {
        VELOCITY,
        EXPLOSION,
        IMPULSE
    }

    public final Vector3d velocity;
    public final Source source;

    public Knockback(Vector3d velocity, Source source) {
        this.velocity = velocity;
        this.source = source;
    }

    public boolean isAdded() {
        return source != Source.VELOCITY;
    }
}
