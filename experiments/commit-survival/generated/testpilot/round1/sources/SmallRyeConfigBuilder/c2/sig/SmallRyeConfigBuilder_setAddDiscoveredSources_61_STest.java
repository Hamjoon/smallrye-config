package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredSources_61_STest {

    @Test
    public void testSetAddDiscoveredSources() {
        final String key = "smallrye.test.prop";
        final String sysValue = "systemValue";

        // Preserve any existing value and set a known system property
        String previous = System.getProperty(key);
        System.setProperty(key, sysValue);

        try {
            // 1️⃣ Builder with discovered sources disabled → the system property must NOT be visible
            SmallRyeConfig configWithoutDiscovered = new SmallRyeConfigBuilder()
                    .setAddDiscoveredSources(false)
                    .build();

            assertFalse("System property should be ignored when discovered sources are disabled",
                    configWithoutDiscovered.getOptionalValue(key, String.class).isPresent());

            // 2️⃣ Builder with discovered sources enabled (default) → the system property MUST be visible
            SmallRyeConfig configWithDiscovered = new SmallRyeConfigBuilder()
                    .setAddDiscoveredSources(true) // explicit, but also the default behaviour
                    .build();

            assertTrue("System property should be visible when discovered sources are enabled",
                    configWithDiscovered.getOptionalValue(key, String.class).isPresent());
            assertEquals("Returned value must match the system property",
                    sysValue,
                    configWithDiscovered.getValue(key, String.class));
        } finally {
            // Restore original system property state
            if (previous != null) {
                System.setProperty(key, previous);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
