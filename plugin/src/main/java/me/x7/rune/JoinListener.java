package me.x7.rune;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.netty.channel.ChannelHelper;
import com.github.retrooper.packetevents.protocol.player.User;
import me.x7.rune.player.RunePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

class JoinListener implements Listener {

    private static final String BYPASS = "rune.bypass";
    private static final String ALERTS = "rune.alerts";

    private final Rune rune;

    JoinListener(Rune rune) {
        this.rune = rune;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void onJoin(PlayerJoinEvent event) {
        Player bukkit = event.getPlayer();
        User user = PacketEvents.getAPI().getPlayerManager().getUser(bukkit);
        if(user == null) {
            return;
        }

        boolean isBypassing = bukkit.hasPermission(BYPASS);
        boolean canAlert = bukkit.hasPermission(ALERTS);
        ChannelHelper.runInEventLoop(user.getChannel(), () -> attach(user, bukkit, isBypassing, canAlert));
    }

    private void attach(User user, Player bukkit, boolean isBypassing, boolean canAlert) {
        RunePlayer player = rune.players().get(user);
        if(player != null) {
            player.onJoin(bukkit, isBypassing, canAlert);
        }
    }

    void refresh(Player bukkit) {
        RunePlayer player = rune.players().getUser(bukkit.getUniqueId());
        if(player != null) {
            player.refresh(bukkit.hasPermission(BYPASS), bukkit.hasPermission(ALERTS));
        }
    }
}
