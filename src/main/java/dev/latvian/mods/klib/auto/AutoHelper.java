package dev.latvian.mods.klib.auto;

import dev.latvian.mods.klib.platform.PlatformHelper;
import dev.latvian.mods.klib.platform.ScannedAnnotationCallback;

import java.lang.annotation.Annotation;
import java.lang.annotation.ElementType;
import java.util.Set;

public class AutoHelper {
	public static void load(Class<? extends Annotation> annotation, Set<ElementType> elementTypes, ScannedAnnotationCallback callback) {
		PlatformHelper.INSTANCE.load(annotation, elementTypes, callback);
	}

	public static Class<?> initClass(String name, ClassLoader classLoader) {
		try {
			return Class.forName(name, true, classLoader);
		} catch (ClassNotFoundException ex) {
			throw new IllegalArgumentException("Class '" + name + "' not found", ex);
		} catch (Throwable ex) {
			throw new IllegalArgumentException("Failed to load class '" + name + "'", ex);
		}
	}
}
