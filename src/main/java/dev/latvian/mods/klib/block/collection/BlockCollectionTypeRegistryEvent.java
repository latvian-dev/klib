package dev.latvian.mods.klib.block.collection;

import dev.latvian.mods.klib.registry.CustomRegistryTypeCollector;
import dev.latvian.mods.klib.registry.CustomRegistryTypeEvent;

public class BlockCollectionTypeRegistryEvent extends CustomRegistryTypeEvent<BlockCollection> {
	public BlockCollectionTypeRegistryEvent(CustomRegistryTypeCollector<BlockCollection> callback) {
		super(callback);
	}
}