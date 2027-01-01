package me.x7.rune.check;

import me.x7.rune.Rune;
import me.x7.rune.api.event.RuneFlagEvent;
import me.x7.rune.player.RunePlayer;
import org.bukkit.Bukkit;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

public class Violations {

    private static class Level {

        private final int value;
        private final long time = System.nanoTime();

        Level(int value) {
            this.value = value;
        }
    }

    private final Rune rune;
    private final RunePlayer player;
    private final Map<String, Level> levels = new ConcurrentHashMap<>();
    private final Map<String, Long> alerted = new ConcurrentHashMap<>();

    public Violations(Rune rune, RunePlayer player) {
        this.rune = rune;
        this.player = player;
    }

    public boolean flag(CheckInfo info, String details) {
        CheckOptions options = rune.checks().options(info);
        if(options == null || !options.enabled || player.isExempt()) {
            return false;
        }

        int level = get(info.getName()) + 1;
        RuneFlagEvent event = new RuneFlagEvent(player, info.getName(), level, details);
        Bukkit.getPluginManager().callEvent(event);
        if(event.isCancelled()) {
            return false;
        }

        levels.put(info.getName(), new Level(level));
        rune.alerts().onFlag(player, info, level, details);
        if(options.setback > 0 && level >= options.setback) {
            player.setbacks().start();
        }

        if(options.punish) {
            rune.punishments().onFlag(player, info, level);
        }

        return true;
    }

    boolean startAlert(CheckInfo info) {
        long now = System.nanoTime();
        Long last = alerted.get(info.getName());
        if(last != null && now - last < rune.settings().alertCooldown) {
            return false;
        }

        alerted.put(info.getName(), now);

        return true;
    }

    public int get(String check) {
        Level level = levels.get(check);
        boolean isOver = level == null || System.nanoTime() - level.time > rune.settings().resetAfter;

        return isOver ? 0 : level.value;
    }

    public Map<String, Integer> all() {
        Map<String, Integer> ret = new TreeMap<>();
        for(String check : levels.keySet()) {
            if(get(check) > 0) {
                ret.put(check, get(check));
            }
        }

        return ret;
    }
}
