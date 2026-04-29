package org.chumer.CullingGameBossForge.util;

import net.minecraft.resources.ResourceLocation;

import java.util.Locale;

public class BossIdUtils {
    public static final String DEFAULT_NAMESPACE = "jujutsucraft";

    private BossIdUtils() {
    }

    public static ResourceLocation resolveEntityId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }

        String input = raw.trim().toLowerCase(Locale.ROOT);
        if (!input.contains(":")) {
            input = DEFAULT_NAMESPACE + ":" + input;
        }

        return ResourceLocation.tryParse(input);
    }

    public static String normalizeEntityId(String raw) {
        ResourceLocation id = resolveEntityId(raw);
        return id == null ? null : id.toString();
    }

    public static String toCommandArgument(String entityId) {
        ResourceLocation id = resolveEntityId(entityId);
        if (id == null) {
            return entityId;
        }

        if (DEFAULT_NAMESPACE.equals(id.getNamespace())) {
            return id.getPath();
        }

        return id.toString();
    }

    public static String humanizeEntityId(String entityId) {
        ResourceLocation id = resolveEntityId(entityId);
        String path = id == null ? entityId : id.getPath();
        if (path == null || path.isBlank()) {
            return "Boss";
        }

        String[] parts = path.replace('-', '_').split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            if (builder.length() != 0) {
                builder.append(' ');
            }
            builder.append(part.substring(0, 1).toUpperCase(Locale.ROOT));
            if (part.length() > 1) {
                builder.append(part.substring(1));
            }
        }

        return builder.length() == 0 ? path : builder.toString();
    }

    public static String toDisplayName(String entityId) {
        if (entityId == null || entityId.isBlank()) {
            return "Desconhecido";
        }

        // Remove namespace
        String name = entityId.contains(":")
                ? entityId.split(":")[1]
                : entityId;

        // Substitui "_" por espaço
        name = name.replace("_", " ");

        // Capitaliza palavras
        String[] parts = name.split(" ");
        StringBuilder builder = new StringBuilder();

        for (String part : parts) {
            if (part.isEmpty()) continue;

            builder.append(Character.toUpperCase(part.charAt(0)))
                    .append(part.substring(1))
                    .append(" ");
        }

        return builder.toString().trim();
    }
}
