package dev.latvian.mods.klib.net;

import dev.latvian.mods.klib.KLib;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public interface CustomPayload extends CustomPacketPayload {
	CustomPayloadType<?> getType();

	@Override
	default Type<? extends CustomPacketPayload> type() {
		return getType().type();
	}

	default boolean allowDebugLogging() {
		return true;
	}

	default void handleAsync(Context ctx) {
		ctx.sync(() -> {
			try {
				handle(ctx);
			} catch (Exception ex) {
				KLib.LOGGER.error("Failed to handle packet '%s' @ %s".formatted(getType().type().id(), this), ex);
			}
		});
	}

	default void handle(Context ctx) {
	}
}
