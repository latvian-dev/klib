package dev.latvian.mods.klib.registry;

import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class CustomRegistryTypeEvent<T> extends Event implements IModBusEvent {
	private final CustomRegistryTypeCollector<T> collector;

	public CustomRegistryTypeEvent(CustomRegistryTypeCollector<T> collector) {
		this.collector = collector;
	}

	public CustomRegistryTypeCollector<T> getCollector() {
		return collector;
	}
}
