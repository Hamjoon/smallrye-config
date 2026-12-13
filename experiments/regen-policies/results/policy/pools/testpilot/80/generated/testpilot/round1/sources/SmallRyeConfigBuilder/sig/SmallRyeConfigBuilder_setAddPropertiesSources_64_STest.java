package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddPropertiesSources_64_STest {

    @Test
    public void testSetAddPropertiesSources() {
        // Build a config with the default behaviour (properties sources are added)
        SmallRyeConfig configWithProps = new SmallRyeConfigBuilder()
                .addDefaultSources()               // ensure the default sources are loaded
                .build();

        boolean hasSystemPropertiesSource = configWithProps.getConfigSources()
                .stream()
                .anyMatch(cs -> cs.getName().toLowerCase().contains("system"));

        assertTrue("System properties source should be present when addAddPropertiesSources(true) (default)", hasSystemPropertiesSource);

        // Build a config where properties sources are explicitly disabled
        SmallRyeConfig configWithoutProps = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .setAddPropertiesSources(false)    // disable adding of properties sources
                .build();

        boolean hasSystemPropertiesSourceDisabled = configWithoutProps.getConfigSources()
                .stream()
                .anyMatch(cs -> cs.getName().toLowerCase().contains("system"));

        assertFalse("System properties source should NOT be present when addAddPropertiesSources(false)", hasSystemPropertiesSourceDisabled);
    }
}
