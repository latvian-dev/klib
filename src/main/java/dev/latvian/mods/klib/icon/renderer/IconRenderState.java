package dev.latvian.mods.klib.icon.renderer;

import dev.latvian.mods.klib.render.SubmitContext;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;

public abstract class IconRenderState {
	public int light = LightCoordsUtil.FULL_BRIGHT;
	public int overlay = OverlayTexture.NO_OVERLAY;
	public int outlineColor = 0;

	public abstract void submitIcon(SubmitContext ctx);
}
