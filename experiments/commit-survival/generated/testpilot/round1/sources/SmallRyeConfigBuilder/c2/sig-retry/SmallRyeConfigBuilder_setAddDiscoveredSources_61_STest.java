package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredSources_61_STest {

    @Test
    public void testSetAddDefaultSourcesControlsSystemPropertiesVisibility() {
        final String key = "smallrye.test.prop";
        final String sysValue = "systemValue";

        // Preserve any existing value and set a known system property
        String previous = System.getProperty(key);
        System.setProperty(key, sysValue);

        try {
            // 1️⃣ Builder with default sources disabled → the system property must NOT be visible
            SmallRyeConfig configWithoutDefault = new SmallRyeConfigBuilder()
                    .setAddDefaultSources(false) // disables system properties source
                    .build();

            assertFalse("System property should be ignored when default sources are disabled",
                    configWithoutDefault.getOptionalValue(key, String.class).isPresent());

            // 2️⃣ Builder with default sources enabled (default) → the system property MUST be visible
            SmallRyeConfig configWithDefault = new SmallRyeConfigBuilder()
                    // default sources are added automatically; we can also set it explicitly
                    .setAddDefaultSources(true)
                    .build();

            assertTrue("System property should be visible when default sources are enabled",
                    configWithDefault.getOptionalValue(key, String.class).isPresent());
            assertEquals("Returned value must match the system property",
                    sysValue,
                    configWithDefault.getValue(key, String.class));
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
