package dev.latvian.mods.klib.color;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import dev.latvian.mods.klib.codec.KLibCodecs;
import dev.latvian.mods.klib.data.DataType;
import dev.latvian.mods.klib.gradient.CompoundGradient;
import dev.latvian.mods.klib.gradient.FlatColorGradient;
import dev.latvian.mods.klib.gradient.Gradient;
import dev.latvian.mods.klib.gradient.LinearGradient;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.EasingType;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

public record Color(int argb) {
	public static final Color[] EMPTY_ARRAY = new Color[0];

	public static final Color TRANSPARENT = new Color(0x00000000);
	public static final Color TRANSPARENT_WHITE = new Color(0x00FFFFFF);
	public static final Color WHITE = new Color(0xFFFFFFFF);
	public static final Color BLACK = new Color(0xFF000000);
	public static final Color RED = new Color(0xFFFF0000);
	public static final Color GREEN = new Color(0xFF00FF00);
	public static final Color BLUE = new Color(0xFF0000FF);
	public static final Color YELLOW = new Color(0xFFFFFF00);
	public static final Color MAGENTA = new Color(0xFFFF00FF);
	public static final Color CYAN = new Color(0xFF00FFFF);

	public static Color of(int argb) {
		return switch (argb) {
			case 0x00000000 -> TRANSPARENT;
			case 0x00FFFFFF -> TRANSPARENT_WHITE;
			case 0xFFFFFFFF -> WHITE;
			case 0xFF000000 -> BLACK;
			case 0xFFFF0000 -> RED;
			case 0xFF00FF00 -> GREEN;
			case 0xFF0000FF -> BLUE;
			case 0xFFFFFF00 -> YELLOW;
			case 0xFFFF00FF -> MAGENTA;
			case 0xFF00FFFF -> CYAN;
			default -> new Color(argb);
		};
	}

	public static Color ofRGB(int rgb) {
		return of(0xFF000000 | rgb);
	}

	public static Color of(int a, int r, int g, int b) {
		return of(((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF));
	}

	public static Color of(int r, int g, int b) {
		return of(255, r, g, b);
	}

	public static Color of(float a, float r, float g, float b) {
		return of((int) (a * 255F), (int) (r * 255F), (int) (g * 255F), (int) (b * 255F));
	}

	private static final Map<String, Color> NAMED_COLORS = Map.of(
		"transparent", TRANSPARENT,
		"transparent_white", TRANSPARENT_WHITE,
		"white", WHITE,
		"black", BLACK,
		"red", RED,
		"green", GREEN,
		"blue", BLUE,
		"yellow", YELLOW,
		"magenta", MAGENTA,
		"cyan", CYAN
	);

	public static final Codec<Color> STRING_CODEC = Codec.STRING.comapFlatMap(s -> {
		var col = NAMED_COLORS.get(s);

		if (col != null) {
			return DataResult.success(col);
		} else if ((s.length() == 7 || s.length() == 9) && s.charAt(0) == '#') {
			return DataResult.success(of((s.length() == 7 ? 0xFF000000 : 0) | Integer.parseUnsignedInt(s.substring(1), 16)));
		} else {
			return DataResult.error(() -> "Invalid color format, expected #RRGGBB or #AARRGGBB: " + s);
		}
	}, Color::toString);

	public static final Codec<Color> INT_CODEC = Codec.INT.xmap(Color::of, Color::argb);
	public static final Codec<Color> SOLID_INT_CODEC = Codec.INT.xmap(Color::ofRGB, Color::rgb);

	public static final Codec<Color> CODEC = KLibCodecs.or(STRING_CODEC, INT_CODEC);
	public static final Codec<Color> SOLID_CODEC = KLibCodecs.or(STRING_CODEC, SOLID_INT_CODEC);

	public static final Codec<Color> TO_INT_CODEC = KLibCodecs.or(INT_CODEC, STRING_CODEC);
	public static final Codec<Color> SOLID_TO_INT_CODEC = KLibCodecs.or(SOLID_INT_CODEC, STRING_CODEC);

	public static final StreamCodec<ByteBuf, Color> STREAM_CODEC = ByteBufCodecs.INT.map(Color::of, Color::argb);

	public static final StreamCodec<ByteBuf, Color> SOLID_STREAM_CODEC = new StreamCodec<>() {
		@Override
		public Color decode(ByteBuf buf) {
			int r = buf.readByte() & 0xFF;
			int g = buf.readByte() & 0xFF;
			int b = buf.readByte() & 0xFF;
			return of(r, g, b);
		}

		@Override
		public void encode(ByteBuf buf, Color value) {
			buf.writeByte(value.red());
			buf.writeByte(value.green());
			buf.writeByte(value.blue());
		}
	};

	public static final DataType<Color> DATA_TYPE = DataType.of("color", CODEC, STREAM_CODEC);
	public static final DataType<Color> SOLID_DATA_TYPE = DataType.of("solid_color", SOLID_CODEC, SOLID_STREAM_CODEC);

	public static Color hsb(float hue, float saturation, float brightness, int alpha) {
		if (saturation <= 0F) {
			int c = (int) (brightness * 255F + 0.5F);
			return of(alpha, c, c, c);
		}

		int r = 0;
		int g = 0;
		int b = 0;
		float h = (hue - (float) Math.floor(hue)) * 6F;
		float f = h - (float) Math.floor(h);
		float p = brightness * (1F - saturation);
		float q = brightness * (1F - saturation * f);
		float t = brightness * (1F - saturation * (1F - f));

		switch ((int) h) {
			case 0:
				r = (int) (brightness * 255F + 0.5F);
				g = (int) (t * 255F + 0.5F);
				b = (int) (p * 255F + 0.5F);
				break;
			case 1:
				r = (int) (q * 255F + 0.5F);
				g = (int) (brightness * 255F + 0.5F);
				b = (int) (p * 255F + 0.5F);
				break;
			case 2:
				r = (int) (p * 255F + 0.5F);
				g = (int) (brightness * 255F + 0.5F);
				b = (int) (t * 255F + 0.5F);
				break;
			case 3:
				r = (int) (p * 255F + 0.5F);
				g = (int) (q * 255F + 0.5F);
				b = (int) (brightness * 255F + 0.5F);
				break;
			case 4:
				r = (int) (t * 255F + 0.5F);
				g = (int) (p * 255F + 0.5F);
				b = (int) (brightness * 255F + 0.5F);
				break;
			case 5:
				r = (int) (brightness * 255F + 0.5F);
				g = (int) (p * 255F + 0.5F);
				b = (int) (q * 255F + 0.5F);
		}

		return of(alpha, r, g, b);
	}

	public int rgb() {
		return argb & 0xFFFFFF;
	}

	public int alpha() {
		return (argb >> 24) & 0xFF;
	}

	public int red() {
		return (argb >> 16) & 0xFF;
	}

	public int green() {
		return (argb >> 8) & 0xFF;
	}

	public int blue() {
		return argb & 0xFF;
	}

	public float alphaf() {
		return alpha() / 255F;
	}

	public float redf() {
		return red() / 255F;
	}

	public float greenf() {
		return green() / 255F;
	}

	public float bluef() {
		return blue() / 255F;
	}

	public Color withAlpha(int alpha) {
		return alpha == alpha() ? this : of(alpha, red(), green(), blue());
	}

	public Color withAlpha(float alpha) {
		return withAlpha((int) (alpha * 255F));
	}

	public Color mixAlpha(int alpha) {
		return mixAlpha(alpha / 255F);
	}

	public Color mixAlpha(float alpha) {
		return withAlpha(alphaf() * alpha);
	}

	public Color fadeOut(float time, float maxTime, float fadeOut) {
		if (maxTime < fadeOut) {
			return this;
		} else if (time >= maxTime) {
			return transparent();
		} else if (time >= maxTime - fadeOut) {
			return withAlpha(Mth.lerp((maxTime - time) / fadeOut, 0F, alphaf()));
		} else {
			return this;
		}
	}

	@Override
	public int hashCode() {
		return argb;
	}

	public String toRGBString() {
		return "#%06X".formatted(rgb());
	}

	public String toARGBString() {
		return "#%08X".formatted(argb);
	}

	@Override
	public String toString() {
		return alpha() == 255 ? toRGBString() : toARGBString();
	}

	public Color lerp(float delta, Color other, int alpha) {
		if (delta <= 0F && alpha == alpha()) {
			return this;
		} else if (delta >= 1F && alpha == other.alpha()) {
			return other;
		} else {
			return of(
				alpha,
				Mth.lerpInt(delta, red(), other.red()),
				Mth.lerpInt(delta, green(), other.green()),
				Mth.lerpInt(delta, blue(), other.blue())
			);
		}
	}

	public Color lerp(float delta, Color other) {
		if (delta <= 0F || this == other) {
			return this;
		} else if (delta >= 1F) {
			return other;
		} else {
			return of(
				Mth.lerpInt(delta, alpha(), other.alpha()),
				Mth.lerpInt(delta, red(), other.red()),
				Mth.lerpInt(delta, green(), other.green()),
				Mth.lerpInt(delta, blue(), other.blue())
			);
		}
	}

	public boolean isTransparent() {
		return alpha() == 0;
	}

	public Color solid() {
		return withAlpha(255);
	}

	public Color transparent() {
		return withAlpha(0);
	}

	public OptionalInt toOptionalARGB() {
		return isTransparent() ? OptionalInt.empty() : OptionalInt.of(argb);
	}

	public OptionalInt toOptionalRGB() {
		return isTransparent() ? OptionalInt.empty() : OptionalInt.of(rgb());
	}

	public int abgr() {
		return argb & -16711936 | (argb & 16711680) >> 16 | (argb & 255) << 16;
	}

	public float getHue() {
		int r = red();
		int g = green();
		int b = blue();

		int cmax = Math.max(r, g);

		if (b > cmax) {
			cmax = b;
		}

		int cmin = Math.min(r, g);

		if (b < cmin) {
			cmin = b;
		}

		float saturation;

		if (cmax != 0) {
			saturation = (float) (cmax - cmin) / (float) cmax;
		} else {
			saturation = 0F;
		}

		float hue;

		if (saturation == 0F) {
			hue = 0F;
		} else {
			float redc = (float) (cmax - r) / (float) (cmax - cmin);
			float greenc = (float) (cmax - g) / (float) (cmax - cmin);
			float bluec = (float) (cmax - b) / (float) (cmax - cmin);

			if (r == cmax) {
				hue = bluec - greenc;
			} else if (g == cmax) {
				hue = 2F + redc - bluec;
			} else {
				hue = 4F + greenc - redc;
			}

			hue /= 6F;

			if (hue < 0F) {
				++hue;
			}
		}

		return hue;
	}

	public float[] toHSB(float[] hsb) {
		if (hsb == null || hsb.length == 0) {
			hsb = new float[3];
		}

		int r = red();
		int g = green();
		int b = blue();

		int cmax = Math.max(r, g);

		if (b > cmax) {
			cmax = b;
		}

		int cmin = Math.min(r, g);

		if (b < cmin) {
			cmin = b;
		}

		float brightness = (float) cmax / 255F;
		float saturation;

		if (cmax != 0) {
			saturation = (float) (cmax - cmin) / (float) cmax;
		} else {
			saturation = 0F;
		}

		float hue;

		if (saturation == 0F) {
			hue = 0F;
		} else {
			float redc = (float) (cmax - r) / (float) (cmax - cmin);
			float greenc = (float) (cmax - g) / (float) (cmax - cmin);
			float bluec = (float) (cmax - b) / (float) (cmax - cmin);

			if (r == cmax) {
				hue = bluec - greenc;
			} else if (g == cmax) {
				hue = 2F + redc - bluec;
			} else {
				hue = 4F + greenc - redc;
			}

			hue /= 6F;

			if (hue < 0F) {
				++hue;
			}
		}

		hsb[0] = hue;

		if (hsb.length >= 2) {
			hsb[1] = saturation;
		}

		if (hsb.length >= 3) {
			hsb[2] = brightness;
		}

		return hsb;
	}

	public Gradient toGradient() {
		return argb == 0 ? Gradient.EMPTY.value() : new FlatColorGradient(this);
	}

	public Gradient gradient(Color other) {
		return gradient(other, EasingType.LINEAR);
	}

	public Gradient gradient(Color other, EasingType ease) {
		return equals(other) ? toGradient() : ease == EasingType.LINEAR ? new LinearGradient(this, other) : new CompoundGradient(List.of(new PositionedColor(0F, this, ease), new PositionedColor(1F, other)));
	}

	public Color mix(Color color, int mixAlpha) {
		if (mixAlpha <= 0) {
			return this;
		}

		int alpha = alpha();
		int a = alpha + (mixAlpha * (255 - alpha) / 255);
		int r = (red() * alpha + color.red() * mixAlpha * (255 - alpha) / 255) / a;
		int g = (green() * alpha + color.green() * mixAlpha * (255 - alpha) / 255) / a;
		int b = (blue() * alpha + color.blue() * mixAlpha * (255 - alpha) / 255) / a;
		return of(a, r, g, b);
	}

	public Color mix(Color color, float mixAlpha) {
		if (mixAlpha <= 0F) {
			return this;
		}

		float alpha = alphaf();
		float dstAlpha = mixAlpha * (1F - alpha);
		float a = alpha + dstAlpha;
		float r = (redf() * alpha + color.redf() * dstAlpha) / a;
		float g = (greenf() * alpha + color.greenf() * dstAlpha) / a;
		float b = (bluef() * alpha + color.bluef() * dstAlpha) / a;
		return of(a, r, g, b);
	}

	public Color mix(Color color) {
		return mix(color, color.alpha());
	}

	public TransparencyLevel getTransparencyLevel() {
		int a = alpha();
		return a == 255 ? TransparencyLevel.SOLID : a == 0 ? TransparencyLevel.TRANSPARENT : TransparencyLevel.TRANSLUCENT;
	}
}
