package dev.latvian.mods.klib.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.klib.codec.CompositeStreamCodec;
import dev.latvian.mods.klib.codec.KLibCodecs;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.color.Color;
import dev.latvian.mods.klib.icon.Icon;
import dev.latvian.mods.klib.registry.Ref;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record IconParticleOptions(
	int lifespan,
	Ref<Icon> icon,
	float gravity,
	float scale,
	Color outlineColor
) implements ParticleOptions {
	public static final MapCodec<IconParticleOptions> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		KLibCodecs.TICKS.optionalFieldOf("lifespan", 40).forGetter(IconParticleOptions::lifespan),
		Icon.CODEC.fieldOf("icon").forGetter(IconParticleOptions::icon),
		Codec.FLOAT.optionalFieldOf("gravity", 1F).forGetter(IconParticleOptions::gravity),
		Codec.FLOAT.optionalFieldOf("scale", 1F).forGetter(IconParticleOptions::scale),
		Color.CODEC.optionalFieldOf("outline_color", Color.TRANSPARENT).forGetter(IconParticleOptions::outlineColor)
	).apply(instance, IconParticleOptions::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, IconParticleOptions> STREAM_CODEC = CompositeStreamCodec.of(
		ByteBufCodecs.VAR_INT, IconParticleOptions::lifespan,
		Icon.STREAM_CODEC, IconParticleOptions::icon,
		KLibStreamCodecs.FLOAT_OR_ONE, IconParticleOptions::gravity,
		KLibStreamCodecs.FLOAT_OR_ONE, IconParticleOptions::scale,
		Color.STREAM_CODEC, IconParticleOptions::outlineColor,
		IconParticleOptions::new
	);

	public IconParticleOptions(int lifespan, Ref<Icon> icon) {
		this(lifespan, icon, 1F, 1F, Color.TRANSPARENT);
	}

	@Override
	public ParticleType<?> getType() {
		return KLibParticles.ICON.get();
	}
}
