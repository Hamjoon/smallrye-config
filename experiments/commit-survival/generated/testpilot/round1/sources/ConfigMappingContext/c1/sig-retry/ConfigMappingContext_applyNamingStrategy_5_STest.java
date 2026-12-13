package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingContext_applyNamingStrategy_5_STest {

    @Test
    public void testApplyNamingStrategy() {
        // Build a minimal SmallRyeConfig instance – the builder can create a usable config with defaults.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // The context constructor requires three arguments; we provide empty maps for the
        // additional metadata that are not needed for this test.
        ConfigMappingContext context = new ConfigMappingContext(
                config,
                Collections.<String, List<Class<?>>>emptyMap(),
                Collections.<String, Map<String, Set<String>>>emptyMap()
        );

        // 1️⃣ When a concrete NamingStrategy is supplied it should be returned unchanged.
        ConfigMapping.NamingStrategy supplied = ConfigMapping.NamingStrategy.KEBAB_CASE;
        ConfigMapping.NamingStrategy fromSupplied = context.applyNamingStrategy(supplied);
        assertSame("The supplied naming strategy should be returned unchanged", supplied, fromSupplied);

        // 2️⃣ When null is supplied the context must fall back to the default strategy (VERBATIM).
        ConfigMapping.NamingStrategy fromNull = context.applyNamingStrategy(null);
        ConfigMapping.NamingStrategy expectedDefault = ConfigMapping.NamingStrategy.VERBATIM;
        assertSame("A null naming strategy should resolve to the default VERBATIM strategy",
                expectedDefault, fromNull);
    }
}
