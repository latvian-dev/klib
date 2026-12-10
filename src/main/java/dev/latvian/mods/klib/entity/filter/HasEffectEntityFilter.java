package dev.latvian.mods.klib.entity.filter;

import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.registry.DynamicType;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public record HasEffectEntityFilter(Holder<MobEffect> effect) implements EntityFilter {
	public static DynamicType<EntityFilter> TYPE = DynamicType.create(
		"has_effect",
		"effect",
		MobEffect.CODEC,
		MCStreamCodecs.safeHolderRegistry(BuiltInRegistries.MOB_EFFECT),
		HasEffectEntityFilter::new,
		HasEffectEntityFilter::effect
	);

	@Override
	public DynamicType<EntityFilter> type() {
		return TYPE;
	}

	@Override
	public boolean test(Entity entity) {
		return entity instanceof LivingEntity living && living.hasEffect(effect);
	}
}
