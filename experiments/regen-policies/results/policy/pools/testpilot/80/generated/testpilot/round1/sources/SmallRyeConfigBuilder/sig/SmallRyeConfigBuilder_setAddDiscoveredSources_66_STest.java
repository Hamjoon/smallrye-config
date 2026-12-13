package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredSources_66_STest {

    @Test
    public void testSetAddDiscoveredSources() {
        // Create a builder and verify the fluent API returns the same instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned = builder.setAddDiscoveredSources(false);
        assertSame("setAddDiscoveredSources should return the same builder instance", builder, returned);

        // Build a config with discovered sources disabled – the build must succeed
        SmallRyeConfig config = builder.build();
        assertNotNull("Config built after disabling discovered sources must not be null", config);

        // Repeat the same check with the flag set to true (the default behaviour)
        SmallRyeConfigBuilder builder2 = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returned2 = builder2.setAddDiscoveredSources(true);
        assertSame("setAddDiscoveredSources(true) should also return the same builder instance", builder2, returned2);

        // Build a config with discovered sources enabled – the build must also succeed
        SmallRyeConfig config2 = builder2.build();
        assertNotNull("Config built after enabling discovered sources must not be null", config2);
    }
}
