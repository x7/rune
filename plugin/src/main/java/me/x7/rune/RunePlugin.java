package me.x7.rune;

import com.github.retrooper.packetevents.PacketEvents;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import me.x7.rune.api.RuneApi;
import me.x7.rune.command.RuneCommand;
import me.x7.rune.config.Folder;
import me.x7.rune.packet.PacketIds;
import me.x7.rune.packet.PacketRouter;
import me.x7.rune.platform.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public class RunePlugin extends JavaPlugin {

    private static final long REFRESH_TICKS = 40;

    private Rune rune;

    @Override
    public void onLoad() {
        System.setProperty("com.viaversion.handlePingsAsInvAcknowledgements", "true");
        rune = new Rune(getLogger(), new Folder(getDataFolder().toPath()), new Tasks(this));
        rune.load();

        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().getSettings().reEncodeByDefault(false).checkForUpdates(false).fullStackTrace(true);
        PacketIds.fixOldVersions();
        PacketEvents.getAPI().load();
        PacketEvents.getAPI().getEventManager().registerListener(new PacketRouter(rune.players()));
    }

    @Override
    public void onEnable() {
        PacketEvents.getAPI().init();
        if(!isEnabled()) {
            return;
        }

        Bukkit.getServicesManager().register(RuneApi.class, rune.players(), this, ServicePriority.Normal);
        JoinListener listener = new JoinListener(rune);
        Bukkit.getPluginManager().registerEvents(listener, this);
        getCommand("rune").setExecutor(new RuneCommand(rune, getDescription().getVersion()));
        rune.tasks().every(() -> rune.players().all().forEach(player -> player.run(player::onTick)), 1);
        new SeatListener(rune).start(this);
        rune.tasks().everyPlayer(listener::refresh, REFRESH_TICKS);

        int missed = Bukkit.getOnlinePlayers().size();
        if(missed > 0) {
            getLogger().warning(missed + " players were online before Rune started, they are tracked after they rejoin");
        }
    }

    @Override
    public void onDisable() {
        PacketEvents.getAPI().terminate();
    }

    public Rune getRune() {
        return rune;
    }
}
