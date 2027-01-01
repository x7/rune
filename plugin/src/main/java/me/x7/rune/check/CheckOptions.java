package me.x7.rune.check;

import me.x7.rune.config.Conf;

public class CheckOptions {

    public final boolean enabled;
    public final boolean punish;
    public final int setback;

    CheckOptions(CheckInfo info, Conf conf) {
        enabled = conf.flag("enabled", true);
        punish = conf.flag("punish", true);
        setback = conf.number("setback", info.getSetback());
    }

    static String defaults(CheckInfo info) {
        return "\n# " + info.getDescription() + "\n"
                + info.getName() + ":\n"
                + "  enabled: true\n"
                + "  punish: true\n"
                + "  setback: " + info.getSetback() + "\n";
    }
}
