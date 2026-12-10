package dev.latvian.mods.klib.icon;

import dev.latvian.mods.klib.registry.DynamicType;
import net.minecraft.world.item.ItemStack;

public record ItemIcon(ItemStack stack) implements Icon {
	public static final DynamicType<Icon> TYPE = DynamicType.create(
		"item",
		"item",
		ItemStack.OPTIONAL_CODEC,
		ItemStack.OPTIONAL_STREAM_CODEC,
		ItemIcon::new,
		ItemIcon::stack
	);

	@Override
	public DynamicType<Icon> type() {
		return TYPE;
	}
}
