package dev.latvian.mods.klib.entity.filter;

import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.entity.EntityUtils;
import dev.latvian.mods.klib.registry.DynamicType;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;

public record HasItemEntityFilter(Holder<Item> item) implements EntityFilter {
	public static DynamicType<EntityFilter> TYPE = DynamicType.create(
		"has_item",
		"item",
		Item.CODEC,
		MCStreamCodecs.safeHolderRegistry(BuiltInRegistries.ITEM),
		HasItemEntityFilter::new,
		HasItemEntityFilter::item
	);

	@Override
	public DynamicType<EntityFilter> type() {
		return TYPE;
	}

	@Override
	public boolean test(Entity entity) {
		return EntityUtils.hasItem(entity, stack -> stack.is(item));
	}
}
