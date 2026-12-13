package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addPropertiesSources_13_STest {

    @Test
    public void testAddPropertiesSources() {
        // Create a new builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Call addPropertiesSources() and verify it returns the same builder (fluent API)
        SmallRyeConfigBuilder returned = builder.addPropertiesSources();
        assertSame("addPropertiesSources() should return the same builder instance", builder, returned);

        // Build the configuration – this should succeed even if no properties files are present
        Config config = builder.build();
        assertNotNull("Config should not be null after building", config);
        assertTrue("Config should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

        // The resulting config must contain at least one ConfigSource (the default empty source)
        // This also indirectly proves that addPropertiesSources() did not break the builder.
        boolean hasAtLeastOneSource = ((SmallRyeConfig) config).getConfigSources().iterator().hasNext();
        assertTrue("Config should contain at least one ConfigSource", hasAtLeastOneSource);
    }
}
