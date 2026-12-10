package dev.latvian.mods.klib.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.MCCodecs;
import dev.latvian.mods.klib.codec.MCStreamCodecs;
import dev.latvian.mods.klib.data.DataType;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.ClientAsset;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public record SkinTexture(ClientAsset.Texture asset, boolean slim) {
	public static final SkinTexture WIDE_STEVE = new SkinTexture("entity/player/wide/steve", false);
	public static final SkinTexture WIDE_ALEX = new SkinTexture("entity/player/wide/alex", false);
	public static final SkinTexture WIDE_ARI = new SkinTexture("entity/player/wide/ari", false);
	public static final SkinTexture WIDE_EFE = new SkinTexture("entity/player/wide/efe", false);
	public static final SkinTexture WIDE_KAI = new SkinTexture("entity/player/wide/kai", false);
	public static final SkinTexture WIDE_MAKENA = new SkinTexture("entity/player/wide/makena", false);
	public static final SkinTexture WIDE_NOOR = new SkinTexture("entity/player/wide/noor", false);
	public static final SkinTexture WIDE_SUNNY = new SkinTexture("entity/player/wide/sunny", false);
	public static final SkinTexture WIDE_ZURI = new SkinTexture("entity/player/wide/zuri", false);

	public static final List<SkinTexture> DEFAULT_WIDE = List.of(
		WIDE_STEVE,
		WIDE_ALEX,
		WIDE_ARI,
		WIDE_EFE,
		WIDE_KAI,
		WIDE_MAKENA,
		WIDE_NOOR,
		WIDE_SUNNY,
		WIDE_ZURI
	);

	public static final SkinTexture SLIM_STEVE = new SkinTexture("entity/player/slim/steve", true);
	public static final SkinTexture SLIM_ALEX = new SkinTexture("entity/player/slim/alex", true);
	public static final SkinTexture SLIM_ARI = new SkinTexture("entity/player/slim/ari", true);
	public static final SkinTexture SLIM_EFE = new SkinTexture("entity/player/slim/efe", true);
	public static final SkinTexture SLIM_KAI = new SkinTexture("entity/player/slim/kai", true);
	public static final SkinTexture SLIM_MAKENA = new SkinTexture("entity/player/slim/makena", true);
	public static final SkinTexture SLIM_NOOR = new SkinTexture("entity/player/slim/noor", true);
	public static final SkinTexture SLIM_SUNNY = new SkinTexture("entity/player/slim/sunny", true);
	public static final SkinTexture SLIM_ZURI = new SkinTexture("entity/player/slim/zuri", true);

	public static final List<SkinTexture> DEFAULT_SLIM = List.of(
		SLIM_STEVE,
		SLIM_ALEX,
		SLIM_ARI,
		SLIM_EFE,
		SLIM_KAI,
		SLIM_MAKENA,
		SLIM_NOOR,
		SLIM_SUNNY,
		SLIM_ZURI
	);

	public static final List<SkinTexture> DEFAULT = List.copyOf(Stream.concat(DEFAULT_WIDE.stream(), DEFAULT_SLIM.stream()).toList());

	public static final Codec<SkinTexture> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		MCCodecs.TEXTURE.fieldOf("texture").forGetter(SkinTexture::asset),
		Codec.BOOL.optionalFieldOf("slim", false).forGetter(SkinTexture::slim)
	).apply(instance, SkinTexture::new));

	public static final StreamCodec<ByteBuf, SkinTexture> STREAM_CODEC = CompositeStreamCodec.of(
		MCStreamCodecs.TEXTURE, SkinTexture::asset,
		ByteBufCodecs.BOOL, SkinTexture::slim,
		SkinTexture::new
	);

	public static final DataType<SkinTexture> DATA_TYPE = DataType.of("skin_texture", CODEC, STREAM_CODEC);
	public static final DataType<List<SkinTexture>> LIST_DATA_TYPE = DATA_TYPE.listOf("skin_texture_list");
	public static final DataType<Set<SkinTexture>> SET_DATA_TYPE = DATA_TYPE.setOf("skin_texture_set");

	private SkinTexture(String path, boolean slim) {
		this(new ClientAsset.ResourceTexture(ID.mc(path)), slim);
	}
}
