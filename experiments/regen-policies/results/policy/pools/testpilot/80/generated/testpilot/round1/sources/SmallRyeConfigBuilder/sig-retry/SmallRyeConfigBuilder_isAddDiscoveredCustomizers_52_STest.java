package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_52_STest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // Create a new builder – the default should be to add discovered customizers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("By default discovered customizers should be added", builder.isAddDiscoveredCustomizers());

        // The builder only provides a no‑arg method to enable discovered customizers.
        // Invoking it should keep the flag true.
        builder.addDiscoveredCustomizers();
        assertTrue("After invoking addDiscoveredCustomizers(), discovered customizers should still be added", 
                   builder.isAddDiscoveredCustomizers());
    }
}
