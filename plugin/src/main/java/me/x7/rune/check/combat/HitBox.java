package me.x7.rune.check.combat;

import me.x7.rune.check.CheckInfo;
import me.x7.rune.check.CheckType;
import me.x7.rune.player.RunePlayer;

public class HitBox extends HitCheck {

    public static final CheckInfo INFO = new CheckInfo("HitBox", CheckType.COMBAT, "Hits players without looking at them", 0);

    public HitBox(RunePlayer player, CheckInfo info) {
        super(player, info);
    }

    @Override
    protected String find(Hit hit, double aim) {
        return Double.isInfinite(aim) ? String.format("looked past them, %.2f blocks away", hit.getDistance()) : null;
    }
}
