package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredConverters_3_SUTest {

    @Test
    public void testAddDiscoveredConverters() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The method should be fluent – it must return the same builder instance
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();
        assertSame("addDiscoveredConverters() should return the same builder instance", builder, returned);

        // Build the configuration – this should succeed without throwing
        SmallRyeConfig config = builder.build();
        assertNotNull("Config built after addDiscoveredConverters() must not be null", config);

        // Verify that a well‑known default converter (e.g., Integer) is available.
        // The presence of this converter proves that the converter registry has been
        // initialised (the method under test contributes to that initialisation).
        assertNotNull("Integer converter should be present after addDiscoveredConverters()",
                config.getConverter(Integer.class));
    }
}
