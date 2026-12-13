package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMappingDefaults_35_STest {

    @Test
    public void testWithMappingDefaults() {
        // ----- mapping defaults enabled -----
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.withMappingDefaults(true);

        Config configEnabled = builder.build();
        assertTrue(
                "Mapping defaults should be enabled after withMappingDefaults(true)",
                configEnabled.getValue("smallrye.mapping.defaults", Boolean.class));

        // ----- mapping defaults disabled -----
        builder = new SmallRyeConfigBuilder(); // start with a fresh builder
        builder.withMappingDefaults(false);

        Config configDisabled = builder.build();
        assertFalse(
                "Mapping defaults should be disabled after withMappingDefaults(false)",
                configDisabled.getValue("smallrye.mapping.defaults", Boolean.class));
    }
}
