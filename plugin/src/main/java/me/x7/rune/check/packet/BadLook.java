package me.x7.rune.check.packet;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientPlayerFlying;
import me.x7.rune.check.Check;
import me.x7.rune.check.CheckInfo;
import me.x7.rune.check.CheckType;
import me.x7.rune.player.RunePlayer;

public class BadLook extends Check {

    public static final CheckInfo INFO = new CheckInfo("BadLook", CheckType.PACKET, "Looks further up or down than the game allows", 0);
    private static final float LIMIT = 90;

    public BadLook(RunePlayer player, CheckInfo info) {
        super(player, info);
    }

    @Override
    public void onReceive(PacketReceiveEvent event) {
        if(!WrapperPlayClientPlayerFlying.isFlying(event.getPacketType())) {
            return;
        }

        WrapperPlayClientPlayerFlying packet = new WrapperPlayClientPlayerFlying(event);
        float pitch = packet.getLocation().getPitch();
        boolean isGiven = pitch == player.movement().getTeleportPitch();
        if(packet.hasRotationChanged() && Math.abs(pitch) > LIMIT && !isGiven) {
            block(event, "pitch " + pitch);
        }
    }
}
