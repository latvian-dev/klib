package dev.latvian.mods.klib.data;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import dev.latvian.mods.klib.codec.KLibCodecs;
import dev.latvian.mods.klib.codec.KLibStreamCodecs;
import dev.latvian.mods.klib.command.EnumDataTypeArgument;
import dev.latvian.mods.klib.command.ParsedDataTypeArgument;
import dev.latvian.mods.klib.registry.WithKey;
import dev.latvian.mods.klib.util.Cast;
import dev.latvian.mods.klib.util.CodeOrigin;
import dev.latvian.mods.klib.util.NameProvider;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Position;
import net.minecraft.core.Registry;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public record DataType<T>(
	CodeOrigin origin,
	String key,
	Codec<T> codec,
	StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec,
	List<Map.Entry<String, T>> enumValues,
	@Nullable DataType<?> componentType
) implements WithKey, ArgumentGetter<T> {
	private static final Map<String, DataType<?>> MAP = new Reference2ObjectOpenHashMap<>();
	private static final Collection<DataType<?>> MAP_VALUES = Collections.unmodifiableCollection(MAP.values());
	public static final Codec<DataType<?>> CODEC = KLibCodecs.map(MAP, KLibCodecs.INTERN_PATH, DataType::key);
	public static final StreamCodec<ByteBuf, DataType<?>> STREAM_CODEC = KLibStreamCodecs.map(MAP, KLibStreamCodecs.INTERN_STRING, DataType::key);

	@ApiStatus.Internal
	public static void registerAll(Consumer<DataTypeRegistry> consumer) {
		consumer.accept(dataType -> {
			var dup = MAP.put(dataType.key(), dataType);

			if (dup != null) {
				throw new IllegalStateException("Duplicate DataType '" + dataType.key() + "' found: " + dataType.origin() + " and " + dup.origin());
			}
		});
	}

	@Nullable
	public static DataType<?> get(String key) {
		return MAP.get(key.intern());
	}

	public static Collection<DataType<?>> getAll() {
		return MAP_VALUES;
	}

	public static <T> DataType<T> of(String key, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, List<Map.Entry<String, T>> enumValues) {
		var origin = CodeOrigin.capture();
		return new DataType<>(origin, key, codec, streamCodec, enumValues, null);
	}

	public static <T> DataType<T> of(String key, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
		var origin = CodeOrigin.capture();
		return new DataType<>(origin, key, codec, streamCodec, List.of(), null);
	}

	public static <E> DataType<E> of(String key, E[] values, @Nullable NameProvider<E> nameProvider) {
		var origin = CodeOrigin.capture();
		nameProvider = NameProvider.resolve(nameProvider);
		return new DataType<>(origin, key, KLibCodecs.anyEnum(values, nameProvider), KLibStreamCodecs.anyEnum(values), nameProvider.toEntryList(values), null);
	}

	public static <E> DataType<E> of(String key, E[] values) {
		var origin = CodeOrigin.capture();
		return new DataType<>(origin, key, KLibCodecs.anyEnum(values, null), KLibStreamCodecs.anyEnum(values), NameProvider.<E>resolve(null).toEntryList(values), null);
	}

	public static <T> DataType<ResourceKey<T>> of(String key, ResourceKey<? extends Registry<T>> registry) {
		var origin = CodeOrigin.capture();
		return new DataType<>(origin, key, ResourceKey.codec(registry), KLibStreamCodecs.resourceKey(registry), List.of(), null);
	}

	public DataType(CodeOrigin origin, String key, Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec, List<Map.Entry<String, T>> enumValues, @Nullable DataType<?> componentType) {
		if (!Identifier.isValidPath(key)) {
			throw new IllegalArgumentException("Invalid DataType key '" + key + "', must only contain valid path characters");
		}

		this.origin = origin;
		this.key = key.intern();
		this.codec = codec;
		this.streamCodec = streamCodec;
		this.enumValues = List.copyOf(enumValues);
		this.componentType = componentType;
	}

	@Override
	public String optionalKey() {
		return key;
	}

	@Override
	public int hashCode() {
		return System.identityHashCode(this);
	}

	@Override
	public boolean equals(Object obj) {
		return this == obj;
	}

	@Override
	public String toString() {
		var key = optionalKey();
		return key.isEmpty() ? ("Unregistered DataType " + codec) : key;
	}

	public DataType<List<T>> listOf(String key) {
		var origin = CodeOrigin.capture();
		return new DataType<>(origin, key, codec.listOf(), KLibStreamCodecs.listOf(streamCodec), List.of(), this);
	}

	public DataType<Set<T>> setOf(String key) {
		var origin = CodeOrigin.capture();
		return new DataType<>(origin, key, KLibCodecs.setOf(codec), KLibStreamCodecs.setOf(streamCodec), List.of(), this);
	}

	public ArgumentType<?> argument(CommandBuildContext ctx) {
		var commandInfo = DataTypeCommandInfoRegistry.MAP.get(this);

		if (commandInfo != null) {
			return commandInfo.argumentType().create(Cast.to(commandInfo), ctx);
		}

		if (!enumValues.isEmpty()) {
			//noinspection rawtypes,unchecked
			return new EnumDataTypeArgument(this);
		} else {
			var ops = ctx.createSerializationContext(NbtOps.INSTANCE);
			return new ParsedDataTypeArgument<>(ops, TagParser.create(ops), this);
		}
	}

	@Override
	public T get(CommandContext<CommandSourceStack> ctx, String name) throws CommandSyntaxException {
		var commandInfo = DataTypeCommandInfoRegistry.MAP.get(this);

		if (commandInfo != null && commandInfo.argumentGetter() != null) {
			return ((ArgumentGetter<T>) commandInfo.argumentGetter()).get(ctx, name);
		}

		return (T) ctx.getArgument(name, Object.class);
	}

	@Nullable
	public Number toNumber(T value) {
		return switch (value) {
			case Number n -> n;
			case Boolean b -> b ? 1 : 0;
			case Character c -> (int) c;
			case NumberDataType t -> t.toNumber(this);
			case CharSequence s -> s.length();
			case Collection<?> c -> c.size();
			case Enum<?> e -> e.ordinal();
			case Map<?, ?> m -> m.size();
			case Component c -> c.getString().length();
			case Position p -> Mth.length(p.x(), p.y(), p.z());
			case Vec3i v -> Mth.length(v.getX(), v.getY(), v.getZ());
			case Identifier r -> r.toString().length();
			case ResourceKey<?> k -> k.identifier().toString().length();
			case null, default -> null;
		};
	}
}
