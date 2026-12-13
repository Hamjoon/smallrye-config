package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_12_SUTest {

    @Test
    public void testAddDefaultSources() {
        // Build a configuration that only contains the default sources
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        // The config must not be null
        assertNotNull("Config should be built", config);

        // System properties are part of the default sources.
        // Verify that a well‑known system property can be read from the config.
        String expectedJavaVersion = System.getProperty("java.version");
        String actualJavaVersion = config.getValue("java.version", String.class);
        assertEquals("System property 'java.version' should be available via the config",
                expectedJavaVersion, actualJavaVersion);

        // Verify that a config source with the name "System Properties" is present.
        boolean systemPropertiesSourceFound = false;
        for (ConfigSource source : config.getConfigSources()) {
            if ("System Properties".equals(source.getName())) {
                systemPropertiesSourceFound = true;
                break;
            }
        }
        assertTrue("A ConfigSource named 'System Properties' should be present after addDefaultSources()",
                systemPropertiesSourceFound);
    }
}
