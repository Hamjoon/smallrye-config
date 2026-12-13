package io.smallrye.config;

import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyNamingStrategy_5_SBTest {

    @Test
    public void testApplyNamingStrategy() {
        // Build a minimal SmallRyeConfig instance – the default builder creates an empty config.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // The constructor requires the config and two empty maps for the internal caches.
        ConfigMappingContext ctx = new ConfigMappingContext(
                config,
                Collections.emptyMap(),               // Map<String, List<Class<?>>>
                Collections.emptyMap()                // Map<String, Map<String, Set<String>>>
        );

        // 1️⃣ When the supplied strategy is null and no strategy has been set yet,
        // the method must fall back to the default KEBAB_CASE.
        NamingStrategy first = ctx.applyNamingStrategy(null);
        assertEquals(NamingStrategy.KEBAB_CASE, first);

        // 2️⃣ Supplying a non‑null strategy must replace the current one.
        NamingStrategy second = ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals(NamingStrategy.SNAKE_CASE, second);

        // 3️⃣ Supplying null again must keep the previously set strategy (SNAKE_CASE).
        NamingStrategy third = ctx.applyNamingStrategy(null);
        assertEquals(NamingStrategy.SNAKE_CASE, third);
    }
}
