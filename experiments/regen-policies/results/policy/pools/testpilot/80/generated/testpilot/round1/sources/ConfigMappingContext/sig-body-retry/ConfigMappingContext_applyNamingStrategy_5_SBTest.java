package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyNamingStrategy_5_SBTest {

    @Test
    public void testApplyNamingStrategy() {
        // Build a minimal SmallRyeConfig instance – the context needs a config object.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // The second argument is the map of already‑used configuration keys per mapping class.
        // For this test we can safely pass an empty map.
        ConfigMappingContext context = new ConfigMappingContext(config, Collections.emptyMap());

        // 1. Passing null when no strategy is set should initialise to the default KEBAB_CASE.
        ConfigMapping.NamingStrategy result1 = context.applyNamingStrategy(null);
        assertEquals("When null is supplied and no strategy is present, the default should be KEBAB_CASE",
                ConfigMapping.NamingStrategy.KEBAB_CASE, result1);

        // 2. Supplying a concrete strategy should replace the current one and be returned.
        ConfigMapping.NamingStrategy result2 = context.applyNamingStrategy(ConfigMapping.NamingStrategy.SNAKE_CASE);
        assertEquals("The supplied strategy should be stored and returned",
                ConfigMapping.NamingStrategy.SNAKE_CASE, result2);

        // 3. Supplying null again should keep the previously set strategy (SNAKE_CASE) unchanged.
        ConfigMapping.NamingStrategy result3 = context.applyNamingStrategy(null);
        assertEquals("A subsequent null should retain the previously set strategy",
                ConfigMapping.NamingStrategy.SNAKE_CASE, result3);
    }
}
