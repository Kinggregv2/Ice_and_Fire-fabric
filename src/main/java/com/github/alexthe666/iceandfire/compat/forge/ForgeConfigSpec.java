package com.github.alexthe666.iceandfire.compat.forge;

import org.apache.commons.lang3.tuple.Pair;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * Small re-implementation of the subset of Forge's ForgeConfigSpec that Ice and Fire uses (booleans, ints and
 * doubles in nested sections). It reads and writes the same TOML layout as Forge, so existing config files keep
 * working.
 */
public final class ForgeConfigSpec {
    private static final Pattern BARE_KEY = Pattern.compile("[A-Za-z0-9_-]+");
    private final Map<String, List<ConfigValue<?>>> sections;

    private ForgeConfigSpec(Map<String, List<ConfigValue<?>>> sections) {
        this.sections = sections;
    }

    private static String quote(String key) {
        return BARE_KEY.matcher(key).matches() ? key : "\"" + key.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private static List<String> splitPath(String text) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '"') {
                quoted = !quoted;
            } else if (c == '.' && !quoted) {
                parts.add(current.toString().trim());
                current.setLength(0);
            } else if (c == '\\' && quoted && i + 1 < text.length()) {
                current.append(text.charAt(++i));
            } else {
                current.append(c);
            }
        }
        parts.add(current.toString().trim());
        return parts;
    }

    /** Loads values from the file (keeping defaults for anything missing or invalid) and writes the full file back. */
    public void load(Path file) {
        Map<String, String> raw = new HashMap<>();
        if (Files.exists(file)) {
            try {
                String section = "";
                for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                        continue;
                    }
                    if (trimmed.startsWith("[") && trimmed.endsWith("]")) {
                        section = String.join(".", splitPath(trimmed.substring(1, trimmed.length() - 1)));
                        continue;
                    }
                    int eq = findEquals(trimmed);
                    if (eq < 0) {
                        continue;
                    }
                    String key = String.join(".", splitPath(trimmed.substring(0, eq)));
                    String value = trimmed.substring(eq + 1).trim();
                    int comment = value.indexOf('#');
                    if (comment >= 0) {
                        value = value.substring(0, comment).trim();
                    }
                    raw.put(section.isEmpty() ? key : section + "." + key, value);
                }
            } catch (IOException e) {
                throw new RuntimeException("Could not read config " + file, e);
            }
        }
        for (Map.Entry<String, List<ConfigValue<?>>> entry : sections.entrySet()) {
            for (ConfigValue<?> value : entry.getValue()) {
                String full = String.join(".", value.path);
                String text = raw.get(full);
                value.reset();
                if (text != null) {
                    value.parse(text);
                }
            }
        }
        save(file);
    }

    private static int findEquals(String line) {
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                quoted = !quoted;
            } else if (c == '=' && !quoted) {
                return i;
            }
        }
        return -1;
    }

    public void save(Path file) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, List<ConfigValue<?>>> entry : sections.entrySet()) {
            List<ConfigValue<?>> values = entry.getValue();
            if (values.isEmpty()) {
                continue;
            }
            List<String> sectionPath = values.get(0).path.subList(0, values.get(0).path.size() - 1);
            if (!sectionPath.isEmpty()) {
                out.append('\n').append('[');
                for (int i = 0; i < sectionPath.size(); i++) {
                    if (i > 0) {
                        out.append('.');
                    }
                    out.append(quote(sectionPath.get(i)));
                }
                out.append("]\n");
            }
            for (ConfigValue<?> value : values) {
                for (String comment : value.comments) {
                    out.append("\t#").append(comment).append('\n');
                }
                if (value.rangeComment() != null) {
                    out.append("\t#").append(value.rangeComment()).append('\n');
                }
                out.append('\t').append(quote(value.path.get(value.path.size() - 1))).append(" = ").append(value.get()).append('\n');
            }
        }
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, out.toString().stripLeading(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Could not write config " + file, e);
        }
    }

    public static final class Builder {
        private final List<String> path = new ArrayList<>();
        private final Map<String, List<ConfigValue<?>>> sections = new LinkedHashMap<>();
        private List<String> pendingComment = new ArrayList<>();

        public Builder comment(String... comment) {
            pendingComment.addAll(List.of(comment));
            return this;
        }

        public Builder translation(String key) {
            return this;
        }

        public Builder worldRestart() {
            return this;
        }

        public Builder push(String name) {
            path.addAll(splitPath(name));
            pendingComment = new ArrayList<>();
            return this;
        }

        public Builder pop() {
            path.remove(path.size() - 1);
            return this;
        }

        private <V extends ConfigValue<?>> V add(String name, V value) {
            value.path = new ArrayList<>(path);
            value.path.add(name);
            value.comments = pendingComment;
            pendingComment = new ArrayList<>();
            sections.computeIfAbsent(String.join(".", path), k -> new ArrayList<>()).add(value);
            return value;
        }

        public BooleanValue define(String name, boolean defaultValue) {
            return add(name, new BooleanValue(defaultValue));
        }

        public IntValue defineInRange(String name, int defaultValue, int min, int max) {
            return add(name, new IntValue(defaultValue, min, max));
        }

        public DoubleValue defineInRange(String name, double defaultValue, double min, double max) {
            return add(name, new DoubleValue(defaultValue, min, max));
        }

        public <T> Pair<T, ForgeConfigSpec> configure(Function<Builder, T> consumer) {
            T result = consumer.apply(this);
            return Pair.of(result, new ForgeConfigSpec(sections));
        }
    }

    public abstract static class ConfigValue<T> {
        List<String> path;
        List<String> comments;
        final T defaultValue;
        T value;

        ConfigValue(T defaultValue) {
            this.defaultValue = defaultValue;
            this.value = defaultValue;
        }

        public T get() {
            return value;
        }

        public T getDefault() {
            return defaultValue;
        }

        public void set(T value) {
            this.value = value;
        }

        void reset() {
            value = defaultValue;
        }

        String rangeComment() {
            return null;
        }

        abstract void parse(String text);
    }

    public static final class BooleanValue extends ConfigValue<Boolean> {
        BooleanValue(boolean defaultValue) {
            super(defaultValue);
        }

        @Override
        void parse(String text) {
            if (text.equals("true") || text.equals("false")) {
                value = Boolean.parseBoolean(text);
            }
        }
    }

    public static final class IntValue extends ConfigValue<Integer> {
        private final int min;
        private final int max;

        IntValue(int defaultValue, int min, int max) {
            super(defaultValue);
            this.min = min;
            this.max = max;
        }

        @Override
        String rangeComment() {
            return "Range: " + (min == Integer.MIN_VALUE ? "< " + max : max == Integer.MAX_VALUE ? "> " + min : min + " ~ " + max);
        }

        @Override
        void parse(String text) {
            try {
                int parsed = Integer.parseInt(text);
                if (parsed >= min && parsed <= max) {
                    value = parsed;
                }
            } catch (NumberFormatException ignored) {
            }
        }
    }

    public static final class DoubleValue extends ConfigValue<Double> {
        private final double min;
        private final double max;

        DoubleValue(double defaultValue, double min, double max) {
            super(defaultValue);
            this.min = min;
            this.max = max;
        }

        @Override
        String rangeComment() {
            return "Range: " + min + " ~ " + max;
        }

        @Override
        void parse(String text) {
            try {
                double parsed = Double.parseDouble(text);
                if (parsed >= min && parsed <= max) {
                    value = parsed;
                }
            } catch (NumberFormatException ignored) {
            }
        }
    }
}
