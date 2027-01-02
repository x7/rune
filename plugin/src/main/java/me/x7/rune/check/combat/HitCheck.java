package me.x7.rune.check.combat;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import me.x7.rune.check.Check;
import me.x7.rune.check.CheckInfo;
import me.x7.rune.entity.TrackedEntity;
import me.x7.rune.player.Move;
import me.x7.rune.player.RunePlayer;

import java.util.ArrayList;
import java.util.List;

abstract class HitCheck extends Check {

    private static final int DEBT_TICKS = 20;

    private final List<Hit> open = new ArrayList<>();
    private final Doubt doubt = new Doubt();
    private boolean hasDebt;
    private int debtTick;

    HitCheck(RunePlayer player, CheckInfo info) {
        super(player, info);
    }

    protected String findAtOnce(Hit hit) {
        return null;
    }

    protected abstract String find(Hit hit, double aim);

    @Override
    public void onAttack(PacketReceiveEvent event, int entityId, TrackedEntity target) {
        payDebt(event);
        Hit hit = Hit.read(player, target);
        if(hit == null) {
            return;
        }

        String found = findAtOnce(hit);
        if(found == null) {
            open.add(hit);
            return;
        }

        if(isCertain(hit)) {
            block(event, found);
        }
    }

    private void payDebt(PacketReceiveEvent event) {
        if(hasDebt && player.movement().getPace() - debtTick <= DEBT_TICKS) {
            event.setCancelled(true);
        }

        hasDebt = false;
    }

    private boolean isCertain(Hit hit) {
        return !hit.hasOwnRange() && doubt.confirm(player.movement().getPace());
    }

    @Override
    public void onMove(Move move) {
        if(move.kind == Move.Kind.TELEPORT) {
            open.clear();
        }

        if(move.kind == Move.Kind.DUPLICATE) {
            judgeOpen();
        }
    }

    @Override
    public void onTick() {
        judgeOpen();
    }

    private void judgeOpen() {
        open.forEach(this::judge);
        open.clear();
    }

    private void judge(Hit hit) {
        String found = find(hit, hit.getAim(player.movement().getPosition()));
        if(found == null) {
            doubt.ease();
            return;
        }

        if(isCertain(hit) && flag(found)) {
            hasDebt = true;
            debtTick = player.movement().getPace();
        }
    }
}
