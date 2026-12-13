package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class SmallRyeConfigBuilder_addDefaultInterceptors_17_SUTest {

    @Test
    public void testAddDefaultInterceptors() {
        // Profile name and keys
        final String profile = "test";
        final String key = "greeting.message";
        final String profileKey = key + "%" + profile;
        final String expected = "Hello Test";

        // Set system properties that act as the default config sources
        System.setProperty("smallrye.profile", profile);
        System.setProperty(profileKey, expected);
        // Also set a non‑profile value to verify that the profile‑specific one wins
        System.setProperty(key, "Default");

        try {
            // Build the config with the default interceptors (profile handling) and default sources
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultInterceptors()   // <-- method under test
                    .addDefaultSources()
                    .build();

            // The profile interceptor should resolve the profile‑specific property
            String actual = config.getValue(key, String.class);
            assertEquals("Profile interceptor should resolve profile‑specific property", expected, actual);
        } finally {
            // Clean up the system properties to avoid side‑effects on other tests
            System.clearProperty("smallrye.profile");
            System.clearProperty(profileKey);
            System.clearProperty(key);
        }
    }
}
