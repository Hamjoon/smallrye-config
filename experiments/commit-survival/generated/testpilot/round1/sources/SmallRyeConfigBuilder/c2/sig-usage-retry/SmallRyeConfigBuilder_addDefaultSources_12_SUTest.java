package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDefaultSources_12_SUTest {

    @Test
    public void testAddDefaultSources() {
        // Arrange: set a known system property that should be picked up by the default sources
        final String key = "smallrye.test.prop";
        final String expected = "smallrye-value";
        String previous = System.getProperty(key);
        System.setProperty(key, expected);

        try {
            // Act: build a config with the default sources added
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .build();

            // Assert 1: the value can be read from the config, proving the SystemPropertiesConfigSource is present
            String actual = config.getValue(key, String.class);
            assertEquals("The value from the system property should be available via the config", expected, actual);

            // Assert 2: a default ConfigSource that represents system properties is present.
            // The exact name of the source may vary between SmallRye versions, so we check the class name
            // which is guaranteed to contain "SystemProperties".
            boolean foundSystemSource = false;
            for (ConfigSource source : config.getConfigSources()) {
                String className = source.getClass().getSimpleName().toLowerCase();
                if (className.contains("system") && className.contains("properties")) {
                    foundSystemSource = true;
                    break;
                }
            }
            assertTrue("A default ConfigSource for system properties should be present", foundSystemSource);
        } finally {
            // Cleanup: restore the original system property value (or clear it)
            if (previous != null) {
                System.setProperty(key, previous);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
