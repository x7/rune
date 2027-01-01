package me.x7.rune.check.packet;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.x7.rune.check.Check;
import me.x7.rune.check.CheckInfo;
import me.x7.rune.check.CheckType;
import me.x7.rune.entity.TrackedEntity;
import me.x7.rune.player.RunePlayer;

public class SelfHit extends Check {

    public static final CheckInfo INFO = new CheckInfo("SelfHit", CheckType.PACKET, "Hits themselves", 0);

    public SelfHit(RunePlayer player, CheckInfo info) {
        super(player, info);
    }

    @Override
    public void onAttack(PacketReceiveEvent event, int entityId, TrackedEntity target) {
        boolean hasArrived = player.transactions().getAnswered() > 0;
        if(entityId == player.getEntityId() && target == null && hasArrived) {
            block(event, "own id " + entityId);
        }
    }
}
