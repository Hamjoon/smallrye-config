package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyNamingStrategy_5_SBTest {

    @Test
    public void testApplyNamingStrategy() {
        // Create a fresh context – no naming strategy has been set yet.
        ConfigMappingContext context = new ConfigMappingContext();

        // 1. Passing null when no strategy is set should default to KEBAB_CASE.
        NamingStrategy result1 = context.applyNamingStrategy(null);
        assertEquals("Default strategy should be KEBAB_CASE", NamingStrategy.KEBAB_CASE, result1);
        assertEquals("Internal state should be KEBAB_CASE", NamingStrategy.KEBAB_CASE, context.applyNamingStrategy(null));

        // 2. Passing a non‑null strategy should replace the current one.
        NamingStrategy result2 = context.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals("Strategy should be updated to SNAKE_CASE", NamingStrategy.SNAKE_CASE, result2);
        assertEquals("Internal state should now be SNAKE_CASE", NamingStrategy.SNAKE_CASE, context.applyNamingStrategy(null));

        // 3. Passing null again should keep the already‑set strategy (SNAKE_CASE).
        NamingStrategy result3 = context.applyNamingStrategy(null);
        assertEquals("Strategy should remain SNAKE_CASE after null input", NamingStrategy.SNAKE_CASE, result3);
    }
}
