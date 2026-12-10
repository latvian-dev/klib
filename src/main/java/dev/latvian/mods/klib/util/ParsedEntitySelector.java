package dev.latvian.mods.klib.util;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.klib.codec.KLibCodecErrors;
import dev.latvian.mods.klib.codec.KLibCodecs;
import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.klib.entity.EntityUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.commands.arguments.selector.EntitySelectorParser;
import net.minecraft.network.Utf8String;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.function.Predicate;

public final class ParsedEntitySelector implements Predicate<Entity> {
	private static final DataResult<EntitySelector> ERROR_ONLY_ONE_PLAYER = KLibCodecErrors.error("Only one player is allowed, but the provided selector allows more than one");
	private static final DataResult<EntitySelector> ERROR_ONLY_ONE_ENTITY = KLibCodecErrors.error("Only one entity is allowed, but the provided selector allows more than one");
	private static final DataResult<EntitySelector> ERROR_ONlY_PLAYERS = KLibCodecErrors.error("Only players are allowed, but the provided selector includes entities");

	public static final Codec<ParsedEntitySelector> DIRECT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
		Codec.STRING.fieldOf("selector").forGetter(ParsedEntitySelector::getInput),
		Codec.BOOL.optionalFieldOf("single", false).forGetter(ParsedEntitySelector::isSingle),
		Codec.BOOL.optionalFieldOf("players_only", false).forGetter(ParsedEntitySelector::isPlayersOnly)
	).apply(instance, ParsedEntitySelector::new));

	public static final Codec<ParsedEntitySelector> CODEC_ENTITY = Codec.STRING.xmap(s -> new ParsedEntitySelector(s, true, false), ParsedEntitySelector::getInput);
	public static final Codec<ParsedEntitySelector> CODEC_PLAYER = Codec.STRING.xmap(s -> new ParsedEntitySelector(s, true, true), ParsedEntitySelector::getInput);
	public static final Codec<ParsedEntitySelector> CODEC_ENTITIES = Codec.STRING.xmap(s -> new ParsedEntitySelector(s, false, false), ParsedEntitySelector::getInput);
	public static final Codec<ParsedEntitySelector> CODEC_PLAYERS = Codec.STRING.xmap(s -> new ParsedEntitySelector(s, false, true), ParsedEntitySelector::getInput);

	public static final Codec<ParsedEntitySelector> CODEC = KLibCodecs.or(CODEC_ENTITIES, DIRECT_CODEC);

	public static final StreamCodec<ByteBuf, ParsedEntitySelector> STREAM_CODEC = new StreamCodec<>() {
		@Override
		public ParsedEntitySelector decode(ByteBuf buf) {
			int flags = buf.readByte() & 0xFF;
			boolean single = (flags & 1) != 0;
			boolean playersOnly = (flags & 2) != 0;
			return new ParsedEntitySelector(Utf8String.read(buf, Short.MAX_VALUE), single, playersOnly);
		}

		@Override
		public void encode(ByteBuf buf, ParsedEntitySelector value) {
			int flags = (value.single ? 1 : 0) | (value.playersOnly ? 2 : 0);
			buf.writeByte(flags);
			Utf8String.write(buf, value.input, Short.MAX_VALUE);
		}
	};

	public static final DataType<ParsedEntitySelector> ENTITY_DATA_TYPE = DataType.of("entity_selector/entity", CODEC_ENTITY, STREAM_CODEC);
	public static final DataType<ParsedEntitySelector> PLAYER_DATA_TYPE = DataType.of("entity_selector/player", CODEC_PLAYER, STREAM_CODEC);
	public static final DataType<ParsedEntitySelector> ENTITIES_DATA_TYPE = DataType.of("entity_selector/entities", CODEC_ENTITIES, STREAM_CODEC);
	public static final DataType<ParsedEntitySelector> PLAYERS_DATA_TYPE = DataType.of("entity_selector/players", CODEC_PLAYERS, STREAM_CODEC);

	public static final DataType<ParsedEntitySelector> DATA_TYPE = DataType.of("entity_selector", CODEC, STREAM_CODEC);

	private final String input;
	private final boolean single;
	private final boolean playersOnly;
	private final Lazy<DataResult<EntitySelector>> selector;

	public ParsedEntitySelector(String input, boolean single, boolean playersOnly) {
		this.input = input;
		this.single = single;
		this.playersOnly = playersOnly;
		this.selector = Lazy.of(this::parse);
	}

	@Override
	@NonNull
	public String toString() {
		return input;
	}

	public String getInput() {
		return input;
	}

	public boolean isSingle() {
		return single;
	}

	public boolean isPlayersOnly() {
		return playersOnly;
	}

	private DataResult<EntitySelector> parse() {
		try {
			var selector = new EntitySelectorParser(new StringReader(input), true).parse();

			if (single && selector.getMaxResults() > 1) {
				if (playersOnly) {
					return ERROR_ONLY_ONE_PLAYER;
				} else {
					return ERROR_ONLY_ONE_ENTITY;
				}
			} else if (selector.includesEntities() && playersOnly && !selector.isSelfSelector()) {
				return ERROR_ONlY_PLAYERS;
			}

			return DataResult.success(selector);
		} catch (CommandSyntaxException ex) {
			return KLibCodecErrors.error(ex);
		}
	}

	public Lazy<DataResult<EntitySelector>> getSelectorLazy() {
		return selector;
	}

	@Nullable
	public EntitySelector getSelector() {
		return selector.get().result().orElse(null);
	}

	@Override
	public boolean equals(Object obj) {
		if (obj == this) {
			return true;
		}
		if (obj == null || obj.getClass() != this.getClass()) {
			return false;
		}
		var that = (ParsedEntitySelector) obj;
		return Objects.equals(this.input, that.input) && this.single == that.single && this.playersOnly == that.playersOnly;
	}

	@Override
	public int hashCode() {
		return Objects.hash(input, single, playersOnly);
	}

	@Override
	public boolean test(Entity entity) {
		return EntityUtils.isSelected(getSelector(), entity);
	}
}
