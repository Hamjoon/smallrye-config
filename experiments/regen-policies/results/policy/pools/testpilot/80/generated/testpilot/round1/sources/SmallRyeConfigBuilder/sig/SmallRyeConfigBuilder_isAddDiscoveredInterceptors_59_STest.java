package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredInterceptors_59_STest {

    @Test
    public void testIsAddDiscoveredInterceptors() {
        // By default the builder should add discovered interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDiscoveredInterceptors());

        // Disable the discovery of interceptors and verify the flag changes
        builder.addDiscoveredInterceptors(false);
        assertFalse("After disabling, should be false", builder.isAddDiscoveredInterceptors());

        // Re‑enable and verify again
        builder.addDiscoveredInterceptors(true);
        assertTrue("After re‑enabling, should be true", builder.isAddDiscoveredInterceptors());
    }
}
