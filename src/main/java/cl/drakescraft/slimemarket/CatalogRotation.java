package cl.drakescraft.slimemarket;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import org.bukkit.configuration.file.FileConfiguration;

/**
 * Selects a deterministic rotating subset per modality without changing the underlying safe catalog.
 * Supports DAILY (default, rotates at 00:00 UTC) and INTERVAL (rotates every refresh-seconds).
 */
final class CatalogRotation {
    enum Mode { DAILY, INTERVAL }

    private final boolean enabled;
    private final Mode mode;
    private final long refreshSeconds;
    private final int offersPerCategory;

    CatalogRotation(FileConfiguration config) {
        enabled = config.getBoolean("catalog.rotation.enabled", true);
        String rawMode = config.getString("catalog.rotation.mode", "DAILY");
        mode = "INTERVAL".equalsIgnoreCase(rawMode) ? Mode.INTERVAL : Mode.DAILY;
        refreshSeconds = Math.max(60L, config.getLong("catalog.rotation.refresh-seconds", 1800L));
        offersPerCategory = Math.clamp(config.getInt("catalog.rotation.offers-per-category", 14), 7, 45);
    }

    List<CatalogEntry> select(String categoryId, List<CatalogEntry> candidates) {
        return select("global", categoryId, candidates, Instant.now());
    }

    List<CatalogEntry> select(String modality, String categoryId, List<CatalogEntry> candidates) {
        return select(modality, categoryId, candidates, Instant.now());
    }

    List<CatalogEntry> select(String modality, String categoryId, List<CatalogEntry> candidates, Instant now) {
        if (!enabled || candidates.isEmpty()) {
            return candidates;
        }
        long window = rotationWindow(now);
        String normMode = modality == null ? "global" : modality.toLowerCase(Locale.ROOT);
        List<CatalogEntry> rotated = new ArrayList<>(candidates);
        rotated.sort(Comparator.<CatalogEntry>comparingLong(entry -> score(normMode, categoryId, entry.id(), window))
            .thenComparing(CatalogEntry::id));
        if (candidates.size() <= offersPerCategory) {
            return List.copyOf(rotated);
        }
        return List.copyOf(rotated.subList(0, offersPerCategory));
    }

    long rotationWindow(Instant now) {
        if (mode == Mode.DAILY) {
            return LocalDate.ofInstant(now, ZoneOffset.UTC).toEpochDay();
        }
        return now.getEpochSecond() / refreshSeconds;
    }

    long secondsUntilNextRotation(Instant now) {
        if (mode == Mode.DAILY) {
            Instant nextMidnight = LocalDate.ofInstant(now, ZoneOffset.UTC).plusDays(1).atStartOfDay().toInstant(ZoneOffset.UTC);
            return Math.max(0L, Duration.between(now, nextMidnight).toSeconds());
        }
        long rem = refreshSeconds - (now.getEpochSecond() % refreshSeconds);
        return rem == refreshSeconds ? 0L : rem;
    }

    Mode mode() {
        return mode;
    }

    private static long score(String modality, String categoryId, String itemId, long window) {
        return Integer.toUnsignedLong(Objects.hash(modality, categoryId, itemId, window));
    }
}
