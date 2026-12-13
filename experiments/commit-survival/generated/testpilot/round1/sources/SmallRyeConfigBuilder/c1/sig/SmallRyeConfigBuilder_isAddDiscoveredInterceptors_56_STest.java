package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredInterceptors_56_STest {

    @Test
    public void testIsAddDiscoveredInterceptors() {
        // Create a new builder – by default the discovered interceptors should be added
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Discovered interceptors should be added by default", builder.isAddDiscoveredInterceptors());

        // Disable the addition of discovered interceptors and verify the flag changes
        builder.addDiscoveredInterceptors(false);
        assertFalse("Discovered interceptors should be disabled after calling addDiscoveredInterceptors(false)",
                builder.isAddDiscoveredInterceptors());

        // Re‑enable and verify again
        builder.addDiscoveredInterceptors(true);
        assertTrue("Discovered interceptors should be re‑enabled after calling addDiscoveredInterceptors(true)",
                builder.isAddDiscoveredInterceptors());
    }
}
