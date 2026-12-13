package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SUTest {

    @Test
    public void testAddDiscoveredInterceptors() {
        // Create a fresh builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();

        // The method should be fluent – it must return the same builder instance
        assertSame("addDiscoveredInterceptors() should return the same builder instance", builder, returned);

        // Building the configuration after the call must succeed and produce a non‑null SmallRyeConfig
        SmallRyeConfig config = builder.build();
        assertNotNull("Config should not be null after building", config);
        assertTrue("Resulting object should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);
    }
}
