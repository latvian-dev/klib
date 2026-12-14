package dev.latvian.mods.klib.client;

import dev.latvian.mods.klib.KLib;
import dev.latvian.mods.klib.KLibBuiltInRegistries;
import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.klib.gradient.GradientImageLoader;
import dev.latvian.mods.klib.icon.AtlasSpriteIcon;
import dev.latvian.mods.klib.icon.ItemIcon;
import dev.latvian.mods.klib.icon.SimpleColorIcon;
import dev.latvian.mods.klib.icon.TextureIcon;
import dev.latvian.mods.klib.icon.renderer.AtlasSpriteIconRenderState;
import dev.latvian.mods.klib.icon.renderer.IconRenderingRegistryEvent;
import dev.latvian.mods.klib.icon.renderer.ItemIconRenderState;
import dev.latvian.mods.klib.icon.renderer.SimpleColorIconRenderState;
import dev.latvian.mods.klib.icon.renderer.TextureIconRenderState;
import dev.latvian.mods.klib.net.SyncKLibConfigDataPayload;
import dev.latvian.mods.klib.net.SyncKLibConfigDataResponsePayload;
import dev.latvian.mods.klib.net.SyncKLibGameDataPayload;
import dev.latvian.mods.klib.platform.NeoClientPlatformHelper;
import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.registry.CustomRegistry;
import dev.latvian.mods.klib.registry.CustomRegistryMetaInfo;
import dev.latvian.mods.klib.registry.CustomRegistryUpdateCallback;
import dev.latvian.mods.klib.registry.CustomRegistryValueInfo;
import dev.latvian.mods.klib.registry.RefType;
import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.klib.util.ID;
import dev.latvian.mods.klib.visual.LineVisual;
import dev.latvian.mods.klib.visual.ShapeVisual;
import dev.latvian.mods.klib.visual.TexturedCubeVisual;
import dev.latvian.mods.klib.visual.renderer.LineVisualRenderState;
import dev.latvian.mods.klib.visual.renderer.ShapeVisualRenderState;
import dev.latvian.mods.klib.visual.renderer.TexturedCubeVisualRenderState;
import dev.latvian.mods.klib.visual.renderer.VisualRenderingRegistryEvent;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.client.multiplayer.ClientConfigurationPacketListenerImpl;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoader;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Mod(value = KLib.ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = KLib.ID, value = Dist.CLIENT)
public class KLibClientMod {
	public KLibClientMod(ModContainer mod, IEventBus bus) {
		PlatformHelper.INSTANCE = new NeoClientPlatformHelper(mod);
	}

	@SubscribeEvent
	public static void setup(FMLClientSetupEvent event) {
		ModLoader.postEvent(new IconRenderingRegistryEvent());
		ModLoader.postEvent(new VisualRenderingRegistryEvent());
	}

	@SubscribeEvent
	public static void addReloadListeners(AddClientReloadListenersEvent event) {
		event.addListener(ID.klib("gradient"), new GradientImageLoader(RefType.CLIENT));
	}

	@SubscribeEvent
	public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
		KLibKeys.register(event);
	}

	@SubscribeEvent
	public static void registerClientPayloadHandlers(RegisterClientPayloadHandlersEvent event) {
		event.register(SyncKLibConfigDataPayload.TYPE, KLibClientMod::handleConfigDataSync);
		event.register(SyncKLibGameDataPayload.TYPE, KLibClientMod::handleGameDataSync);
	}

	private static void handleConfigDataSync(SyncKLibConfigDataPayload payload, IPayloadContext context) {
		boolean sharedScope = context.connection().isMemoryConnection();

		var registryAccess = ((ClientConfigurationPacketListenerImpl) context.listener()).receivedRegistries;
		var map = payload.registries().stream().collect(Collectors.toMap(CustomRegistryMetaInfo::registryId, Function.identity()));

		var dataTypes = new ReferenceOpenHashSet<>(DataType.getAll().stream().map(DataType::key).toList());
		var missingTypes = new ArrayList<String>();

		for (var dataType : payload.dataTypes()) {
			if (!dataTypes.contains(dataType)) {
				missingTypes.add(dataType);
			}
		}

		if (!missingTypes.isEmpty()) {
			context.connection().disconnect(Component.literal("Server has KLib DataTypes that client does not:\n\n" + String.join("\n", missingTypes)));
			return;
		}

		var missingRegistries = new ArrayList<String>();

		for (var registry : payload.registries()) {
			if (!CustomRegistry.ALL.containsKey(registry.registryId())) {
				missingRegistries.add(registry.registryId());
			}
		}

		if (!missingRegistries.isEmpty()) {
			context.connection().disconnect(Component.literal("Server has KLib CustomRegistries that client does not:\n\n" + String.join("\n", missingRegistries)));
			return;
		}

		for (var registry : CustomRegistry.ALL.values()) {
			var info = map.get(registry.registryId());
			registry.readMeta(Cast.to(info));
			registry.readValues(List.of(), registryAccess, payload.platformType(), CustomRegistryUpdateCallback.Type.REMOTE_CONFIG, sharedScope);
		}

		KLibBuiltInRegistries.CLIENT_REGISTRY_ACCESS = registryAccess;

		if (context.listener().hasChannel(SyncKLibConfigDataResponsePayload.TYPE)) {
			context.reply(new SyncKLibConfigDataResponsePayload(PlatformHelper.INSTANCE.getPlatform()));
		}
	}

	private static void handleGameDataSync(SyncKLibGameDataPayload payload, IPayloadContext context) {
		boolean sharedScope = context.connection().isMemoryConnection();

		var registryAccess = context.player().registryAccess();
		var map = payload.values().stream().collect(Collectors.toMap(CustomRegistryValueInfo::registryId, Function.identity()));

		for (var registry : CustomRegistry.ALL.values()) {
			var info = map.get(registry.registryId());
			registry.readValues(info == null ? List.of() : info.valueInfos(), registryAccess, payload.platformType(), CustomRegistryUpdateCallback.Type.REMOTE_PLAY, sharedScope);
		}
	}

	@SubscribeEvent
	public static void clientTagsPacketReceived(TagsUpdatedEvent.ClientPacketReceived event) {
		KLibBuiltInRegistries.CLIENT_REGISTRY_ACCESS = (RegistryAccess.Frozen) event.getRegistries();
	}

	@SubscribeEvent
	public static void disconnectedEvent(ClientPlayerNetworkEvent.LoggingOut event) {
		if (event.getConnection() != null) {
			KLibBuiltInRegistries.CLIENT_REGISTRY_ACCESS = KLibBuiltInRegistries.STATIC_REGISTRY_ACCESS;
			CustomRegistry.release();
		}
	}

	@SubscribeEvent
	public static void registerIconRendering(IconRenderingRegistryEvent event) {
		event.register(SimpleColorIcon.TYPE, SimpleColorIconRenderState::new, SimpleColorIconRenderState::extract, SimpleColorIconRenderState::draw);
		event.register(TextureIcon.TYPE, TextureIconRenderState::new, TextureIconRenderState::extract, TextureIconRenderState::draw);
		event.register(ItemIcon.TYPE, ItemIconRenderState::new, ItemIconRenderState::extract, ItemIconRenderState::draw);
		event.register(AtlasSpriteIcon.TYPE, AtlasSpriteIconRenderState::new, AtlasSpriteIconRenderState::extract, AtlasSpriteIconRenderState::draw);
	}

	@SubscribeEvent
	public static void registerVisualRendering(VisualRenderingRegistryEvent event) {
		event.register(ShapeVisual.TYPE, ShapeVisualRenderState::new, ShapeVisualRenderState::extract);
		event.register(TexturedCubeVisual.TYPE, TexturedCubeVisualRenderState::new, TexturedCubeVisualRenderState::extract);
		event.register(LineVisual.TYPE, LineVisualRenderState::new, LineVisualRenderState::extract);
	}
}
