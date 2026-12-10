package dev.latvian.mods.klib.block;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class BlockStatePaletteTypeRegistryEvent extends CustomRegistryTypeEvent<BlockStatePalette> {
	public BlockStatePaletteTypeRegistryEvent(CustomRegistryTypeCollector<BlockStatePalette> callback) {
		super(callback);
	}
}