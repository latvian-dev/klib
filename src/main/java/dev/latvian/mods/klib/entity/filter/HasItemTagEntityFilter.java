package dev.latvian.mods.klib.entity.filter;

import dev.latvian.mods.klib.entity.EntityUtils;
import dev.latvian.mods.klib.registry.DynamicType;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;

public record HasItemTagEntityFilter(TagKey<Item> tag) implements EntityFilter {
	public static DynamicType<EntityFilter> TYPE = DynamicType.create(
		"has_item_tag",
		"tag",
		TagKey.codec(Registries.ITEM),
		TagKey.streamCodec(Registries.ITEM),
		HasItemTagEntityFilter::new,
		HasItemTagEntityFilter::tag
	);

	@Override
	public DynamicType<EntityFilter> type() {
		return TYPE;
	}

	@Override
	public boolean test(Entity entity) {
		return EntityUtils.hasItem(entity, stack -> stack.is(tag));
	}
}
