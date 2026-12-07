package dev.latvian.mods.klib.core.api.client;

import com.mojang.blaze3d.platform.Transparency;

public interface KLibReloadableTexture {
	default Transparency klib$getTransparency() {
		return Transparency.NONE;
	}
}
