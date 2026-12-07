package dev.latvian.mods.klib.render;

import dev.latvian.mods.klib.texture.KLibTextures;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public interface KLibRenderTypes {
	RenderType WHITE_OUTLINE_CULL = outlineCull(KLibTextures.WHITE.texturePath());

	static RenderType outlineCull(Identifier texture) {
		return RenderTypes.OUTLINE.apply(texture, true);
	}
}
