package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredConverters_55_STest {

    @Test
    public void testIsAddDiscoveredConverters() {
        // Create a new builder and verify the default value
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("By default, discovered converters should be added", builder.isAddDiscoveredConverters());

        // The builder only provides a no‑arg method to enable discovered converters.
        // Invoking it should keep the flag true and return the same builder instance.
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();
        assertSame("addDiscoveredConverters() should return the same builder instance", builder, returned);
        assertTrue("After calling addDiscoveredConverters(), the flag should still be true",
                builder.isAddDiscoveredConverters());
    }
}
