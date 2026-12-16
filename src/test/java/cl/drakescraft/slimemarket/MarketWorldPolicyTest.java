package cl.drakescraft.slimemarket;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MarketWorldPolicyTest {
    private static final List<String> CONFIG_WORLDS = List.of(
        "world", "world_nether", "world_the_end",
        "galactifun_*", "world_galactifun_*", "dimensionalhome", "smallspace",
        "oneblock_world*", "bskyblock_world*", "onechunk_world*"
    );

    @Test
    void classicAndUnknownWorldsAreRejectedEvenWhenWorldIsAllowed() {
        assertTrue(MarketWorldPolicy.isWorldAllowed("world", CONFIG_WORLDS));
        assertTrue(MarketWorldPolicy.isWorldAllowed("world_nether", CONFIG_WORLDS));
        assertTrue(MarketWorldPolicy.isWorldAllowed("galactifun_space", CONFIG_WORLDS));
        assertTrue(MarketWorldPolicy.isWorldAllowed("oneblock_world", CONFIG_WORLDS));
        assertTrue(MarketWorldPolicy.isWorldAllowed("bskyblock_world", CONFIG_WORLDS));
        assertTrue(MarketWorldPolicy.isWorldAllowed("onechunk_world", CONFIG_WORLDS));

        assertFalse(MarketWorldPolicy.isWorldAllowed("clasico", CONFIG_WORLDS));
        assertFalse(MarketWorldPolicy.isWorldAllowed("world_clasico", CONFIG_WORLDS));
        assertFalse(MarketWorldPolicy.isWorldAllowed("laboratorio", CONFIG_WORLDS));
        assertFalse(MarketWorldPolicy.isWorldAllowed("world_lab_flat", CONFIG_WORLDS));
        assertFalse(MarketWorldPolicy.isWorldAllowed("spawnwarps", CONFIG_WORLDS));
        assertFalse(MarketWorldPolicy.isWorldAllowed("unknown_mode_world", CONFIG_WORLDS));
    }

    @Test
    void modeSwitchRevalidationDetectsCrossModeStaleMenu() {
        assertTrue(MarketWorldPolicy.isSameMode("world", "world_nether"));
        assertTrue(MarketWorldPolicy.isSameMode("world", "galactifun_space"));
        assertFalse(MarketWorldPolicy.isSameMode("world", "oneblock_world"));
        assertFalse(MarketWorldPolicy.isSameMode("oneblock_world", "bskyblock_world"));
        assertFalse(MarketWorldPolicy.isSameMode("world", "clasico"));
        assertFalse(MarketWorldPolicy.isSameMode("world", "unknown_world"));
    }
}
