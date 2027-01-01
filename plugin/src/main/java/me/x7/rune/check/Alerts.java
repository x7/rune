package me.x7.rune.check;

import me.x7.rune.Rune;
import me.x7.rune.platform.Senders;
import me.x7.rune.player.RunePlayer;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;

public class Alerts {

    private final Rune rune;

    public Alerts(Rune rune) {
        this.rune = rune;
    }

    public void onFlag(RunePlayer player, CheckInfo info, int level, String details) {
        boolean isWanted = level % rune.settings().alertEvery == 0 && !rune.messages().isEmpty("alert");
        if(!isWanted || !player.violations().startAlert(info)) {
            return;
        }

        Component text = rune.messages().get("alert",
                "player", player.getName(),
                "check", info.getName(),
                "level", level,
                "details", details,
                "version", player.getVersion(),
                "brand", player.getBrand(),
                "ping", player.getPing());
        for(RunePlayer staff : rune.players().all()) {
            if(staff.hasAlerts()) {
                staff.getUser().sendMessage(text);
            }
        }

        if(rune.settings().consoleAlerts) {
            Senders.send(Bukkit.getConsoleSender(), text);
        }
    }
}
