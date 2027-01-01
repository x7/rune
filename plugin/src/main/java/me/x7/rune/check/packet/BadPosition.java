package me.x7.rune.check.packet;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.world.Location;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientVehicleMove;
import me.x7.rune.check.Check;
import me.x7.rune.check.CheckInfo;
import me.x7.rune.check.CheckType;
import me.x7.rune.player.Position;
import me.x7.rune.player.RunePlayer;

public class BadPosition extends Check {

    public static final CheckInfo INFO = new CheckInfo("BadPosition", CheckType.PACKET, "Sends a place that can't exist", 1);

    public BadPosition(RunePlayer player, CheckInfo info) {
        super(player, info);
    }

    @Override
    public void onReceive(PacketReceiveEvent event) {
        if(event.getPacketType() == PacketType.Play.Client.VEHICLE_MOVE) {
            WrapperPlayClientVehicleMove packet = new WrapperPlayClientVehicleMove(event);
            test(event, packet.getPosition(), packet.getYaw(), packet.getPitch());

            return;
        }

        if(!WrapperPlayClientPlayerFlying.isFlying(event.getPacketType())) {
            return;
        }

        WrapperPlayClientPlayerFlying packet = new WrapperPlayClientPlayerFlying(event);
        Location sent = packet.getLocation();
        Vector3d place = packet.hasPositionChanged() ? sent.getPosition() : Vector3d.zero();
        boolean hasRotation = packet.hasRotationChanged();
        test(event, place, hasRotation ? sent.getYaw() : 0, hasRotation ? sent.getPitch() : 0);
    }

    private void test(PacketReceiveEvent event, Vector3d place, float yaw, float pitch) {
        if(!Position.isNumber(place) || !Position.isNumber(yaw, pitch)) {
            block(event, "not a number");
            return;
        }

        if(!Position.isInWorld(place) && !player.movement().teleports().isWaiting()) {
            block(event, "outside the world");
        }
    }
}
