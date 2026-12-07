package dev.latvian.mods.klib.core.mixin.client;

import com.mojang.blaze3d.platform.Transparency;
import dev.latvian.mods.klib.core.api.client.KLibReloadableTexture;
import net.minecraft.client.renderer.texture.ReloadableTexture;
import net.minecraft.client.renderer.texture.TextureContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ReloadableTexture.class)
public abstract class ReloadableTextureMixin implements KLibReloadableTexture {
	@Unique
	private Transparency klib$transparency = Transparency.NONE;

	@Inject(method = "apply", at = @At("HEAD"))
	private void klib$apply(TextureContents contents, CallbackInfo ci) {
		klib$transparency = contents.image().computeTransparency();
	}

	@Override
	public Transparency klib$getTransparency() {
		return klib$transparency;
	}
}
