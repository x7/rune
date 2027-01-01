package me.x7.rune.platform;

import me.x7.rune.util.Reflect;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public class Tasks {

    private static final boolean FOLIA = Reflect.exists("io.papermc.paper.threadedregions.RegionizedServer");

    private final Plugin plugin;

    public Tasks(Plugin plugin) {
        this.plugin = plugin;
    }

    public boolean isFolia() {
        return FOLIA;
    }

    private static Object global() {
        return Reflect.call(Bukkit.getServer(), "getGlobalRegionScheduler");
    }

    public void main(Runnable task) {
        if(!plugin.isEnabled()) {
            return;
        }

        if(FOLIA) {
            Reflect.call(global(), "execute", plugin, task);
            return;
        }

        Bukkit.getScheduler().runTask(plugin, task);
    }

    public void every(Runnable task, long ticks) {
        if(FOLIA) {
            Consumer<Object> run = any -> task.run();
            Reflect.call(global(), "runAtFixedRate", plugin, run, ticks, ticks);

            return;
        }

        Bukkit.getScheduler().runTaskTimer(plugin, task, ticks, ticks);
    }

    public void everyPlayer(Consumer<Player> task, long ticks) {
        every(() -> {
            for(Player player : new ArrayList<>(Bukkit.getOnlinePlayers())) {
                at(player, () -> task.accept(player));
            }
        }, ticks);
    }

    public void at(Player player, Runnable task) {
        if(!plugin.isEnabled()) {
            return;
        }

        if(FOLIA) {
            Reflect.call(Reflect.call(player, "getScheduler"), "execute", plugin, task, null, 1L);
            return;
        }

        if(Bukkit.isPrimaryThread()) {
            task.run();
            return;
        }

        Bukkit.getScheduler().runTask(plugin, () -> {
            if(player.isOnline()) {
                task.run();
            }
        });
    }

    @SuppressWarnings("unchecked")
    public static void teleport(Player player, Location place, Consumer<Boolean> done) {
        if(FOLIA) {
            CompletableFuture<Boolean> result = (CompletableFuture<Boolean>) Reflect.call(player, "teleportAsync", place);
            result.thenAccept(done);

            return;
        }

        done.accept(player.teleport(place));
    }
}
