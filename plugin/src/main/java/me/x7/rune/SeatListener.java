package me.x7.rune;

import me.x7.rune.player.RunePlayer;
import me.x7.rune.util.Reflect;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

class SeatListener implements Listener {

    private static final Class<?> TICK_END = Reflect.type("com.destroystokyo.paper.event.server.ServerTickEndEvent");

    private final Rune rune;

    SeatListener(Rune rune) {
        this.rune = rune;
    }

    void start(Plugin plugin) {
        if(TICK_END == null || rune.tasks().isFolia()) {
            rune.tasks().everyPlayer(this::readSeat, 1);
            return;
        }

        Bukkit.getPluginManager().registerEvent(TICK_END.asSubclass(Event.class), this, EventPriority.MONITOR,
                (listener, event) -> Bukkit.getOnlinePlayers().forEach(this::readSeat), plugin);
    }

    private void readSeat(Player bukkit) {
        if(!bukkit.isInsideVehicle()) {
            return;
        }

        RunePlayer player = rune.players().getUser(bukkit.getUniqueId());
        if(player != null) {
            player.ride().readSeat(bukkit);
        }
    }
}
