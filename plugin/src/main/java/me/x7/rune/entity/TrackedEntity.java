package me.x7.rune.entity;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.entity.type.EntityType;
import com.github.retrooper.packetevents.util.Vector3d;

import java.util.UUID;

public class TrackedEntity {

    private static final double STEPS = 4096;

    private final int id;
    private final UUID uuid;
    private final EntityType type;
    private Vector3d position;
    private Flags flags;

    public TrackedEntity(int id, UUID uuid, EntityType type, Vector3d position) {
        this.id = id;
        this.uuid = uuid;
        this.type = type;
        this.position = position;
    }

    private static double add(double from, double delta) {
        boolean isOld = PacketEvents.getAPI().getServerManager().getVersion().isOlderThan(ServerVersion.V_1_9);
        if(isOld || delta == 0) {
            return from + delta;
        }

        return (Math.round(from * STEPS) + Math.round(delta * STEPS)) / STEPS;
    }

    public void moveBy(double x, double y, double z) {
        position = new Vector3d(add(position.x, x), add(position.y, y), add(position.z, z));
    }

    public void moveTo(Vector3d position) {
        this.position = position;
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
