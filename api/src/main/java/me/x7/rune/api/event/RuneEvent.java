package me.x7.rune.api.event;

import me.x7.rune.api.RuneUser;
import org.bukkit.Bukkit;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;

public abstract class RuneEvent extends Event implements Cancellable {

    private final RuneUser user;
    private final String check;
    private final double level;
    private boolean cancelled;

    protected RuneEvent(RuneUser user, String check, double level) {
        super(!Bukkit.isPrimaryThread());
        this.user = user;
        this.check = check;
        this.level = level;
    }

    public RuneUser getUser() {
        return user;
    }

    public String getCheck() {
        return check;
    }

    public double getLevel() {
        return level;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}
