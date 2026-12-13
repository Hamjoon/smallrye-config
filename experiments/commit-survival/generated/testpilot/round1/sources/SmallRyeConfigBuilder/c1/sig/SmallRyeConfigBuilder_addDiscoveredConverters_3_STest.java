package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredConverters_3_STest {

    @Test
    public void testAddDiscoveredConverters() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();

        // The method should be fluent – it must return the same builder instance
        assertSame("addDiscoveredConverters() should return the same builder instance", builder, returned);

        // The builder must still be usable after the call – building a config should not throw
        SmallRyeConfig config = null;
        try {
            config = builder.build();
        } catch (Exception e) {
            fail("Building a config after addDiscoveredConverters() should not throw, but got: " + e);
        }
        assertNotNull("Config built after addDiscoveredConverters() must not be null", config);
    }
}
