package me.x7.rune;

import me.x7.rune.check.Alerts;
import me.x7.rune.check.CheckInfo;
import me.x7.rune.check.CheckRegistry;
import me.x7.rune.check.Check;
import me.x7.rune.check.Punishments;
import me.x7.rune.check.combat.HitBox;
import me.x7.rune.check.combat.Reach;
import me.x7.rune.check.packet.BadLook;
import me.x7.rune.check.packet.BadPosition;
import me.x7.rune.check.packet.BadSlot;
import me.x7.rune.check.packet.SelfHit;
import me.x7.rune.config.Folder;
import me.x7.rune.config.Problems;
import me.x7.rune.config.Settings;
import me.x7.rune.platform.Tasks;
import me.x7.rune.player.Players;
import me.x7.rune.player.RunePlayer;
import me.x7.rune.text.Messages;

import java.util.function.BiFunction;
import java.util.logging.Logger;

public class Rune {

    private final Logger logger;
    private final Folder folder;
    private final Tasks tasks;
    private final CheckRegistry checks;
    private final Players players = new Players(this);
    private final Alerts alerts = new Alerts(this);
    private final Punishments punishments = new Punishments(this);
    private volatile Settings settings;
    private volatile Messages messages;

    Rune(Logger logger, Folder folder, Tasks tasks) {
        this.logger = logger;
        this.folder = folder;
        this.tasks = tasks;
        checks = new CheckRegistry(folder);
        checks.register(BadLook.INFO, BadLook::new);
        checks.register(BadPosition.INFO, BadPosition::new);
        checks.register(BadSlot.INFO, BadSlot::new);
        checks.register(SelfHit.INFO, SelfHit::new);
        checks.register(Reach.INFO, Reach::new);
        checks.register(HitBox.INFO, HitBox::new);
    }

    public int load() {
        Problems problems = new Problems();
        settings = new Settings(folder.load("config.yml", problems));
        messages = new Messages(folder.load("messages.yml", problems));
        checks.load(problems);
        problems.all().forEach(logger::warning);
        players.all().forEach(RunePlayer::createChecks);

        return problems.all().size();
    }

    public void register(CheckInfo info, BiFunction<RunePlayer, CheckInfo, Check> factory) {
        checks.register(info, factory);
        load();
    }

    public Tasks tasks() {
        return tasks;
    }

    public CheckRegistry checks() {
        return checks;
    }

    public Players players() {
        return players;
    }

    public Alerts alerts() {
        return alerts;
    }

    public Punishments punishments() {
        return punishments;
    }

    public Settings settings() {
        return settings;
    }

    public Messages messages() {
        return messages;
    }
}
