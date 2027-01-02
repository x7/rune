package me.x7.rune.entity;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.entity.type.EntityType;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.vector.positionpath.PositionPath;
import com.github.retrooper.packetevents.util.Vector3d;
import me.x7.rune.player.Recent;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;
import java.util.function.Function;

public class TrackedEntity {

    private static final double STEPS = 4096;

    private final int id;
    private final UUID uuid;
    private final EntityType type;
    private final Deque<Vector3d> expected = new ArrayDeque<>();
    private final Glide glide;
    private final Recent scale = new Recent(1);
    private Vector3d position;
    private Vector3d sent;
    private Flags flags;

    public TrackedEntity(int id, UUID uuid, EntityType type, Vector3d position, boolean followsPaths, boolean hidesTicks) {
        this.id = id;
        this.uuid = uuid;
        this.type = type;
        this.position = position;
        sent = position;
        glide = type == EntityTypes.PLAYER ? new Glide(position, followsPaths, hidesTicks) : null;
    }

    private static double add(double from, double delta) {
        boolean isOld = PacketEvents.getAPI().getServerManager().getVersion().isOlderThan(ServerVersion.V_1_9);
        if(isOld || delta == 0) {
            return from + delta;
        }

        return (Math.round(from * STEPS) + Math.round(delta * STEPS)) / STEPS;
    }

    public static Vector3d add(Vector3d from, double x, double y, double z) {
        return new Vector3d(add(from.x, x), add(from.y, y), add(from.z, z));
    }

    public void expect(Function<Vector3d, PositionPath> move) {
        PositionPath path = move.apply(sent);
        sent = path.getEndPosition();
        expected.add(sent);
        if(isPlayer()) {
            glide.expect(path);
        }
    }

    public void arrive() {
        position = expected.poll();
        if(isPlayer()) {
            glide.arrive();
        }
    }

    void onTick() {
        scale.onTick();
        if(isPlayer()) {
            glide.onTick();
        }
    }

    void lose() {
        if(isPlayer()) {
            glide.lose();
        }
    }

    public void expectScale(double value) {
        scale.expect(value);
    }

    public void arriveScale() {
        scale.arrive();
    }

    public boolean isPlayer() {
        return glide != null;
    }

    public Area getArea() {
        return glide.getArea();
    }

    public double getScale() {
        return scale.getHighest();
    }

    public void setFlags(Flags flags) {
        this.flags = flags;
    }

    public int getId() {
        return id;
    }

    public UUID getUuid() {
        return uuid;
    }

    public EntityType getType() {
        return type;
    }

    public Vector3d getPosition() {
        return position;
    }

    public boolean isSneaking() {
        return flags != null && flags.isSneaking();
    }

    public boolean isGliding() {
        return flags != null && flags.isGliding();
    }

    public boolean isSwimming() {
        return flags != null && flags.isSwimming();
    }
}
