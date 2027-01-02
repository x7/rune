package me.x7.rune.player;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.world.Location;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientTeleportConfirm;

public class Movement {

    private final RunePlayer player;
    private final Teleports teleports;
    private Position position = Position.ZERO;
    private boolean hasCollided;
    private int tick;
    private int duplicates;
    private int lastTeleport;
    private float teleportPitch;
    private float lastTickYaw;
    private boolean exact;

    Movement(RunePlayer player) {
        this.player = player;
        teleports = new Teleports(player);
    }

    public Move onFlying(WrapperPlayClientPlayerFlying packet) {
        player.ride().onTick();
        boolean hasPosition = packet.hasPositionChanged() && isUsable(packet.getLocation());
        Position from = position;
        Location sent = packet.getLocation();
        boolean hasRotation = packet.hasRotationChanged() && Position.isNumber(sent.getYaw(), sent.getPitch());
        Position to = new Position(
                hasPosition ? sent.getX() : from.x,
                hasPosition ? sent.getY() : from.y,
                hasPosition ? sent.getZ() : from.z,
                hasRotation ? sent.getYaw() : from.yaw,
                hasRotation ? sent.getPitch() : from.pitch,
                packet.isOnGround()
        );

        hasCollided = packet.isHorizontalCollision();

        return apply(new Move(from, to, find(from, to, hasPosition && hasRotation), hasPosition, hasRotation));
    }

    public Move onConfirm(WrapperPlayClientTeleportConfirm packet) {
        teleports.onConfirm(packet.getTeleportId());
        if(PacketEvents.getAPI().getServerManager().getVersion().isOlderThan(ServerVersion.V_26_3)) {
            return null;
        }

        Position to = new Position(packet.getX(), packet.getY(), packet.getZ(), packet.getYaw(), packet.getPitch(), false);
        if(!teleports.accept(position, to)) {
            return null;
        }

        return apply(new Move(position, to, Move.Kind.TELEPORT, true, true));
    }

    private Move apply(Move move) {
        position = move.to;
        exact = exact || move.hasPosition;
        duplicates += move.kind == Move.Kind.DUPLICATE ? 1 : 0;
        if(move.kind == Move.Kind.TELEPORT) {
            lastTeleport = tick;
            teleportPitch = move.to.pitch;
        }

        return move;
    }

    void follow(Vector3d place) {
        position = new Position(place.x, place.y, place.z, position.yaw, position.pitch, false);
        exact = false;
    }

    private boolean isUsable(Location place) {
        return Position.isInWorld(place.getPosition()) && (!player.ride().isRiding() || teleports.isWaiting());
    }

    private Move.Kind find(Position from, Position to, boolean isComplete) {
        if(!isComplete) {
            return Move.Kind.NORMAL;
        }

        if(teleports.accept(from, to)) {
            return Move.Kind.TELEPORT;
        }

        return repeatsMoves() && to.isSamePlace(from) ? Move.Kind.DUPLICATE : Move.Kind.NORMAL;
    }

    private boolean repeatsMoves() {
        ClientVersion version = player.getClient();

        return version.isNewerThanOrEquals(ClientVersion.V_1_17) && version.isOlderThan(ClientVersion.V_1_21);
    }

    public boolean sendsTickEnd() {
        return player.getClient().isNewerThanOrEquals(ClientVersion.V_1_21_2)
                && PacketEvents.getAPI().getServerManager().getVersion().isNewerThanOrEquals(ServerVersion.V_1_21_2);
    }

    public boolean sendsEveryTick() {
        return player.hasOldCombat() && hasOldServer() || sendsTickEnd();
    }

    private static boolean hasOldServer() {
        return PacketEvents.getAPI().getServerManager().getVersion().isOlderThan(ServerVersion.V_1_9);
    }

    public boolean endsTick(Move move) {
        boolean isFiller = hasOldServer() && !player.hasOldCombat() && !move.hasPosition && !move.hasRotation;

        return move.isNormal() && !sendsTickEnd() && !isFiller;
    }

    public void endTick() {
        tick++;
        lastTickYaw = position.yaw;
    }

    public Teleports teleports() {
        return teleports;
    }

    public Position getPosition() {
        return position;
    }

    public boolean isExact() {
        return exact;
    }

    public float getLastTickYaw() {
        return lastTickYaw;
    }

    public float getTeleportPitch() {
        return teleportPitch;
    }

    public boolean hasCollided() {
        return hasCollided;
    }

    public int getTick() {
        return tick;
    }

    public int getPace() {
        return tick + duplicates;
    }

    public int getTicksSinceTeleport() {
        return tick - lastTeleport;
    }
}
