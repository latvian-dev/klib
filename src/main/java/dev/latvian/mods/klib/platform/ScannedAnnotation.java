package dev.latvian.mods.klib.platform;

import dev.latvian.mods.klib.KLib;
import dev.latvian.mods.klib.auto.AutoHelper;
import org.jspecify.annotations.Nullable;
import org.objectweb.asm.Type;

import java.lang.annotation.ElementType;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public record ScannedAnnotation(
	Type annotationType,
	ElementType targetType,
	Type parentClass,
	String memberName,
	Map<String, Object> annotationData
) {
	public Class<?> initClass(ClassLoader classLoader) {
		return AutoHelper.initClass(parentClass.getClassName(), classLoader);
	}

	public <T> T getValue(String name, T defaultValue) {
		return (T) annotationData.getOrDefault(name, defaultValue);
	}

	public <E extends Enum<E>> E getEnumValue(Class<E> enumClass, String name, E defaultValue) {
		var typeData = annotationData.get(name);

		if (typeData == null) {
			return defaultValue;
		} else if (enumClass.isInstance(typeData)) {
			return (E) typeData;
		}

		var value = typeData.toString();

		for (var e : enumClass.getEnumConstants()) {
			if (e.name().equals(value)) {
				return e;
			}
		}

		return defaultValue;
	}

	public <E extends Enum<E>> EnumSet<E> getEnumValues(Class<E> enumClass, String name, EnumSet<E> defaultValues) {
		var typeData = annotationData.get(name);

		if (typeData == null) {
			return defaultValues;
		}

		var set = EnumSet.noneOf(enumClass);
		var constants = enumClass.getEnumConstants();

		if (typeData.getClass().isArray() && typeData.getClass().componentType() == enumClass) {
			//noinspection unchecked
			set.addAll(Arrays.asList((E[]) typeData));
		} else if (typeData.getClass().isArray() && typeData.getClass().componentType() == String.class) {
			exit:
			for (var v : (String[]) typeData) {
				for (var e : constants) {
					if (e.name().equals(v)) {
						set.add(e);
						continue exit;
					}
				}

				throw new IllegalArgumentException("Unknown enum constant " + v);
			}
		} else if (typeData instanceof List<?> list) {
			exit:
			for (var v : list) {
				if (enumClass.isInstance(v)) {
					set.add((E) v);
				} else {
					for (var e : constants) {
						if (e.name().equals(v)) {
							set.add(e);
							continue exit;
						}
					}

					throw new IllegalArgumentException("Unknown enum constant " + v);
				}
			}
		} else {
			throw new IllegalArgumentException("Unable to parse " + typeData + " as an enum set");
		}

		return set;
	}

	public Method getMethod(Class<?> initializedClass, ClassLoader classLoader) throws Exception {
		var argData = org.objectweb.asm.Type.getArgumentTypes(memberName.substring(memberName.indexOf('(')));
		var argTypes = new Class[argData.length];

		for (var i = 0; i < argData.length; i++) {
			argTypes[i] = AutoHelper.initClass(argData[i].getClassName(), classLoader);
		}

		return initializedClass.getDeclaredMethod(memberName.substring(0, memberName.indexOf('(')), argTypes);
	}

	@Nullable
	public Object getStaticFieldValue(Class<?> initializedClass) {
		try {
			var field = initializedClass.getDeclaredField(memberName);

			if (!Modifier.isPublic(field.getModifiers())) {
				try {
					field.trySetAccessible();
				} catch (Exception ex) {
				}
			}

			try {
				return field.get(null);
			} catch (Exception ex) {
				var method = initializedClass.getDeclaredMethod("get" + memberName.substring(0, 1).toUpperCase(Locale.ROOT) + memberName.substring(1));

				try {
					return method.invoke(null);
				} catch (Exception ex2) {
					return method.invoke(initializedClass.getDeclaredField("INSTANCE").get(null));
				}
			}
		} catch (Exception ex) {
			KLib.LOGGER.error("Unable to access field " + initializedClass.getName() + "." + memberName, ex.getCause());
			return null;
		}
	}
}
