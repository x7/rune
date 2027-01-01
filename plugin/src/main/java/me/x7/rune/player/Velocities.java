package me.x7.rune.player;

import com.github.retrooper.packetevents.event.PacketSendEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Velocities {

    private final RunePlayer player;
    private final List<Knockback> possible = new ArrayList<>();
    private Knockback last;
    private int lastTick;

    Velocities(RunePlayer player) {
        this.player = player;
    }

    public void onSend(PacketSendEvent event, Knockback knockback) {
        player.transactions().around(event, () -> possible.add(knockback), () -> settle(knockback));
    }

    private void settle(Knockback knockback) {
        possible.remove(knockback);
        last = knockback;
        lastTick = player.movement().getTick();
    }

    public List<Knockback> getPossible() {
        return Collections.unmodifiableList(possible);
    }

    public Knockback getLast() {
        return last;
    }

    public int getTicksSinceLast() {
        return last == null ? Integer.MAX_VALUE : player.movement().getTick() - lastTick;
    }
}
