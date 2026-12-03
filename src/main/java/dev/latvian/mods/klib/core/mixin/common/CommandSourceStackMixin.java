package dev.latvian.mods.klib.core.mixin.common;

import dev.latvian.mods.klib.core.api.KLibObject;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(CommandSourceStack.class)
public abstract class CommandSourceStackMixin implements KLibObject {
	@Shadow
	public abstract CommandSourceStack withAnchor(EntityAnchorArgument.Anchor anchor);

	@Shadow
	@Final
	private EntityAnchorArgument.Anchor anchor;

	@Unique
	private Object klib$custom;

	@Unique
	private Object klib$playerTarget;

	@Override
	public Object klib$get(int id) {
		return switch (id) {
			case 0 -> klib$custom;
			case 1 -> withAnchor(null).withAnchor(anchor);
			case 492 -> klib$playerTarget;
			default -> null;
		};
	}

	@Override
	public void klib$set(int id, Object value) {
		switch (id) {
			case 0 -> klib$custom = value;
			case 492 -> klib$playerTarget = value;
		}
	}
}
