package dev.latvian.mods.klib.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.NameAndId;

import java.util.Comparator;

public interface MiscUtils {
	Comparator<GameProfile> PROFILE_COMPARATOR = (a, b) -> a.name().compareToIgnoreCase(b.name());
	Comparator<NameAndId> NAME_AND_ID_COMPARATOR = (a, b) -> a.name().compareToIgnoreCase(b.name());

	static void runServerCommand(MinecraftServer server, String command) {
		server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
	}
}
