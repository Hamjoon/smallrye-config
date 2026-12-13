package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link SmallRyeConfigBuilder#addDefaultInterceptors()}.
 *
 * <p>The original test added the default interceptors before the default sources.
 * In SmallRye Config the profile interceptor works on the values that are already
 * available from the configuration sources. Adding the interceptor first means it
 * never sees the system‑property source that contains the profile‑specific key,
 * resulting in the default (non‑profile) value being returned.</p>
 *
 * <p>By adding the default sources first and the default interceptors afterwards,
 * the interceptor can correctly rewrite the lookup to the profile‑specific key.</p>
 */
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
            // Build the config with the default sources first and then the default interceptors.
            // The interceptor order is crucial for the profile handling to work.
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // system properties, env vars, etc.
                    .addDefaultInterceptors()    // profile interceptor (must come after sources)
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
