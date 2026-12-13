package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultInterceptors_14_SBUTest {

    @Test
    public void testAddDefaultInterceptors() {
        // Preserve original system properties that we are going to modify
        String originalProfile = System.getProperty("smallrye.profile");
        String originalProp = System.getProperty("my.prop");
        String originalPropProfile = System.getProperty("my.prop%dev");

        try {
            // Set up a default value and a profile‑specific value
            System.setProperty("my.prop", "defaultValue");
            System.setProperty("my.prop%dev", "devValue");
            System.setProperty("smallrye.profile", "dev");

            // Build a config with the default interceptors (profile handling)
            SmallRyeConfig configWithInterceptor = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // pick up the system properties we just set
                    .addDefaultInterceptors()    // enable profile interceptor
                    .build();

            // The profile‑specific value should win over the generic one
            String valueWithInterceptor = configWithInterceptor.getValue("my.prop", String.class);
            assertEquals("devValue", valueWithInterceptor);

            // Build a config without the default interceptors
            SmallRyeConfig configWithoutInterceptor = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // still pick up system properties
                    // .addDefaultInterceptors() // intentionally omitted
                    .build();

            // Without the profile interceptor the generic value is returned
            String valueWithoutInterceptor = configWithoutInterceptor.getValue("my.prop", String.class);
            assertEquals("defaultValue", valueWithoutInterceptor);
        } finally {
            // Restore original system properties to avoid side effects for other tests
            restoreProperty("smallrye.profile", originalProfile);
            restoreProperty("my.prop", originalProp);
            restoreProperty("my.prop%dev", originalPropProfile);
        }
    }

    private static void restoreProperty(String key, String originalValue) {
        if (originalValue == null) {
            System.clearProperty(key);
        } else {
            System.setProperty(key, originalValue);
        }
    }
}
