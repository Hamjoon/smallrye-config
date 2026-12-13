package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredInterceptors_60_STest {

    @Test
    public void testIsAddDiscoveredInterceptors() {
        // Create a new builder – by default the builder should add discovered interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add discovered interceptors", builder.isAddDiscoveredInterceptors());

        // Disable the addition of discovered interceptors and verify the flag changes
        builder.addDiscoveredInterceptors(false);
        assertFalse("After disabling, the flag should be false", builder.isAddDiscoveredInterceptors());

        // Re‑enable the addition and verify again
        builder.addDiscoveredInterceptors(true);
        assertTrue("After re‑enabling, the flag should be true again", builder.isAddDiscoveredInterceptors());
    }
}
