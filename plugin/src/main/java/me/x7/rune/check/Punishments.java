package me.x7.rune.check;

import me.x7.rune.Rune;
import me.x7.rune.api.event.RunePunishEvent;
import me.x7.rune.config.Settings;
import me.x7.rune.player.RunePlayer;
import org.bukkit.Bukkit;

public class Punishments {

    private final Rune rune;

    public Punishments(Rune rune) {
        this.rune = rune;
    }

    public void onFlag(RunePlayer player, CheckInfo info, int level) {
        if(!rune.settings().punish) {
            return;
        }

        for(Settings.Step step : rune.settings().steps(info.getType())) {
            if(step.level == level) {
                rune.tasks().main(() -> run(player, info, step));
            }
        }
    }

    private void run(RunePlayer player, CheckInfo info, Settings.Step step) {
        String command = step.command
                .replace("{player}", player.getName())
                .replace("{check}", info.getName())
                .replace("{level}", String.valueOf(step.level));
        RunePunishEvent event = new RunePunishEvent(player, info.getName(), step.level, command);
        Bukkit.getPluginManager().callEvent(event);
        if(!event.isCancelled()) {
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), command);
        }
    }
}
