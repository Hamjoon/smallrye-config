package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddPropertiesSources_64_SBTest {

    private static final String SYSTEM_PROPERTIES_SOURCE_NAME = "System properties";

    @Test
    public void testSetAddPropertiesSources() {
        // Verify fluent API returns the same builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.setAddPropertiesSources(false);
        assertSame("setAddPropertiesSources should return the same builder instance", builder, returned);

        // Build a config with addPropertiesSources disabled and ensure the default
        // SystemPropertiesConfigSource is not present
        SmallRyeConfig config = builder.build();
        assertFalse("SystemPropertiesConfigSource should NOT be added when addPropertiesSources is false",
                containsSystemPropertiesSource(config));

        // Build a config with addPropertiesSources enabled (explicitly) and verify the source is present
        SmallRyeConfig configWithProps = new SmallRyeConfigBuilder()
                .setAddPropertiesSources(true)
                .build();

        assertTrue("SystemPropertiesConfigSource should be added when addPropertiesSources is true",
                containsSystemPropertiesSource(configWithProps));
    }

    /**
     * Helper that checks whether the supplied config contains the built‑in
     * {@code SystemPropertiesConfigSource}.  The concrete class name may differ
     * between SmallRye versions, therefore we rely on the {@link ConfigSource#getName()}
     * contract which is guaranteed to be {@code "System properties"} for this source.
     *
     * @param config the config to inspect
     * @return {@code true} if the system‑properties source is present
     */
    private boolean containsSystemPropertiesSource(SmallRyeConfig config) {
        for (ConfigSource cs : config.getConfigSources()) {
            if (SYSTEM_PROPERTIES_SOURCE_NAME.equals(cs.getName())) {
                return true;
            }
        }
        return false;
    }
}
