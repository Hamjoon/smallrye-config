package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredInterceptors_56_SBTest {

    @Test
    public void testIsAddDiscoveredInterceptors() {
        // Create a new builder – by default the flag should be true (the default in SmallRyeConfigBuilder)
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of addDiscoveredInterceptors should be true", builder.isAddDiscoveredInterceptors());

        // Disable the discovery of interceptors and verify the flag changes accordingly
        builder.addDiscoveredInterceptors(false);
        assertFalse("After disabling, addDiscoveredInterceptors should be false", builder.isAddDiscoveredInterceptors());

        // Re‑enable and verify again
        builder.addDiscoveredInterceptors(true);
        assertTrue("After re‑enabling, addDiscoveredInterceptors should be true", builder.isAddDiscoveredInterceptors());
    }
}
