package dev.latvian.mods.klib.icon;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.codec.MCCodecs;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.color.Color;
import dev.latvian.mods.klib.registry.DynamicType;
import net.minecraft.data.AtlasIds;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.resources.Identifier;

public record AtlasSpriteIcon(AtlasSprite sprite, Color tint) implements Icon {
	public static final DynamicType<Icon> TYPE = DynamicType.create(
		"atlas_sprite",
		RecordCodecBuilder.mapCodec(i -> i.group(
			MCCodecs.ATLAS_SPRITE.fieldOf("sprite").forGetter(AtlasSpriteIcon::sprite),
			Color.CODEC.optionalFieldOf("tint", Color.WHITE).forGetter(AtlasSpriteIcon::tint)
		).apply(i, AtlasSpriteIcon::new)),
		CompositeStreamCodec.of(
			MCStreamCodecs.ATLAS_SPRITE, AtlasSpriteIcon::sprite,
			KLibStreamCodecs.optional(Color.STREAM_CODEC, Color.WHITE), AtlasSpriteIcon::tint,
			AtlasSpriteIcon::new
		)
	);

	public static AtlasSpriteIcon block(Identifier sprite) {
		return new AtlasSpriteIcon(new AtlasSprite(AtlasIds.BLOCKS, sprite), Color.WHITE);
	}

	public static AtlasSpriteIcon item(Identifier sprite) {
		return new AtlasSpriteIcon(new AtlasSprite(AtlasIds.ITEMS, sprite), Color.WHITE);
	}

	@Override
	public DynamicType<Icon> type() {
		return TYPE;
	}
}
