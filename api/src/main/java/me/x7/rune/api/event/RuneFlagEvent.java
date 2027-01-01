package me.x7.rune.api.event;

import me.x7.rune.api.RuneUser;
import org.bukkit.event.HandlerList;

public class RuneFlagEvent extends RuneEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final String details;

    public RuneFlagEvent(RuneUser user, String check, double level, String details) {
        super(user, check, level);
        this.details = details;
    }

    public String getDetails() {
        return details;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
