package me.x7.rune.api;

import org.bukkit.Bukkit;

import java.util.Collection;
import java.util.UUID;

public interface RuneApi {

    static RuneApi get() {
        return Bukkit.getServicesManager().load(RuneApi.class);
    }

    RuneUser getUser(UUID id);

    Collection<? extends RuneUser> getUsers();
}
