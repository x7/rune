package me.x7.rune.config;

import me.x7.rune.check.CheckType;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class Settings {

    public static class Step {

        public final int level;
        public final String command;

        Step(int level, String command) {
            this.level = level;
            this.command = command;
        }
    }

    public final boolean alertsOnJoin;
    public final boolean consoleAlerts;
    public final int alertEvery;
    public final long alertCooldown;
    public final long resetAfter;
    public final boolean setbacks;
    public final boolean bypassPermission;
    public final long answerTimeout;
    public final boolean punish;

    private final Map<CheckType, List<Step>> steps = new EnumMap<>(CheckType.class);

    public Settings(Conf conf) {
        alertsOnJoin = conf.flag("alerts.on-join", true);
        consoleAlerts = conf.flag("alerts.console", true);
        alertEvery = Math.max(1, conf.number("alerts.every", 1));
        alertCooldown = TimeUnit.SECONDS.toNanos(conf.number("alerts.cooldown", 1));
        resetAfter = TimeUnit.SECONDS.toNanos(conf.number("violations.reset-after", 300));
        setbacks = conf.flag("setbacks", true);
        bypassPermission = conf.flag("bypass-permission", true);
        answerTimeout = TimeUnit.SECONDS.toNanos(conf.number("answer-timeout", 60));
        punish = conf.flag("punishments.enabled", false);
        for(CheckType type : CheckType.values()) {
            steps.put(type, readSteps(conf, "punishments." + type.name().toLowerCase(Locale.ROOT)));
        }
    }

    private static List<Step> readSteps(Conf conf, String path) {
        List<Step> ret = new ArrayList<>();
        for(String line : conf.list(path)) {
            String[] parts = line.split(":", 2);
            if(parts.length < 2 || !parts[0].trim().matches("\\d{1,6}")) {
                conf.problem(path, "'" + line + "' has to look like \"50: kick {player}\"");
                continue;
            }

            ret.add(new Step(Integer.parseInt(parts[0].trim()), parts[1].trim()));
        }

        return ret;
    }

    public List<Step> steps(CheckType type) {
        return steps.get(type);
    }
}
