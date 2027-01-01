package me.x7.rune.check;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import me.x7.rune.entity.TrackedEntity;
import me.x7.rune.player.Move;
import me.x7.rune.player.RunePlayer;

public abstract class Check {

    protected final RunePlayer player;
    private final CheckInfo info;

    protected Check(RunePlayer player, CheckInfo info) {
        this.player = player;
        this.info = info;
    }

    public void onMove(Move move) {
    }

    public void onAttack(PacketReceiveEvent event, int entityId, TrackedEntity target) {
    }

    public void onTick() {
    }

    public void onReceive(PacketReceiveEvent event) {
    }

    public void onSend(PacketSendEvent event) {
    }

    protected boolean flag(String details) {
        return player.violations().flag(info, details);
    }

    protected void block(PacketReceiveEvent event, String details) {
        if(flag(details)) {
            event.setCancelled(true);
        }
    }

    public CheckInfo getInfo() {
        return info;
    }
}
