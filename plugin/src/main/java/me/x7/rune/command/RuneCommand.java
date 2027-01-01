package me.x7.rune.command;

import me.x7.rune.Rune;
import me.x7.rune.player.Actions;
import me.x7.rune.player.RunePlayer;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

public class RuneCommand implements TabExecutor {

    private final Rune rune;
    private final String version;
    private final Map<String, BiConsumer<CommandSender, String[]>> actions = new HashMap<>();

    public RuneCommand(Rune rune, String version) {
        this.rune = rune;
        this.version = version;
        actions.put("alerts", (sender, args) -> toggleAlerts(sender));
        actions.put("info", this::showInfo);
        actions.put("reload", (sender, args) -> reload(sender));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String name = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        if(!actions.containsKey(name)) {
            rune.messages().send(sender, "commands.help", "version", version);
            return true;
        }

        if(!sender.hasPermission("rune." + name)) {
            rune.messages().send(sender, "commands.no-permission");
            return true;
        }

        actions.get(name).accept(sender, args);

        return true;
    }

    private void toggleAlerts(CommandSender sender) {
        if(!(sender instanceof Player)) {
            rune.messages().send(sender, "commands.only-players");
            return;
        }

        RunePlayer player = rune.players().getUser(((Player) sender).getUniqueId());
        if(player == null) {
            rune.messages().send(sender, "commands.not-tracked", "player", sender.getName());
            return;
        }

        player.setAlerts(!player.hasAlerts());
        rune.messages().send(sender, player.hasAlerts() ? "commands.alerts-on" : "commands.alerts-off");
    }

    private void reload(CommandSender sender) {
        int problems = rune.load();
        rune.messages().send(sender, problems == 0 ? "commands.reloaded" : "commands.reloaded-problems", "count", problems);
    }

    private void showInfo(CommandSender sender, String[] args) {
        String name = args.length > 1 ? args[1] : sender.getName();
        Player target = Bukkit.getPlayerExact(name);
        if(target == null) {
            rune.messages().send(sender, "commands.not-found", "player", name);
            return;
        }

        RunePlayer player = rune.players().getUser(target.getUniqueId());
        if(player == null) {
            rune.messages().send(sender, "commands.not-tracked", "player", target.getName());
            return;
        }

        player.run(() -> sendInfo(sender, player));
    }

    private void sendInfo(CommandSender sender, RunePlayer player) {
        rune.messages().send(sender, "commands.info",
                "player", player.getName(),
                "version", player.getVersion(),
                "brand", player.getBrand(),
                "bedrock", player.isBedrock() ? ", Bedrock" : "",
                "ping", player.getPing(),
                "waiting", player.transactions().getWaiting(),
                "position", player.movement().getPosition(),
                "state", state(player),
                "chunks", player.world().getLoaded(),
                "entities", player.entities().getCount(),
                "levels", levels(player));
    }

    private static String state(RunePlayer player) {
        Actions actions = player.actions();
        Map<String, Boolean> states = new LinkedHashMap<>();
        states.put("on ground", player.movement().getPosition().onGround);
        states.put("sprinting", actions.isSprinting());
        states.put("sneaking", actions.isSneaking());
        states.put("gliding", actions.isGliding());
        states.put("swimming", actions.isSwimming());
        states.put("using an item", actions.isUsingItem());
        states.put("flying", player.body().isFlying());
        states.put("riding", player.ride().isRiding());
        states.values().removeIf(isActive -> !isActive);

        return states.isEmpty() ? "nothing" : String.join(", ", states.keySet());
    }

    private static String levels(RunePlayer player) {
        Map<String, Integer> levels = player.violations().all();

        return levels.isEmpty() ? "none" : levels.entrySet().stream()
                .map(entry -> entry.getKey() + " x" + entry.getValue())
                .collect(Collectors.joining(", "));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
        if(args.length == 1) {
            return filter(Arrays.asList("alerts", "info", "reload"), args[0]).stream()
                    .filter(name -> sender.hasPermission("rune." + name))
                    .collect(Collectors.toList());
        }

        if(args.length == 2 && args[0].equalsIgnoreCase("info") && sender.hasPermission("rune.info")) {
            return filter(Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList()), args[1]);
        }

        return Collections.emptyList();
    }

    private static List<String> filter(List<String> names, String typed) {
        return names.stream()
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(typed.toLowerCase(Locale.ROOT)))
                .sorted()
                .collect(Collectors.toList());
    }
}
