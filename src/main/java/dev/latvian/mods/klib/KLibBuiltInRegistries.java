package dev.latvian.mods.klib;

import dev.latvian.mods.klib.environment.KLibEnvironmentAttributes;
import dev.latvian.mods.klib.net.SyncCustomRegistriesTask;
import dev.latvian.mods.klib.particle.KLibParticles;
import dev.latvian.mods.klib.platform.PlatformHelper;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class KLibBuiltInRegistries {
	public static final List<Function<ServerConfigurationPacketListenerImpl, ConfigurationTask>> CONFIGURATION_TASKS = new ArrayList<>();

	public static final RegistryAccess.Frozen STATIC_REGISTRY_ACCESS = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
	public static RegistryAccess.Frozen SERVER_REGISTRY_ACCESS = STATIC_REGISTRY_ACCESS;
	public static RegistryAccess.Frozen CLIENT_REGISTRY_ACCESS = STATIC_REGISTRY_ACCESS;

	static {
		CONFIGURATION_TASKS.add(SyncCustomRegistriesTask::new);
	}

	public static RegistryAccess getRegistryAccess(boolean client) {
		return client ? CLIENT_REGISTRY_ACCESS : SERVER_REGISTRY_ACCESS;
	}

	public static RegistryAccess getRegistryAccess() {
		return getRegistryAccess(PlatformHelper.INSTANCE.getCurrentThreadType().isClient());
	}

	public static void init() {
		KLibParticles.init();
		KLibEnvironmentAttributes.init();
	}

	public static void registerAll(Predicate<ResourceKey<?>> registryPredicate) {
		if (registryPredicate.test(Registries.PARTICLE_TYPE)) {
			for (var entry : KLibParticles.REGISTRY) {
				Registry.register(BuiltInRegistries.PARTICLE_TYPE, entry.first(), entry.second().get());
			}
		}

		if (registryPredicate.test(Registries.ATTRIBUTE_TYPE)) {
			for (var entry : KLibEnvironmentAttributes.TYPE_REGISTRY) {
				Registry.register(BuiltInRegistries.ATTRIBUTE_TYPE, entry.first(), entry.second().get());
			}
		}

		if (registryPredicate.test(Registries.ENVIRONMENT_ATTRIBUTE)) {
			for (var entry : KLibEnvironmentAttributes.REGISTRY) {
				Registry.register(BuiltInRegistries.ENVIRONMENT_ATTRIBUTE, entry.first(), entry.second().get());
			}
		}
	}
}
