package dev.latvian.mods.klib.util;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public record CodeOrigin(List<Entry> entries) {
	public record Entry(String fullLine, String file, String method, int line) {
		public static final Entry UNKNOWN = new Entry("Unknown Source", "", "", -1);
		public static final Entry DEFAULT_END = new Entry("Unknown Source", "CodeOrigin.java", "capture", 46);

		public Entry(String file, String method) {
			this(method + "(" + file + ")", file, method, -1);
		}

		public Entry(String file, int line) {
			this("(" + file + ":" + line + ")", file, "", line);
		}

		@Override
		public boolean equals(Object obj) {
			return obj == this || obj instanceof Entry e && fullLine.equals(e.fullLine);
		}

		@Override
		public int hashCode() {
			return fullLine.hashCode();
		}

		@Override
		public @NonNull String toString() {
			return fullLine;
		}

		public boolean matches(Entry other) {
			return file.equals(other.file) && (other.line >= 0 ? line == other.line : (!method.isEmpty() && method.equals(other.method)));
		}
	}

	public static final CodeOrigin UNKNOWN = new CodeOrigin(List.of());

	public static CodeOrigin capture(int startIndex, @Nullable Entry end, int maxSize, @Nullable Predicate<Entry> stop) {
		List<Entry> list = new ArrayList<>(3);
		var stackTrace = new RuntimeException().getStackTrace();

		for (int i = startIndex; i < stackTrace.length; i++) {
			var line = stackTrace[i];

			if (line != null && line.getLineNumber() >= 0 && line.getFileName() != null) {
				var sb = new StringBuilder();
				sb.append(line.getClassName()).append('.').append(line.getMethodName()).append('(');

				if (line.isNativeMethod()) {
					sb.append("Native Method");
				} else {
					sb.append(line.getFileName());
					sb.append(':').append(line.getLineNumber());
				}

				sb.append(')');

				var entry = new Entry(sb.toString(), line.getFileName(), line.getMethodName(), line.getLineNumber());

				if (stop != null && stop.test(entry)) {
					break;
				} else {
					list.add(entry);
				}
			}
		}

		if (list.size() > maxSize) {
			list = list.subList(0, maxSize - 1);
		}

		if (list.isEmpty()) {
			return UNKNOWN;
		} else {
			return new CodeOrigin(List.copyOf(list));
		}
	}

	public static CodeOrigin capture(@Nullable Entry end, int maxSize, @Nullable Predicate<Entry> stop) {
		return capture(3, end, maxSize, stop);
	}

	public static CodeOrigin capture() {
		return capture(3, Entry.DEFAULT_END, 3, null);
	}

	@Override
	public @NonNull String toString() {
		return entries.isEmpty() ? "Unknown Origin" : entries.size() == 1 ? entries.getFirst().toString() : entries.stream().map(Entry::toString).collect(Collectors.joining(" <- ", "( ", " )"));
	}

	public Entry first() {
		return entries.isEmpty() ? Entry.UNKNOWN : entries.getFirst();
	}
}
