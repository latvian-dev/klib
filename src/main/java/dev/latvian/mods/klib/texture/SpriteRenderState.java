package dev.latvian.mods.klib.texture;

import dev.latvian.mods.klib.color.TransparencyLevel;
import dev.latvian.mods.klib.util.client.EntityRenderTypes;
import dev.latvian.mods.klib.util.client.ImageUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;

public class SpriteRenderState {
	public Identifier texture;
	public UV uv;
	public TransparencyLevel transparency;

	public void extract(TextureAtlasSprite sprite) {
		texture = sprite.atlasLocation();
		uv = new UV(sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1());
		transparency = ImageUtils.from(sprite.contents().transparency());
	}

	public void extract(Identifier tex) {
		texture = tex;
		uv = UV.FULL;
		transparency = null;
	}

	public void max(TransparencyLevel level) {
		transparency = transparency.max(level);
	}

	public void extract(Minecraft mc, SpriteId spriteId) {
		extract(mc.getAtlasManager().get(spriteId));
	}

	public void extract(Minecraft mc, AtlasSprite sprite) {
		var atlas = mc.getAtlasManager().getAtlasOrThrow(sprite.atlas());
		extract(atlas.getSprite(sprite.sprite()));
	}

	public void extract(Minecraft mc, SpriteKey sprite) {
		if (sprite.isSpecial()) {
			extract(sprite.sprite());
		} else {
			var atlas = mc.getAtlasManager().getAtlasOrThrow(sprite.atlas());
			extract(atlas.getSprite(sprite.sprite()));
		}
	}


	public TransparencyLevel getTransparencyLevel(TransparencyLevel base) {
		return transparency == null ? base : transparency.max(base);
	}

	public RenderType getEntityRenderType(boolean cull, TransparencyLevel base) {
		return EntityRenderTypes.texture(texture, getTransparencyLevel(base), cull);
	}

	public RenderType getEntityRenderType(boolean cull, int alpha) {
		return getEntityRenderType(cull, alpha < 255 ? TransparencyLevel.TRANSLUCENT : TransparencyLevel.TRANSPARENT);
	}
}
