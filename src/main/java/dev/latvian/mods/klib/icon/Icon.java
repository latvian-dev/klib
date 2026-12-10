package dev.latvian.mods.klib.icon;

import com.mojang.serialization.Codec;
import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.klib.registry.CustomRegistry;
import dev.latvian.mods.klib.registry.CustomRegistryType;
import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryValue;
import dev.latvian.mods.klib.registry.Ref;
import dev.latvian.mods.klib.registry.UnitType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public interface Icon extends CustomRegistryValue<Icon> {
	UnitType<Icon> EMPTY = UnitType.create("empty", EmptyIcon.INSTANCE);

	CustomRegistry<Icon> REGISTRY = CustomRegistry.<Icon>builder("icon").defaultType(EMPTY).requiresRegistries().build();
	Codec<Ref<Icon>> CODEC = REGISTRY.codec();
	StreamCodec<RegistryFriendlyByteBuf, Ref<Icon>> STREAM_CODEC = REGISTRY.streamCodec();
	DataType<Ref<Icon>> DATA_TYPE = REGISTRY.dataType();

	int PROPERTY_RENDERER = CustomRegistryType.newPropertyId();

	static void builtInTypes(CustomRegistryTypeCollector<Icon> registry) {
		registry.register(SimpleColorIcon.TYPE);
		registry.register(TextureIcon.TYPE);
		registry.register(ItemIcon.TYPE);
		registry.register(AtlasSpriteIcon.TYPE);
	}

	@Override
	default CustomRegistry<Icon> getRegistry() {
		return REGISTRY;
	}
}
