package me.x7.rune.player;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.manager.server.ServerVersion;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.teleport.RelativeFlag;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerPlayerPositionAndLook;

import java.util.ArrayDeque;
import java.util.Deque;

public class Teleports {

    private static final double TOLERANCE = 1.0E-5;

    private static class Pending {

        private final int id;
        private final double x;
        private final double y;
        private final double z;
        private final RelativeFlag relative;

        Pending(WrapperPlayServerPlayerPositionAndLook packet) {
            id = packet.getTeleportId();
            x = packet.getX();
            y = packet.getY();
            z = packet.getZ();
            relative = packet.getRelativeFlags();
        }

        private boolean fits(Position from, Position to) {
            return isNear(x, from.x, to.x, RelativeFlag.X) && isNear(y, from.y, to.y, RelativeFlag.Y) && isNear(z, from.z, to.z, RelativeFlag.Z);
        }

        private boolean isNear(double wanted, double from, double to, RelativeFlag flag) {
            double target = relative.has(flag) ? from + wanted : wanted;

            return Math.abs(target - to) < TOLERANCE;
        }
    }

    private final RunePlayer player;
    private final Deque<Pending> pending = new ArrayDeque<>();
    private Pending confirmed;

    Teleports(RunePlayer player) {
        this.player = player;
    }

    private boolean confirmsFirst() {
        boolean hasIds = PacketEvents.getAPI().getServerManager().getVersion().isNewerThanOrEquals(ServerVersion.V_1_9);

        return hasIds && player.getClient() != ClientVersion.V_1_21_2;
    }

    public void onSend(WrapperPlayServerPlayerPositionAndLook packet) {
        pending.add(new Pending(packet));
    }

    public void onConfirm(int id) {
        if(pending.stream().noneMatch(teleport -> teleport.id == id)) {
            return;
        }

        confirmed = pending.poll();
        while(confirmed.id != id) {
            confirmed = pending.poll();
        }
    }

    boolean accept(Position from, Position to) {
        return confirmsFirst() ? acceptConfirmed(from, to) : acceptByPlace(from, to);
    }

    private boolean acceptConfirmed(Position from, Position to) {
        boolean ret = confirmed != null && confirmed.fits(from, to);
        confirmed = null;

        return ret;
    }

    private boolean acceptByPlace(Position from, Position to) {
        if(pending.stream().noneMatch(teleport -> teleport.fits(from, to))) {
            return false;
        }

        Pending next = pending.poll();
        while(!next.fits(from, to)) {
            next = pending.poll();
        }

        return true;
    }

    public boolean isWaiting() {
        return confirmed != null || !pending.isEmpty();
    }
}
