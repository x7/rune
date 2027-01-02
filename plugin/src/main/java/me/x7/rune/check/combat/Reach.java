package me.x7.rune.check.combat;

import me.x7.rune.check.CheckInfo;
import me.x7.rune.check.CheckType;
import me.x7.rune.player.RunePlayer;

public class Reach extends HitCheck {

    public static final CheckInfo INFO = new CheckInfo("Reach", CheckType.COMBAT, "Hits players from further away than the game allows", 0);

    public Reach(RunePlayer player, CheckInfo info) {
        super(player, info);
    }

    private static String describe(Hit hit, double distance) {
        return distance > hit.getLimit() ? String.format("%.2f blocks away", distance) : null;
    }

    @Override
    protected String findAtOnce(Hit hit) {
        return describe(hit, hit.getDistance());
    }

    @Override
    protected String find(Hit hit, double aim) {
        return Double.isInfinite(aim) ? null : describe(hit, aim);
    }
}
