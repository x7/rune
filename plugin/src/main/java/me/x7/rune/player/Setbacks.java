package me.x7.rune.player;

import me.x7.rune.Rune;
import me.x7.rune.platform.Tasks;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.concurrent.TimeUnit;

public class Setbacks {

    private static final long MAX_TIME = TimeUnit.SECONDS.toNanos(5);

    private final Rune rune;
    private final RunePlayer player;
    private Position safe;
    private volatile boolean running;
    private volatile long started;

    Setbacks(Rune rune, RunePlayer player) {
        this.rune = rune;
        this.player = player;
    }

    public void onMove(Move move) {
        if(move.kind == Move.Kind.TELEPORT) {
            running = false;
            safe = move.to;

            return;
        }

        if(!isRunning() && move.to.onGround && player.world().isStandingOn(move.to)) {
            safe = move.to;
        }
    }

    public void start() {
        Player bukkit = player.getPlayer();
        if(!rune.settings().setbacks || isRunning() || safe == null || bukkit == null) {
            return;
        }

        started = System.nanoTime();
        running = true;
        Position target = safe;
        rune.tasks().at(bukkit, () -> run(bukkit, target));
    }

    private void run(Player bukkit, Position target) {
        Position now = player.movement().getPosition();
        Location place = new Location(bukkit.getWorld(), target.x, target.y, target.z, now.yaw, now.pitch);
        Tasks.teleport(bukkit, place, worked -> running = running && worked);
    }

    public void onWorldChange() {
        safe = null;
        running = false;
    }

    public boolean isRunning() {
        return running && System.nanoTime() - started < MAX_TIME;
    }
}
