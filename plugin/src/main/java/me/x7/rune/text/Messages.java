package me.x7.rune.text;

import me.x7.rune.config.Conf;
import me.x7.rune.platform.Senders;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

public class Messages {

    private final Conf conf;

    public Messages(Conf conf) {
        this.conf = conf;
    }

    public Component get(String key, Object... values) {
        String text = conf.get(key).replace("{prefix}", conf.get("prefix"));

        return Texts.parse(text, values);
    }

    public void send(CommandSender sender, String key, Object... values) {
        if(!conf.get(key).isEmpty()) {
            Senders.send(sender, get(key, values));
        }
    }

    public boolean isEmpty(String key) {
        return conf.get(key).isEmpty();
    }
}
