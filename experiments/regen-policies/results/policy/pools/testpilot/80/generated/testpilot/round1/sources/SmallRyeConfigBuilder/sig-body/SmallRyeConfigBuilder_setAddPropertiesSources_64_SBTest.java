package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddPropertiesSources_64_SBTest {

    @Test
    public void testSetAddPropertiesSources() {
        // Verify fluent API returns the same builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.setAddPropertiesSources(false);
        assertSame("setAddPropertiesSources should return the same builder instance", builder, returned);

        // Build a config with addPropertiesSources disabled and ensure the default
        // PropertiesConfigSource is not present
        SmallRyeConfig config = builder.build();
        boolean hasPropertiesSource = false;
        for (ConfigSource cs : config.getConfigSources()) {
            if ("PropertiesConfigSource".equals(cs.getClass().getSimpleName())) {
                hasPropertiesSource = true;
                break;
            }
        }
        assertFalse("PropertiesConfigSource should NOT be added when addPropertiesSources is false", hasPropertiesSource);

        // Build a config with addPropertiesSources enabled (explicitly) and verify the source is present
        SmallRyeConfig configWithProps = new SmallRyeConfigBuilder()
                .setAddPropertiesSources(true)
                .build();

        boolean hasPropertiesSourceEnabled = false;
        for (ConfigSource cs : configWithProps.getConfigSources()) {
            if ("PropertiesConfigSource".equals(cs.getClass().getSimpleName())) {
                hasPropertiesSourceEnabled = true;
                break;
            }
        }
        assertTrue("PropertiesConfigSource should be added when addPropertiesSources is true", hasPropertiesSourceEnabled);
    }
}
