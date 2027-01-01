package me.x7.rune.platform;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper.packetevents.protocol.player.User;
import me.x7.rune.text.Texts;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public final class Senders {

    private Senders() {
    }

    public static void send(CommandSender sender, Component text) {
        User user = sender instanceof Player ? PacketEvents.getAPI().getPlayerManager().getUser(sender) : null;
        if(user == null) {
            sender.sendMessage(Texts.legacy(text));
            return;
        }

        user.sendMessage(text);
    }
}
