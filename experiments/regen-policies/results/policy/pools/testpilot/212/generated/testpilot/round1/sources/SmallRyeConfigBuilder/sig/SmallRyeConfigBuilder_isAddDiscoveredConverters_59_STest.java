package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredConverters_59_STest {

    @Test
    public void testIsAddDiscoveredConverters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the builder should add discovered converters
        assertTrue("Default value of isAddDiscoveredConverters() should be true", builder.isAddDiscoveredConverters());

        // Disable the addition of discovered converters
        builder.addDiscoveredConverters(false);
        assertFalse("After disabling, isAddDiscoveredConverters() should be false", builder.isAddDiscoveredConverters());

        // Re‑enable the addition of discovered converters
        builder.addDiscoveredConverters(true);
        assertTrue("After re‑enabling, isAddDiscoveredConverters() should be true", builder.isAddDiscoveredConverters());
    }
}
