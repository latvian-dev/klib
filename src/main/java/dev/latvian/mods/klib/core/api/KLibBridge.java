package dev.latvian.mods.klib.core.api;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.serialization.Codec;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.PacketListener;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.util.EasingType;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;

import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class KLibBridge {
	public static Supplier<RegistryAccess.Frozen> serverRegistryAccess;
	public static List<Function<ServerConfigurationPacketListenerImpl, ConfigurationTask>> configTasks;
	public static Map<Identifier, StreamCodec<? super FriendlyByteBuf, ?>> c2sConfigPackets;
	public static Map<Identifier, StreamCodec<? super RegistryFriendlyByteBuf, ?>> c2sGamePackets;
	public static Map<Identifier, StreamCodec<? super FriendlyByteBuf, ?>> s2cConfigPackets;
	public static Map<Identifier, StreamCodec<? super RegistryFriendlyByteBuf, ?>> s2cGamePackets;
	public static BiPredicate<ServerboundCustomPayloadPacket, ServerCommonPacketListenerImpl> handleServerPacket;
	public static UnaryOperator<Codec<EasingType>> easingTypeCodec;
	public static Function5<MinecraftServer, Integer, Integer, Boolean, Boolean, Void> setWeatherParameters;
	public static Function4<GameRules, GameRule<?>, Object, MinecraftServer, Void> setGameRule;
	public static BiConsumer<ServerGamePacketListenerImpl, PacketListener> initServerGamePacketListenerImpl;
	public static Function3<ServerPlayer, ServerLevel, Integer, Void> syncServerPlayer;
}
