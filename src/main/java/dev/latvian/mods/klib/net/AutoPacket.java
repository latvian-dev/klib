package dev.latvian.mods.klib.net;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.EnumSet;
import java.util.Locale;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface AutoPacket {
	enum Stage {
		CONFIG("config"),
		GAME("game");

		public static final EnumSet<Stage> DEFAULT = EnumSet.of(GAME);

		public final String string;

		Stage(String string) {
			this.string = string;
		}

		@Override
		public String toString() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	enum To {
		CLIENT("s2c"),
		SERVER("c2s");

		public static final EnumSet<To> DEFAULT = EnumSet.of(CLIENT);

		public final String string;

		To(String string) {
			this.string = string;
		}

		@Override
		public String toString() {
			return name().toLowerCase(Locale.ROOT);
		}
	}

	Stage[] stage() default Stage.GAME;

	To[] to() default To.CLIENT;

	record ScanData<Payload extends CustomPayload>(
		String className,
		CustomPayloadType<Payload> type,
		EnumSet<Stage> stage,
		EnumSet<To> to
	) {
	}
}
