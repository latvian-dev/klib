package dev.latvian.mods.klib.core.mixin.neoforge;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.EasingType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(EasingType.class)
public interface EasingTypeMixin {
	@ModifyVariable(method = "registerSimple", at = @At("HEAD"), argsOnly = true, name = "easing")
	private static EasingType klib$namedEasingType(EasingType original, @Local(argsOnly = true, name = "id") String id) {
		return new EasingType() {
			@Override
			public float apply(float x) {
				return original.apply(x);
			}

			@Override
			public String toString() {
				return id;
			}
		};
	}
}
