package dev.latvian.mods.klib.codec;

import com.mojang.datafixers.util.Either;
import com.mojang.math.Transformation;
import dev.latvian.mods.klib.math.KMath;
import dev.latvian.mods.klib.util.Empty;
import dev.latvian.mods.klib.util.ID;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.Reference2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import net.minecraft.core.ClientAsset;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.VarInt;
import net.minecraft.network.chat.contents.objects.AtlasSprite;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.EasingType;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.function.Function;

public interface MCStreamCodecs {
	StreamCodec<ByteBuf, Util.OS> PLATFORM = KLibStreamCodecs.anyEnum(Util.OS.values());

	StreamCodec<ByteBuf, Vec3> VEC3 = new StreamCodec<>() {
		@Override
		public Vec3 decode(ByteBuf buf) {
			return KMath.vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
		}

		@Override
		public void encode(ByteBuf buf, Vec3 value) {
			buf.writeDouble(value.x);
			buf.writeDouble(value.y);
			buf.writeDouble(value.z);
		}
	};

	StreamCodec<ByteBuf, Vec3> VEC3S = new StreamCodec<>() {
		@Override
		public Vec3 decode(ByteBuf buf) {
			if (buf.readBoolean()) {
				return KMath.vec3(buf.readDouble());
			} else {
				return KMath.vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
			}
		}

		@Override
		public void encode(ByteBuf buf, Vec3 value) {
			if (value.x == value.y && value.x == value.z) {
				buf.writeBoolean(true);
				buf.writeDouble(value.x);
			} else {
				buf.writeBoolean(false);
				buf.writeDouble(value.x);
				buf.writeDouble(value.y);
				buf.writeDouble(value.z);
			}
		}
	};

	StreamCodec<ByteBuf, AABB> AABB = CompositeStreamCodec.of(
		ByteBufCodecs.DOUBLE, b -> b.minX,
		ByteBufCodecs.DOUBLE, b -> b.minY,
		ByteBufCodecs.DOUBLE, b -> b.minZ,
		ByteBufCodecs.DOUBLE, b -> b.maxX,
		ByteBufCodecs.DOUBLE, b -> b.maxY,
		ByteBufCodecs.DOUBLE, b -> b.maxZ,
		AABB::new
	);

	StreamCodec<ByteBuf, SectionPos> SECTION_POS = ByteBufCodecs.LONG.map(SectionPos::of, SectionPos::asLong);

	StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = new StreamCodec<>() {
		@Override
		public CompoundTag decode(ByteBuf buf) {
			var size = VarInt.read(buf);

			if (size == 0) {
				return Empty.COMPOUND_TAG;
			}

			var tag = new CompoundTag();

			for (int i = 0; i < size; i++) {
				tag.put(ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.TAG.decode(buf));
			}

			return tag;
		}

		@Override
		public void encode(ByteBuf buf, CompoundTag value) {
			VarInt.write(buf, value.size());

			if (!value.isEmpty()) {
				for (var key : value.keySet()) {
					ByteBufCodecs.STRING_UTF8.encode(buf, key);
					ByteBufCodecs.TAG.encode(buf, value.get(key));
				}
			}
		}
	};

	StreamCodec<ByteBuf, BlockState> BLOCK_STATE = ByteBufCodecs.VAR_INT.map(Block::stateById, Block::getId);
	StreamCodec<ByteBuf, FluidState> FLUID_STATE = ByteBufCodecs.VAR_INT.map(Fluid.FLUID_STATE_REGISTRY::byId, Fluid.FLUID_STATE_REGISTRY::getId);

	StreamCodec<ByteBuf, ResourceKey<Level>> EXPLICIT_DIMENSION = KLibStreamCodecs.resourceKey(Registries.DIMENSION);
	StreamCodec<ByteBuf, ResourceKey<Level>> DIMENSION = KLibStreamCodecs.optional(EXPLICIT_DIMENSION, Level.OVERWORLD);

	StreamCodec<ByteBuf, NameAndId> NAME_AND_ID = CompositeStreamCodec.of(
		KLibStreamCodecs.UUID, NameAndId::id,
		ByteBufCodecs.STRING_UTF8, NameAndId::name,
		NameAndId::new
	);

	StreamCodec<ByteBuf, EasingType> EASING_TYPE = ByteBufCodecs.fromCodecTrusted(EasingType.CODEC);

	StreamCodec<ByteBuf, Reference2IntMap<BlockState>> STATE_TO_INT_MAP = new StreamCodec<>() {
		@Override
		public Reference2IntMap<BlockState> decode(ByteBuf buf) {
			int count = VarInt.read(buf);
			var map = new Reference2IntLinkedOpenHashMap<BlockState>(count);

			for (int i = 0; i < count; i++) {
				var state = MCStreamCodecs.BLOCK_STATE.decode(buf);
				int weight = VarInt.read(buf);
				map.put(state, weight);
			}

			return map;
		}

		@Override
		public void encode(ByteBuf buf, Reference2IntMap<BlockState> value) {
			VarInt.write(buf, value.size());

			for (var entry : value.reference2IntEntrySet()) {
				MCStreamCodecs.BLOCK_STATE.encode(buf, entry.getKey());
				VarInt.write(buf, entry.getIntValue());
			}
		}
	};

	StreamCodec<ByteBuf, AtlasSprite> ATLAS_SPRITE = CompositeStreamCodec.of(
		KLibStreamCodecs.optional(ID.STREAM_CODEC, AtlasSprite.DEFAULT_ATLAS), AtlasSprite::atlas,
		ID.STREAM_CODEC, AtlasSprite::sprite,
		AtlasSprite::new
	);

	StreamCodec<ByteBuf, Transformation> TRANSFORMATION = CompositeStreamCodec.of(
		JOMLStreamCodecs.VEC3C, Transformation::translation,
		JOMLStreamCodecs.QUATERNIONC, Transformation::leftRotation,
		JOMLStreamCodecs.VEC3C, Transformation::scale,
		JOMLStreamCodecs.QUATERNIONC, Transformation::rightRotation,
		Transformation::new
	);

	StreamCodec<ByteBuf, ClientAsset.DownloadedTexture> DOWNLOADED_TEXTURE = CompositeStreamCodec.of(
		ID.STREAM_CODEC, ClientAsset.DownloadedTexture::texturePath,
		ByteBufCodecs.STRING_UTF8, ClientAsset.DownloadedTexture::url,
		ClientAsset.DownloadedTexture::new
	);

	StreamCodec<ByteBuf, ClientAsset.Texture> TEXTURE = ByteBufCodecs.either(ClientAsset.ResourceTexture.STREAM_CODEC, DOWNLOADED_TEXTURE).map(either -> either.map(Function.identity(), Function.identity()), texture -> {
		if (texture instanceof ClientAsset.ResourceTexture tex) {
			return Either.left(tex);
		} else if (texture instanceof ClientAsset.DownloadedTexture tex) {
			return Either.right(tex);
		} else {
			throw new IllegalArgumentException("Invalid texture type " + texture);
		}
	});

	StreamCodec<ByteBuf, PlayerSkin> SECURE_PLAYER_SKIN = CompositeStreamCodec.of(
		MCStreamCodecs.TEXTURE, PlayerSkin::body,
		KLibStreamCodecs.nullable(MCStreamCodecs.TEXTURE), PlayerSkin::cape,
		KLibStreamCodecs.nullable(MCStreamCodecs.TEXTURE), PlayerSkin::elytra,
		PlayerModelType.STREAM_CODEC, PlayerSkin::model,
		(body, cape, elytra, model) -> new PlayerSkin(body, cape, elytra, model, true)
	);

	static <T> StreamCodec<ByteBuf, T> safeRegistry(Registry<T> registry) {
		return ID.STREAM_CODEC.map(registry::getValue, registry::getKey);
	}

	static <T> StreamCodec<ByteBuf, Holder<T>> safeHolderRegistry(Registry<T> registry) {
		return ID.STREAM_CODEC.map(id -> registry.get(id).get(), holder -> holder.unwrapKey().get().identifier());
	}
}
