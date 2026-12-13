package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredInterceptors_56_STest {

    @Test
    public void testIsAddDiscoveredInterceptors() {
        // By default the builder should add discovered interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Discovered interceptors should be added by default",
                builder.isAddDiscoveredInterceptors());

        // The current API only provides a no‑arg method to *enable* discovered interceptors.
        // Invoking it should leave the flag true (it is idempotent).
        builder.addDiscoveredInterceptors();
        assertTrue("Discovered interceptors should still be enabled after calling addDiscoveredInterceptors()",
                builder.isAddDiscoveredInterceptors());

        // No method exists to disable discovered interceptors, so we only verify the
        // positive path provided by the API.
    }
}
