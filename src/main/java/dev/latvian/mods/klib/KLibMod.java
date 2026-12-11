package dev.latvian.mods.klib;

import dev.latvian.mods.klib.command.KLibCommandArgumentTypes;
import dev.latvian.mods.klib.core.KLibExtensions;
import dev.latvian.mods.klib.gradient.GradientImageLoader;
import dev.latvian.mods.klib.net.SyncKLibConfigDataPayload;
import dev.latvian.mods.klib.net.SyncKLibConfigDataResponsePayload;
import dev.latvian.mods.klib.net.SyncKLibDataTask;
import dev.latvian.mods.klib.net.SyncKLibGameDataPayload;
import dev.latvian.mods.klib.platform.NeoPlatformHelper;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.registry.CustomRegistry;
import dev.latvian.mods.klib.registry.RefType;
import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.klib.util.ID;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(KLib.ID)
@EventBusSubscriber(modid = KLib.ID)
public class KLibMod {
	public KLibMod(ModContainer mod, IEventBus bus) {
		KLibExtensions.init(
			(server, clearTime, rainTime, raining, thundering) -> {
				server.setWeatherParameters(clearTime, rainTime, raining, thundering);
				return null;
			},
			(gameRules, rule, value, server) -> {
				gameRules.set(rule, Cast.to(value), server);
				return null;
			}
		);

		PlatformHelper.INSTANCE = new NeoPlatformHelper(mod);
		KLib.VERSION = mod.getModInfo().getVersion().toString();
		KLibCommandArgumentTypes.REGISTRY.register(bus);
		KLibBuiltInRegistries.init();
	}

	@SubscribeEvent
	public static void setup(FMLCommonSetupEvent event) {
		KLib.setup();
	}

	@SubscribeEvent
	public static void registerCommands(RegisterCommandsEvent event) {
		KLibCommands.register(event.getDispatcher(), event.getBuildContext());
	}

	@SubscribeEvent
	public static void addReloadListeners(AddServerReloadListenersEvent event) {
		event.addListener(ID.klib("gradient"), new GradientImageLoader(RefType.SERVER));
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void serverAboutToStart(ServerAboutToStartEvent event) {
		KLibBuiltInRegistries.SERVER_REGISTRY_ACCESS = event.getServer().registryAccess();
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void serverStopped(ServerStoppedEvent event) {
		KLibBuiltInRegistries.SERVER_REGISTRY_ACCESS = KLibBuiltInRegistries.STATIC_REGISTRY_ACCESS;
	}

	@SubscribeEvent
	public static void register(RegisterEvent event) {
		KLibBuiltInRegistries.registerAll(key -> event.getRegistryKey() == key);
	}

	@SubscribeEvent
	public static void registerConfigurationTasks(RegisterConfigurationTasksEvent event) {
		var listener = (ServerConfigurationPacketListenerImpl) event.getListener();

		for (var task : KLibBuiltInRegistries.CONFIGURATION_TASKS) {
			event.register(task.apply(listener));
		}
	}

	@SubscribeEvent
	public static void registerPackets(RegisterPayloadHandlersEvent event) {
		var registrar = event.registrar("1").optional();
		registrar.configurationToClient(SyncKLibConfigDataPayload.TYPE, SyncKLibConfigDataPayload.STREAM_CODEC);
		registrar.configurationToServer(SyncKLibConfigDataResponsePayload.TYPE, SyncKLibConfigDataResponsePayload.STREAM_CODEC, KLibMod::handleClientSyncCustomRegistriesTaskResponse);
		registrar.playToClient(SyncKLibGameDataPayload.TYPE, SyncKLibGameDataPayload.STREAM_CODEC);
	}

	private static void handleClientSyncCustomRegistriesTaskResponse(SyncKLibConfigDataResponsePayload payload, IPayloadContext context) {
		var listener = (ServerConfigurationPacketListenerImpl) context.listener();
		KLibExtensions.set(listener, 1, payload.platformType());
		KLib.LOGGER.info(CustomRegistry.ALL.size() + " registries synced to " + listener.getOwner().name());
		context.finishCurrentTask(SyncKLibDataTask.TYPE);
	}
}
