package me.x7.rune.player;

import com.github.retrooper.packetevents.protocol.player.User;
import me.x7.rune.Rune;
import me.x7.rune.api.RuneApi;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Players implements RuneApi {

    private final Rune rune;
    private final Map<User, RunePlayer> byUser = new ConcurrentHashMap<>();
    private final Map<UUID, RunePlayer> byId = new ConcurrentHashMap<>();

    public Players(Rune rune) {
        this.rune = rune;
    }

    public void add(User user) {
        RunePlayer player = new RunePlayer(rune, user);
        byUser.put(user, player);
        byId.put(player.getId(), player);
    }

    public void remove(User user) {
        RunePlayer player = byUser.remove(user);
        if(player != null) {
            byId.remove(player.getId(), player);
        }
    }

    public RunePlayer get(User user) {
        return user == null ? null : byUser.get(user);
    }

    public Collection<RunePlayer> all() {
        return byUser.values();
    }

    @Override
    public RunePlayer getUser(UUID id) {
        return byId.get(id);
    }

    @Override
    public Collection<RunePlayer> getUsers() {
        return all();
    }
}
