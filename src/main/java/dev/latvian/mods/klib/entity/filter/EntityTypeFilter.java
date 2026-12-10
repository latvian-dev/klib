package dev.latvian.mods.klib.entity.filter;

import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.registry.DynamicType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;

public record EntityTypeFilter(EntityType<?> entityType) implements EntityFilter {
	public static DynamicType<EntityFilter> TYPE = DynamicType.create(
		"entity_type",
		"entity_type",
		BuiltInRegistries.ENTITY_TYPE.byNameCodec(),
		MCStreamCodecs.safeRegistry(BuiltInRegistries.ENTITY_TYPE),
		EntityTypeFilter::new,
		EntityTypeFilter::entityType,
		EntityTypes.PLAYER
	);

	@Override
	public DynamicType<EntityFilter> type() {
		return TYPE;
	}

	@Override
	public boolean test(Entity entity) {
		return entity.getType() == entityType;
	}
}
