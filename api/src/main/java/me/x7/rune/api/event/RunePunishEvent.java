package me.x7.rune.api.event;

import me.x7.rune.api.RuneUser;
import org.bukkit.event.HandlerList;

public class RunePunishEvent extends RuneEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final String command;

    public RunePunishEvent(RuneUser user, String check, double level, String command) {
        super(user, check, level);
        this.command = command;
    }

    public String getCommand() {
        return command;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }
}
