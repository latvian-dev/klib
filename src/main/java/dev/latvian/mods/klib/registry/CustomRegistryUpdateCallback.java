package dev.latvian.mods.klib.registry;

import java.util.Collection;

@FunctionalInterface
public interface CustomRegistryUpdateCallback<V> {
	enum Type {
		REMOTE_CONFIG,
		REMOTE_PLAY,
		CLIENT,
		SERVER;

		public boolean isRemote() {
			return this == REMOTE_CONFIG || this == REMOTE_PLAY;
		}
	}

	void onUpdate(Collection<Ref<V>> values, Type type);
}
