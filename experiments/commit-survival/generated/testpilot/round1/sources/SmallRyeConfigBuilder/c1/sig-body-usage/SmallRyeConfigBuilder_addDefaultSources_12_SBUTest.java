package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_12_SBUTest {

    @Test
    public void testAddDefaultSources() {
        // Arrange: set a known system property that we can later read via the config
        final String key = "test.prop";
        final String value = "testValue";
        String previous = System.getProperty(key);
        System.setProperty(key, value);

        try {
            // Act: build a config with the default sources added
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .build();

            // Assert 1: the system property is visible through the config
            assertEquals("System property should be resolved via the config", value,
                    config.getValue(key, String.class));

            // Assert 2: the config contains a ConfigSource whose name indicates it is the
            //           system‑properties source (the default source added by addDefaultSources())
            boolean hasSystemPropertiesSource = false;
            for (ConfigSource cs : config.getConfigSources()) {
                if (cs.getName().toLowerCase().contains("system")) {
                    hasSystemPropertiesSource = true;
                    break;
                }
            }
            assertTrue("Config should contain a system‑properties ConfigSource", hasSystemPropertiesSource);
        } finally {
            // Clean up the system property to avoid side‑effects for other tests
            if (previous != null) {
                System.setProperty(key, previous);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
