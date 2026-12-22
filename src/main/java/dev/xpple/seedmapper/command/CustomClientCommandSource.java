package dev.xpple.seedmapper.command;

import com.github.cubiomes.Cubiomes;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.viaversion.viafabricplus.ViaFabricPlus;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import com.viaversion.viaversion.protocols.v26_3to26_4.Protocol26_3To26_4;
import com.viaversion.viaversion.protocols.v26_3to26_4.storage.ProtocolStorables26_4;
import dev.xpple.seedmapper.MixinConfigPlugin;
import dev.xpple.seedmapper.command.arguments.SeedResolutionArgument;
import dev.xpple.seedmapper.command.arguments.VersionArgument;
import dev.xpple.seedmapper.config.Configs;
import dev.xpple.seedmapper.mixin.simplewaypoints.SerializationHelperInvoker;
import dev.xpple.seedmapper.util.SeedDatabaseHelper;
import dev.xpple.seedmapper.util.SeedIdentifier;
import dev.xpple.simplewaypoints.api.SimpleWaypointsAPI;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.Optionull;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ClientSuggestionContext;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import oshi.annotation.concurrent.ThreadSafe;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;

import static dev.xpple.seedmapper.util.ChatBuilder.*;

public class CustomClientCommandSource extends ClientSuggestionContext implements FabricClientCommandSource {

    private final Minecraft client;
    private final Entity entity;
    private final Vec3 position;
    private final Vec2 rotation;
    private final ClientLevel level;
    private final boolean attended;
    private final Map<String, Object> meta;

    public CustomClientCommandSource(ClientPacketListener listener, Minecraft minecraft, Entity entity, Vec3 position, Vec2 rotation, ClientLevel level, boolean attended, PermissionSet permissionSet, Map<String, Object> meta) {
        super(listener, minecraft, permissionSet);

        this.client = minecraft;
        this.entity = entity;
        this.position = position;
        this.rotation = rotation;
        this.level = level;
        this.attended = attended;
        this.meta = meta;
    }

    public static CustomClientCommandSource of(FabricClientCommandSource source) {
        if (source instanceof CustomClientCommandSource custom) {
            return custom;
        }
        return new CustomClientCommandSource(source.getClient().getConnection(), source.getClient(), source.getEntity(), source.getPosition(), source.getRotation(), source.getLevel(), source.attended(), source.permissions(), new HashMap<>());
    }

    @Override
    @ThreadSafe
    public void sendFeedback(Component message) {
        sendFeedback(this, message);
    }

    @ThreadSafe
    public static void sendFeedback(@Nullable CustomClientCommandSource source, Component message) {
        Minecraft minecraft = getClient(source);
        Runnable action = () -> {
            minecraft.gui.hud.getChat().addClientSystemMessage(message);
            minecraft.getNarrator().saySystemChatQueued(message);
        };
        if (minecraft.isSameThread()) {
            action.run();
        } else {
            minecraft.schedule(action);
        }
    }

    @Override
    @ThreadSafe
    public void sendError(Component message) {
        sendError(this, message);
    }

    @ThreadSafe
    public static void sendError(@Nullable CustomClientCommandSource source, Component message) {
        sendFeedback(source, error(Component.empty().append(message)));
    }

    @Override
    public Minecraft getClient() {
        return this.client;
    }

    public static Minecraft getClient(@Nullable CustomClientCommandSource source) {
        return Optional.ofNullable(source).map(FabricClientCommandSource::getClient).orElse(Minecraft.getInstance());
    }

    @Override
    public LocalPlayer getPlayer() {
        return getPlayer(this);
    }

    public static LocalPlayer getPlayer(@Nullable CustomClientCommandSource source) {
        LocalPlayer player = getClient(source).player;
        assert player != null;
        return player;
    }

    @Override
    public Entity getEntity() {
        return this.entity;
    }

    @Override
    public Vec3 getPosition() {
        return this.position;
    }

    @Override
    public Vec2 getRotation() {
        return this.rotation;
    }

    @Override
    public ClientLevel getLevel() {
        return this.level;
    }

    public static ClientLevel getLevel(@Nullable CustomClientCommandSource source) {
        ClientLevel level = Optional.ofNullable(source)
            .map(FabricClientCommandSource::getLevel)
            .orElse(Minecraft.getInstance().level);
        assert level != null;
        return level;
    }

    @Override
    public @Nullable Object getMeta(String key) {
        return this.meta.get(key);
    }

    @Override
    public boolean attended() {
        return this.attended;
    }

    public CustomClientCommandSource withEntity(Entity entity) {
        return new CustomClientCommandSource(this.client.getConnection(), this.client, entity, this.position, this.rotation, this.level, this.attended, this.permissions(), this.meta);
    }

    public CustomClientCommandSource withPosition(Vec3 position) {
        return new CustomClientCommandSource(this.client.getConnection(), this.client, this.entity, position, this.rotation, this.level, this.attended, this.permissions(), this.meta);
    }

    public CustomClientCommandSource withRotation(Vec2 rotation) {
        return new CustomClientCommandSource(this.client.getConnection(), this.client, this.entity, this.position, rotation, this.level, this.attended, this.permissions(), this.meta);
    }

    public CustomClientCommandSource withLevel(ClientLevel level) {
        return new CustomClientCommandSource(this.client.getConnection(), this.client, this.entity, this.position, this.rotation, level, this.attended, this.permissions(), this.meta);
    }

    public CustomClientCommandSource withMeta(String key, Object value) {
        this.meta.put(key, value);
        return this;
    }

    public Pair<SeedResolutionArgument.SeedResolution.Method, SeedIdentifier> getSeed() throws CommandSyntaxException {
        return getSeedOrThrow(this);
    }

    public static Optional<Pair<SeedResolutionArgument.SeedResolution.Method, SeedIdentifier>> getSeed(@Nullable CustomClientCommandSource source) {
        if (source != null) {
            if (source.getMeta("seed") instanceof Long seed) {
                return Optional.of(Pair.of(SeedResolutionArgument.SeedResolution.Method.COMMAND_SOURCE, new SeedIdentifier(seed)));
            }
        }

        SeedIdentifier seed;
        for (SeedResolutionArgument.SeedResolution.Method method : Configs.SeedResolutionOrder) {
            seed = switch (method) {
                case COMMAND_SOURCE -> throw new AssertionError();
                case SEED_CONFIG -> Configs.Seed;
                case SAVED_SEEDS_CONFIG -> {
                    String key = SimpleWaypointsAPI.getInstance().getWorldIdentifier(Minecraft.getInstance());
                    yield Optionull.map(key, k -> Configs.SavedSeeds.get(SerializationHelperInvoker.invokeUpgradeWorldIdentifier(k)));
                }
                case ONLINE_DATABASE -> {
                    // match SeedCrackerX's key format
                    Minecraft minecraft = Minecraft.getInstance();
                    ClientPacketListener clientPacketListener = minecraft.getConnection();
                    if (clientPacketListener == null) {
                        yield null;
                    }
                    String key = clientPacketListener.getConnection().getRemoteAddress().toString();
                    OptionalLong biomeZoomSeed = getBiomeZoomSeed();
                    yield SeedDatabaseHelper.getSeed(key, biomeZoomSeed.isPresent() ? biomeZoomSeed.getAsLong() : null);
                }
            };
            if (seed != null) {
                return Optional.of(Pair.of(method, seed));
            }
        }
        return Optional.empty();
    }

    public static Pair<SeedResolutionArgument.SeedResolution.Method, SeedIdentifier> getSeedOrThrow(@Nullable CustomClientCommandSource source) throws CommandSyntaxException {
        return getSeed(source).orElseThrow(CommandExceptions.NO_SEED_AVAILABLE_EXCEPTION::create);
    }

    public int getDimension() {
        return getDimension(this);
    }

    public static int getDimension(@Nullable CustomClientCommandSource source) {
        return Optional.ofNullable(source)
            .map(s -> s.getMeta("dimension"))
            .flatMap(m -> Optional.ofNullable(m instanceof Integer dimension ? dimension : null))
            .orElseGet(() -> inferDimension(getLevel(source).dimensionType()));
    }

    public int getVersion() throws CommandSyntaxException {
        return getVersionOrThrow(this);
    }

    public static Either<Integer, CommandSyntaxException> getVersion(@Nullable CustomClientCommandSource source) {
        return Optional.ofNullable(source)
            .map(s -> s.getMeta("version"))
            .flatMap(m -> Optional.ofNullable(m instanceof Integer version ? version : null))
            .map(Either::<Integer, CommandSyntaxException>left)
            .or(() -> getSeed(source)
                .map(Pair::getSecond)
                .flatMap(s -> Optional.ofNullable(s.hasVersion() ? s.version() : null))
                .map(Either::left))
            .orElseGet(() -> {
                try {
                    return Either.left(VersionArgument.version().parse(new StringReader(SharedConstants.getCurrentVersion().name())));
                } catch (CommandSyntaxException e) {
                    return Either.right(e);
                }
            });
    }

    public static int getVersionOrThrow(@Nullable CustomClientCommandSource source) throws CommandSyntaxException {
        Either<Integer, CommandSyntaxException> result = getVersion(source);
        if (result.right().isPresent()) {
            throw result.right().get();
        }
        return result.left().orElseThrow();
    }

    public int getGeneratorFlags() throws CommandSyntaxException {
        return getGeneratorFlagsOrThrow(this);
    }

    public static Either<Integer, CommandSyntaxException> getGeneratorFlags(@Nullable CustomClientCommandSource source) {
        return Optional.ofNullable(source)
            .map(s -> s.getMeta("generatorFlags"))
            .flatMap(m -> Optional.ofNullable(m instanceof Integer flags ? flags : null))
            .map(Either::<Integer, CommandSyntaxException>left)
            .or(() -> getSeed(source)
                .map(Pair::getSecond)
                .map(SeedIdentifier::generatorFlags)
                .map(Either::left))
            .orElseGet(() -> Either.right(CommandExceptions.NO_SEED_AVAILABLE_EXCEPTION.create()));
    }

    public static int getGeneratorFlagsOrThrow(@Nullable CustomClientCommandSource source) throws CommandSyntaxException {
        Either<Integer, CommandSyntaxException> result = getGeneratorFlags(source);
        if (result.right().isPresent()) {
            throw result.right().get();
        }
        return result.left().orElseThrow();
    }

    public static OptionalLong getBiomeZoomSeed() {
        if (!MixinConfigPlugin.VIAFABRICPLUS_AVAILABLE) {
            return OptionalLong.empty();
        }
        UserConnection userConnection = ViaFabricPlus.api().userConnection();
        if (userConnection == null) {
            return OptionalLong.empty();
        }
        if (ViaFabricPlus.api().targetVersion().newerThanOrEqualTo(ProtocolVersion.v26_4)) {
            return OptionalLong.empty();
        }
        // there is a slight chance of desync here, this gets updated before `minecraft.level` is
        return OptionalLong.of(userConnection.<ProtocolStorables26_4>storables(Protocol26_3To26_4.class).biomeZoomSeed());
    }

    public static int inferDimension(DimensionType dimensionType) {
        return switch (dimensionType.skybox()) {
            case NONE -> Cubiomes.DIM_NETHER();
            case OVERWORLD -> Cubiomes.DIM_OVERWORLD();
            case END -> Cubiomes.DIM_END();
        };
    }
}
