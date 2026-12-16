package cl.drakescraft.slimemarket;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

/**
 * Authoritative world and modality policy for DrakesSlimeMarket.
 * Classic, laboratory, lobby, boss arenas, and unknown worlds are rejected fail-closed.
 */
final class MarketWorldPolicy {
    private static final Set<String> DENIED_PREFIXES = Set.of(
        "clasico", "world_clasico", "laboratorio", "world_lab",
        "spawnwarps", "boss_", "drakes_bosses", "nlogin_limbo"
    );

    private MarketWorldPolicy() {}

    static boolean isWorldAllowed(String worldName, List<String> allowedPatterns) {
        if (worldName == null || worldName.isBlank()) {
            return false;
        }
        final String lower = worldName.toLowerCase(Locale.ROOT);
        for (String denied : DENIED_PREFIXES) {
            if (lower.equals(denied) || lower.startsWith(denied)) {
                return false;
            }
        }
        if (allowedPatterns == null || allowedPatterns.isEmpty()) {
            return resolveMode(lower).isPresent();
        }
        for (String raw : allowedPatterns) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            final String p = raw.trim().toLowerCase(Locale.ROOT);
            if (p.endsWith("*")) {
                final String prefix = p.substring(0, p.length() - 1);
                if (!prefix.isEmpty() && lower.startsWith(prefix)) {
                    return true;
                }
            } else if (lower.equals(p)) {
                return true;
            }
        }
        return false;
    }

    static Optional<String> resolveMode(String worldName) {
        if (worldName == null || worldName.isBlank()) {
            return Optional.empty();
        }
        final String lower = worldName.toLowerCase(Locale.ROOT);
        for (String denied : DENIED_PREFIXES) {
            if (lower.equals(denied) || lower.startsWith(denied)) {
                return Optional.empty();
            }
        }
        if (lower.equals("world") || lower.equals("overworld")
                || lower.equals("world_nether") || lower.equals("the_nether")
                || lower.equals("world_the_end") || lower.equals("the_end")
                || lower.equals("dimensionalhome") || lower.equals("smallspace")
                || lower.startsWith("galactifun_") || lower.startsWith("world_galactifun_")) {
            return Optional.of("survival");
        }
        if (lower.startsWith("oneblock_world")) {
            return Optional.of("oneblock");
        }
        if (lower.startsWith("bskyblock_world")) {
            return Optional.of("skyblock");
        }
        if (lower.startsWith("onechunk_world")) {
            return Optional.of("onechunk");
        }
        return Optional.empty();
    }

    static boolean isSameMode(String openedWorld, String currentWorld) {
        final Optional<String> m1 = resolveMode(openedWorld);
        final Optional<String> m2 = resolveMode(currentWorld);
        return m1.isPresent() && m1.equals(m2);
    }
}
