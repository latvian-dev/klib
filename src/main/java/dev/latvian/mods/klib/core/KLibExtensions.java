package dev.latvian.mods.klib.core;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import dev.latvian.mods.klib.KLib;
import dev.latvian.mods.klib.KLibBuiltInRegistries;
import dev.latvian.mods.klib.core.api.KLibObject;
import dev.latvian.mods.klib.interpolation.WrappedEasingType;
import dev.latvian.mods.klib.net.CustomPayload;
import dev.latvian.mods.klib.net.KLibNet;
import dev.latvian.mods.klib.net.ServerContext;
import dev.latvian.mods.klib.util.GameUtils;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRules;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class KLibExtensions {
	public static MethodHandle getMethodHandle;
	public static MethodHandle setMethodHandle;

	private static Class<?> findClass(String name) throws ClassNotFoundException {
		var classLoader = KLibExtensions.class.getClassLoader();
		ClassLoader previousClassLoader = null;

		while (classLoader != null && classLoader != previousClassLoader) {
			try {
				return Class.forName(name, true, classLoader);
			} catch (Throwable ignored) {
				previousClassLoader = classLoader;
				classLoader = classLoader.getParent();
			}
		}

		throw new ClassNotFoundException(name);
	}

	public static void init(
		Function5<MinecraftServer, Integer, Integer, Boolean, Boolean, Void> setWeatherParameters,
		Function4<GameRules, GameRule<?>, Object, MinecraftServer, Void> setGameRule
	) {
		try {
			var lookup = MethodHandles.lookup();

			var c = findClass("dev.latvian.mods.klib.core.api.KLibObject");
			getMethodHandle = lookup.findVirtual(c, "klib$get", MethodType.methodType(Object.class, int.class));
			setMethodHandle = lookup.findVirtual(c, "klib$set", MethodType.methodType(void.class, int.class, Object.class));

			var b = findClass("dev.latvian.mods.klib.core.api.KLibBridge");
			lookup.findStaticVarHandle(b, "serverRegistryAccess", Supplier.class).set((Supplier<RegistryAccess.Frozen>) () -> KLibBuiltInRegistries.SERVER_REGISTRY_ACCESS);
			lookup.findStaticVarHandle(b, "configTasks", List.class).set(KLibNet.CONFIG_TASKS);
			lookup.findStaticVarHandle(b, "c2sConfigPackets", Map.class).set(KLibNet.C2S_CONFIG_PACKETS);
			lookup.findStaticVarHandle(b, "c2sGamePackets", Map.class).set(KLibNet.C2S_GAME_PACKETS);
			lookup.findStaticVarHandle(b, "s2cConfigPackets", Map.class).set(KLibNet.S2C_CONFIG_PACKETS);
			lookup.findStaticVarHandle(b, "s2cGamePackets", Map.class).set(KLibNet.S2C_GAME_PACKETS);
			lookup.findStaticVarHandle(b, "handleServerPacket", BiPredicate.class).set((BiPredicate<ServerboundCustomPayloadPacket, ServerCommonPacketListenerImpl>) (packet, listener) -> {
				var type = KLibNet.PAYLOAD_TYPES.get(packet.payload().type().id());

				if (type != null) {
					KLibNet.PACKET_HANDLER.get().accept((CustomPayload) packet.payload(), new ServerContext(GameUtils.getServer(listener), listener));
					return true;
				}

				return false;
			});
			lookup.findStaticVarHandle(b, "easingTypeCodec", UnaryOperator.class).set(WrappedEasingType.wrap());
			lookup.findStaticVarHandle(b, "setWeatherParameters", Function5.class).set(setWeatherParameters);
			lookup.findStaticVarHandle(b, "setGameRule", Function4.class).set(setGameRule);
			lookup.findStaticVarHandle(b, "initServerGamePacketListenerImpl", BiConsumer.class).set((BiConsumer<ServerGamePacketListenerImpl, PacketListener>) (game, config) -> KLibExtensions.set(game, 1, config == null ? null : KLibExtensions.get(config, 1)));
			lookup.findStaticVarHandle(b, "syncServerPlayer", Function3.class).set((Function3<ServerPlayer, ServerLevel, Integer, Void>) (player, level, type) -> {
				KLib.sync(player, level, type);
				return null;
			});

			KLib.LOGGER.info("KLibExtensions initialized");
		} catch (Throwable ex) {
			throw new RuntimeException("Couldn't load KLibExtensions", ex);
		}
	}

	public static Object getRaw(Object object, int id) {
		if (object instanceof KLibObject ext) {
			return ext.klib$get(id);
		} else if (object == null) {
			throw new NullPointerException("Can't get property " + id + ", object is null");
		}

		try {
			return getMethodHandle.invoke(object, id);
		} catch (Throwable ex) {
			throw new RuntimeException("Failed to invoke KLibObject#klib$get", ex);
		}
	}

	public static <T> T get(Object object, int id) {
		return (T) getRaw(object, id);
	}

	public static void set(Object object, int id, Object value) {
		if (object instanceof KLibObject ext) {
			ext.klib$set(id, value);
			return;
		} else if (object == null) {
			throw new NullPointerException("Can't set property " + id + ", object is null");
		}

		try {
			setMethodHandle.invoke(object, id, value);
		} catch (Throwable ex) {
			throw new RuntimeException("Failed to invoke KLibObject#klib$set", ex);
		}
	}

	public static <K, V> V compute(K object, int id, Function<K, V> factory) {
		var value = getRaw(object, id);

		if (value == null) {
			value = factory.apply(object);
			set(object, id, value);
		}

		return (V) value;
	}
}
