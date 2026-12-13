package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_12_SBTest {

    @Test
    public void testAddDefaultSources() {
        final String key = "smallrye.test.prop";
        final String value = "testValue";

        // set a system property that we can later look up via the config
        System.setProperty(key, value);
        try {
            // -----------------------------------------------------------------
            // 1. Build a config without calling addDefaultSources()
            // -----------------------------------------------------------------
            SmallRyeConfigBuilder builderWithout = new SmallRyeConfigBuilder();
            SmallRyeConfig configWithout = builderWithout.build();

            // The system property should NOT be visible because default sources are disabled
            assertNull("System property should not be present when default sources are not added",
                    configWithout.getOptionalValue(key, String.class).orElse(null));

            // -----------------------------------------------------------------
            // 2. Build a config after calling addDefaultSources()
            // -----------------------------------------------------------------
            SmallRyeConfigBuilder builderWith = new SmallRyeConfigBuilder();
            builderWith.addDefaultSources(); // the method under test
            SmallRyeConfig configWith = builderWith.build();

            // The same system property should now be visible
            assertEquals("System property should be present when default sources are added",
                    value, configWith.getValue(key, String.class));
        } finally {
            // Clean up the system property to avoid side‑effects on other tests
            System.clearProperty(key);
        }
    }
}
