package io.smallrye.config;

import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyNamingStrategy_5_SBTest {

    @Test
    public void testApplyNamingStrategy() {
        // Build a minimal SmallRyeConfig instance – the default builder creates a usable config.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // Empty maps for the other constructor arguments (they are not used by this test).
        Map<String, List<Class<?>>> emptyClassMap = Collections.emptyMap();
        Map<String, Map<String, Set<String>>> emptyMetaMap = Collections.emptyMap();

        // Create a fresh context – no naming strategy has been set yet.
        ConfigMappingContext context = new ConfigMappingContext(config, emptyClassMap, emptyMetaMap);

        // 1. Passing null when no strategy is set should default to KEBAB_CASE.
        NamingStrategy result1 = context.applyNamingStrategy(null);
        assertEquals("Default strategy should be KEBAB_CASE", NamingStrategy.KEBAB_CASE, result1);
        // The internal state should now be KEBAB_CASE as well.
        assertEquals("Internal state should be KEBAB_CASE", NamingStrategy.KEBAB_CASE,
                context.applyNamingStrategy(null));

        // 2. Passing a non‑null strategy should replace the current one.
        NamingStrategy result2 = context.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals("Strategy should be updated to SNAKE_CASE", NamingStrategy.SNAKE_CASE, result2);
        // The internal state should now be SNAKE_CASE.
        assertEquals("Internal state should now be SNAKE_CASE", NamingStrategy.SNAKE_CASE,
                context.applyNamingStrategy(null));

        // 3. Passing null again should keep the already‑set strategy (SNAKE_CASE).
        NamingStrategy result3 = context.applyNamingStrategy(null);
        assertEquals("Strategy should remain SNAKE_CASE after null input", NamingStrategy.SNAKE_CASE,
                result3);
    }
}
