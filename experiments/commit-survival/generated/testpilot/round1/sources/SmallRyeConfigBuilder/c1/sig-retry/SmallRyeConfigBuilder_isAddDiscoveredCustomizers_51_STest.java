package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_51_STest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // By default the discovered customizers should be added
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Discovered customizers should be enabled by default",
                builder.isAddDiscoveredCustomizers());

        // The builder only provides a no‑arg method to enable discovered customizers.
        // Invoking it should leave the flag enabled.
        builder.addDiscoveredCustomizers();
        assertTrue("Discovered customizers should remain enabled after calling addDiscoveredCustomizers()",
                builder.isAddDiscoveredCustomizers());
    }
}
