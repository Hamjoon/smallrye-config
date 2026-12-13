package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests that {@link SmallRyeConfigBuilder#addDefaultInterceptors()} registers the
 * {@link ProfileConfigSourceInterceptor} which enables profile‑specific property
 * resolution.
 *
 * The original test failed because the interceptor was added **before** the default
 * sources. In SmallRye Config the order matters – interceptors wrap the sources that
 * have already been added to the builder. Adding the interceptor first means it does
 * not wrap the system‑property source, so the profile‑specific value is never
 * considered. By adding the default sources first and then the default interceptors,
 * the interceptor correctly decorates the system‑property source and the profile
 * specific value wins.
 */
public class SmallRyeConfigBuilder_addDefaultInterceptors_14_SUTest {

    @Test
    public void testAddDefaultInterceptors() {
        // Preserve any existing system properties so the test does not affect the JVM state.
        String originalProfile = System.getProperty("smallrye.profile");
        String originalBase = System.getProperty("my.prop");
        String originalDev = System.getProperty("my.prop%dev");

        try {
            // Set up a base property and a profile‑specific override.
            System.setProperty("my.prop", "base");
            System.setProperty("my.prop%dev", "devValue");
            System.setProperty("smallrye.profile", "dev");

            // Build a config that includes the default interceptors.
            // NOTE: default sources must be added **before** the interceptors.
            SmallRyeConfig configWithInterceptor = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .addDefaultInterceptors()
                    .build();

            // The profile‑specific value should win because the interceptor is active.
            String valueWith = configWithInterceptor.getValue("my.prop", String.class);
            assertEquals("devValue", valueWith);

            // Build a config without the default interceptors.
            SmallRyeConfig configWithoutInterceptor = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .build();

            // Without the interceptor the base value is returned.
            String valueWithout = configWithoutInterceptor.getValue("my.prop", String.class);
            assertEquals("base", valueWithout);
        } finally {
            // Restore the original system properties.
            restoreProperty("smallrye.profile", originalProfile);
            restoreProperty("my.prop", originalBase);
            restoreProperty("my.prop%dev", originalDev);
        }
    }

    private static void restoreProperty(String key, String value) {
        if (value != null) {
            System.setProperty(key, value);
        } else {
            System.clearProperty(key);
        }
    }
}
