package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredConverters_59_STest {

    @Test
    public void testIsAddDiscoveredConverters() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the builder should add discovered converters
        assertTrue("Default value of isAddDiscoveredConverters() should be true",
                builder.isAddDiscoveredConverters());

        // The builder provides a no‑arg method to enable discovered converters.
        // Calling it should keep the flag true (it is already true by default).
        builder.addDiscoveredConverters();
        assertTrue("After calling addDiscoveredConverters(), isAddDiscoveredConverters() should still be true",
                builder.isAddDiscoveredConverters());

        // The current SmallRyeConfigBuilder API does not expose a method to
        // explicitly disable discovered converters. The test therefore verifies
        // the behavior that is supported: the flag remains true when the
        // enabling method is invoked.
    }
}
