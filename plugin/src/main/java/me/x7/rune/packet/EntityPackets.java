package me.x7.rune.packet;

import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.type.EntityType;
import com.github.retrooper.packetevents.protocol.entity.type.EntityTypes;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.protocol.teleport.RelativeFlag;
import com.github.retrooper.packetevents.protocol.vector.positionpath.LinearPositionPath;
import com.github.retrooper.packetevents.protocol.vector.positionpath.PositionPath;
import com.github.retrooper.packetevents.protocol.vector.vecdelta.SteppedVecDelta;
import com.github.retrooper.packetevents.protocol.vector.vecdelta.VecDelta;
import com.github.retrooper.packetevents.util.Vector3d;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerDestroyEntities;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityPositionSync;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRelativeMove;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRelativeMoveAndRotation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityRotation;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityTeleport;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerMoveMinecart;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnEntity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnLivingEntity;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSpawnPlayer;
import me.x7.rune.entity.Flags;
import me.x7.rune.entity.TrackedEntity;
import me.x7.rune.player.RunePlayer;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

final class EntityPackets {

    private EntityPackets() {
    }

    static void register(Map<PacketTypeCommon, BiConsumer<RunePlayer, PacketSendEvent>> handlers) {
        handlers.put(PacketType.Play.Server.SPAWN_ENTITY, (player, event) -> {
            WrapperPlayServerSpawnEntity packet = new WrapperPlayServerSpawnEntity(event);
            spawn(player, packet.getEntityId(), packet.getUUID().orElse(null), packet.getEntityType(), packet.getPosition());
        });
        handlers.put(PacketType.Play.Server.SPAWN_LIVING_ENTITY, (player, event) -> {
            WrapperPlayServerSpawnLivingEntity packet = new WrapperPlayServerSpawnLivingEntity(event);
            spawn(player, packet.getEntityId(), packet.getEntityUUID(), packet.getEntityType(), packet.getPosition());
            onData(player, packet.getEntityId(), packet.getEntityMetadata());
        });
        handlers.put(PacketType.Play.Server.SPAWN_PLAYER, (player, event) -> {
            WrapperPlayServerSpawnPlayer packet = new WrapperPlayServerSpawnPlayer(event);
            spawn(player, packet.getEntityId(), packet.getUUID(), EntityTypes.PLAYER, packet.getPosition());
            onData(player, packet.getEntityId(), packet.getEntityMetadata());
        });
        handlers.put(PacketType.Play.Server.DESTROY_ENTITIES, EntityPackets::onDestroy);

        handlers.put(PacketType.Play.Server.ENTITY_RELATIVE_MOVE, (player, event) -> {
            WrapperPlayServerEntityRelativeMove packet = new WrapperPlayServerEntityRelativeMove(event);
            move(player, packet.getEntityId(), from -> pathFrom(from, packet.getDelta(), packet.getDeltaX(), packet.getDeltaY(), packet.getDeltaZ()));
        });
        handlers.put(PacketType.Play.Server.ENTITY_RELATIVE_MOVE_AND_ROTATION, (player, event) -> {
            WrapperPlayServerEntityRelativeMoveAndRotation packet = new WrapperPlayServerEntityRelativeMoveAndRotation(event);
            move(player, packet.getEntityId(), from -> pathFrom(from, packet.getDelta(), packet.getDeltaX(), packet.getDeltaY(), packet.getDeltaZ()));
        });
        handlers.put(PacketType.Play.Server.ENTITY_ROTATION, (player, event) ->
                move(player, new WrapperPlayServerEntityRotation(event).getEntityId(), LinearPositionPath::new));
        handlers.put(PacketType.Play.Server.ENTITY_TELEPORT, EntityPackets::onTeleport);
        handlers.put(PacketType.Play.Server.ENTITY_POSITION_SYNC, (player, event) -> {
            WrapperPlayServerEntityPositionSync packet = new WrapperPlayServerEntityPositionSync(event);
            move(player, packet.getId(), from -> packet.getPosition());
        });
        handlers.put(PacketType.Play.Server.MOVE_MINECART, EntityPackets::onMinecart);
        handlers.put(PacketType.Play.Server.ENTITY_METADATA, (player, event) -> {
            WrapperPlayServerEntityMetadata packet = new WrapperPlayServerEntityMetadata(event);
            onData(player, packet.getEntityId(), packet.getEntityMetadata());
        });
    }

    private static void spawn(RunePlayer player, int id, UUID uuid, EntityType type, Vector3d position) {
        boolean followsPaths = player.getClient().isNewerThanOrEquals(ClientVersion.V_26_3);
        boolean hidesTicks = !player.movement().sendsEveryTick();
        player.transactions().onPossible(() -> player.entities().add(new TrackedEntity(id, uuid, type, position, followsPaths, hidesTicks)));
    }

    private static void move(RunePlayer player, int id, Function<Vector3d, PositionPath> path) {
        change(player, id, entity -> entity.expect(path), TrackedEntity::arrive);
    }

    static void change(RunePlayer player, int id, Consumer<TrackedEntity> possible, Consumer<TrackedEntity> arrived) {
        AtomicReference<TrackedEntity> changed = new AtomicReference<>();
        player.transactions().onPossible(() -> player.entities().with(id, entity -> {
            changed.set(entity);
            possible.accept(entity);
        }));
        player.transactions().onArrival(() -> Optional.ofNullable(changed.get()).ifPresent(arrived));
    }

    private static PositionPath pathFrom(Vector3d from, VecDelta delta, double x, double y, double z) {
        return delta instanceof SteppedVecDelta ? delta.applyAsPath(from) : new LinearPositionPath(TrackedEntity.add(from, x, y, z));
    }

    private static void change(RunePlayer player, int id, Consumer<TrackedEntity> task) {
        player.transactions().onArrival(() -> player.entities().with(id, task));
    }

    private static void onDestroy(RunePlayer player, PacketSendEvent event) {
        for(int id : new WrapperPlayServerDestroyEntities(event).getEntityIds()) {
            AtomicReference<TrackedEntity> destroyed = new AtomicReference<>();
            player.transactions().onPossible(() -> destroyed.set(player.entities().get(id)));
            player.transactions().onArrival(() -> {
                player.entities().remove(id, destroyed.get());
                player.ride().leave(id);
            });
        }
    }

    private static void onTeleport(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerEntityTeleport packet = new WrapperPlayServerEntityTeleport(event);
        Vector3d target = packet.getPosition();
        RelativeFlag flags = packet.getRelativeFlags() == null ? RelativeFlag.NONE : packet.getRelativeFlags();
        move(player, packet.getEntityId(), from -> new LinearPositionPath(new Vector3d(
                target.x + (flags.has(RelativeFlag.X) ? from.x : 0),
                target.y + (flags.has(RelativeFlag.Y) ? from.y : 0),
                target.z + (flags.has(RelativeFlag.Z) ? from.z : 0)
        )));
    }

    private static void onMinecart(RunePlayer player, PacketSendEvent event) {
        WrapperPlayServerMoveMinecart packet = new WrapperPlayServerMoveMinecart(event);
        List<WrapperPlayServerMoveMinecart.MinecartStep> steps = packet.getLerpSteps();
        if(!steps.isEmpty()) {
            move(player, packet.getEntityId(), from -> new LinearPositionPath(steps.get(steps.size() - 1).getPosition()));
        }
    }

    private static void onData(RunePlayer player, int id, List<EntityData<?>> data) {
        Flags flags = Flags.read(data);
        if(id == player.getEntityId()) {
            onOwnData(player, flags, Flags.readUsingItem(data));
            return;
        }

        if(flags != null) {
            change(player, id, entity -> entity.setFlags(flags));
        }
    }

    private static void onOwnData(RunePlayer player, Flags flags, Boolean isUsingItem) {
        if(flags != null) {
            player.transactions().onArrival(() -> player.actions().onFlags(flags));
        }

        if(isUsingItem != null) {
            player.transactions().onArrival(() -> player.actions().setUsingItem(isUsingItem));
        }
    }
}
