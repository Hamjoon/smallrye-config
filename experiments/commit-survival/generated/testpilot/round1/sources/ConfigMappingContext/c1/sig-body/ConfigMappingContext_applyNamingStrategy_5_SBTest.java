package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyNamingStrategy_5_SBTest {

    @Test
    public void testApplyNamingStrategy() {
        // Create a fresh context – the default constructor is sufficient for the test.
        ConfigMappingContext ctx = new ConfigMappingContext();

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
