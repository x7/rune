package me.x7.rune.check.packet;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientHeldItemChange;
import me.x7.rune.check.Check;
import me.x7.rune.check.CheckInfo;
import me.x7.rune.check.CheckType;
import me.x7.rune.player.Actions;
import me.x7.rune.player.RunePlayer;

public class BadSlot extends Check {

    public static final CheckInfo INFO = new CheckInfo("BadSlot", CheckType.PACKET, "Picks a hotbar slot that doesn't exist", 0);

    public BadSlot(RunePlayer player, CheckInfo info) {
        super(player, info);
    }

    @Override
    public void onReceive(PacketReceiveEvent event) {
        if(event.getPacketType() != PacketType.Play.Client.HELD_ITEM_CHANGE) {
            return;
        }

        int slot = new WrapperPlayClientHeldItemChange(event).getSlot();
        if(!Actions.isSlot(slot)) {
            block(event, "slot " + slot);
        }
    }
}
