package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_SUTest {

    @Test
    public void testAddDiscoveredCustomizers() {
        // Arrange: create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Act: invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();

        // Assert: the method should be fluent – it must return the same builder instance
        assertSame("addDiscoveredCustomizers should return the same builder instance", builder, returned);

        // Additionally, building a config after the call must succeed (i.e., no unexpected side‑effects)
        SmallRyeConfig config = builder.build();
        assertNotNull("Config built after addDiscoveredCustomizers should not be null", config);
    }
}
