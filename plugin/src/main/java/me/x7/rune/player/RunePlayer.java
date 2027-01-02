package me.x7.rune.player;

import com.github.retrooper.packetevents.netty.channel.ChannelHelper;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.player.User;
import me.x7.rune.Rune;
import me.x7.rune.api.RuneUser;
import me.x7.rune.check.Check;
import me.x7.rune.check.Violations;
import me.x7.rune.entity.Entities;
import me.x7.rune.lag.Transactions;
import me.x7.rune.platform.Bedrock;
import me.x7.rune.text.Texts;
import me.x7.rune.world.ClientWorld;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class RunePlayer implements RuneUser {

    private final Rune rune;
    private final User user;
    private final boolean bedrock;
    private final Transactions transactions;
    private final Movement movement = new Movement(this);
    private final Velocities velocities = new Velocities(this);
    private final Actions actions = new Actions(movement);
    private final Body body = new Body();
    private final Ride ride = new Ride(this);
    private final ClientWorld world = new ClientWorld();
    private final Entities entities = new Entities();
    private final Setbacks setbacks;
    private final Violations violations;
    private volatile List<Check> checks = Collections.emptyList();
    private volatile Player player;
    private volatile String brand = "unknown";
    private volatile int entityId = -1;
    private volatile boolean playing;
    private volatile boolean bypassing;
    private volatile boolean alerts;
    private String worldName = "";

    public RunePlayer(Rune rune, User user) {
        this.rune = rune;
        this.user = user;
        bedrock = Bedrock.isBedrock(user.getUUID());
        transactions = new Transactions(user);
        setbacks = new Setbacks(rune, this);
        violations = new Violations(rune, this);
        createChecks();
    }

    public void createChecks() {
        checks = bedrock ? Collections.emptyList() : rune.checks().create(this);
    }

    public void eachCheck(Consumer<Check> task) {
        if(!playing) {
            return;
        }

        for(Check check : checks) {
            task.accept(check);
        }
    }

    public void onJoin(Player player, boolean isBypassing, boolean canAlert) {
        this.player = player;
        bypassing = isBypassing;
        alerts = canAlert && rune.settings().alertsOnJoin;
    }

    public void refresh(boolean isBypassing, boolean canAlert) {
        bypassing = isBypassing;
        alerts = alerts && canAlert;
    }

    public void onWorld(int entityId, String worldName) {
        this.entityId = entityId;
        playing = true;
        if(worldName.equals(this.worldName)) {
            return;
        }

        this.worldName = worldName;
        transactions.onPossible(entities::clear);
        transactions.onArrival(this::enter);
    }

    private void enter() {
        world.clear();
        setbacks.onWorldChange();
    }

    public void onTick() {
        if(!playing || bedrock) {
            return;
        }

        long timeout = rune.settings().answerTimeout;
        if(timeout > 0 && transactions.isSilentFor(timeout)) {
            playing = false;
            kick();

            return;
        }

        transactions.send();
    }

    private void kick() {
        Player bukkit = player;
        if(bukkit == null) {
            user.closeConnection();
            return;
        }

        rune.tasks().at(bukkit, () -> bukkit.kickPlayer(Texts.legacy(rune.messages().get("timeout-kick"))));
    }

    public void leavePlay() {
        playing = false;
    }

    public void run(Runnable task) {
        ChannelHelper.runInEventLoop(user.getChannel(), task);
    }

    public Transactions transactions() {
        return transactions;
    }

    public Movement movement() {
        return movement;
    }

    public Velocities velocities() {
        return velocities;
    }

    public Actions actions() {
        return actions;
    }

    public Body body() {
        return body;
    }

    public Ride ride() {
        return ride;
    }

    public ClientWorld world() {
        return world;
    }

    public Entities entities() {
        return entities;
    }

    public Setbacks setbacks() {
        return setbacks;
    }

    public Violations violations() {
        return violations;
    }

    public User getUser() {
        return user;
    }

    public Player getPlayer() {
        return player;
    }

    public int getEntityId() {
        return entityId;
    }

    public boolean isPlaying() {
        return playing;
    }

    public boolean hasAlerts() {
        return alerts;
    }

    public void setAlerts(boolean alerts) {
        this.alerts = alerts;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public ClientVersion getClient() {
        ClientVersion version = user.getClientVersion();

        return version == null ? ClientVersion.UNKNOWN : version;
    }

    public boolean hasOldCombat() {
        return getClient().isOlderThan(ClientVersion.V_1_9);
    }

    @Override
    public UUID getId() {
        return user.getUUID();
    }

    @Override
    public String getName() {
        return user.getName();
    }

    @Override
    public String getVersion() {
        return getClient().getReleaseName();
    }

    @Override
    public int getProtocol() {
        return getClient().getProtocolVersion();
    }

    @Override
    public String getBrand() {
        return brand;
    }

    @Override
    public int getPing() {
        return transactions.getPing();
    }

    @Override
    public boolean isBedrock() {
        return bedrock;
    }

    @Override
    public boolean isExempt() {
        return bedrock || bypassing && rune.settings().bypassPermission;
    }

    @Override
    public double getLevel(String check) {
        return violations.get(check);
    }
}
