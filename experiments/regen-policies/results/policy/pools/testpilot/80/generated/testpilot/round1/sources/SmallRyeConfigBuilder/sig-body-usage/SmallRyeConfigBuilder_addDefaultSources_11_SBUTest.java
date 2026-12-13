package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

public class SmallRyeConfigBuilder_addDefaultSources_11_SBUTest {

    @Test
    public void testAddDefaultSources() {
        // Build a config without default sources – the well‑known system property should be absent.
        SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                .build();

        try {
            configWithoutDefaults.getValue("java.version", String.class);
            fail("Expected NoSuchElementException because default sources were not added");
        } catch (NoSuchElementException expected) {
            // expected – the property is not available without default sources
        }

        // Build a config with default sources – the same system property must be present.
        SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        String expectedJavaVersion = System.getProperty("java.version");
        String actualJavaVersion = configWithDefaults.getValue("java.version", String.class);
        assertEquals("The config should expose system properties when default sources are added",
                expectedJavaVersion, actualJavaVersion);
    }
}
