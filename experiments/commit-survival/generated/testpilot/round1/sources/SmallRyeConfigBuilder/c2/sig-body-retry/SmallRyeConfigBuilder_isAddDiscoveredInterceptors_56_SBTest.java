package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredInterceptors_56_SBTest {

    @Test
    public void testIsAddDiscoveredInterceptors() {
        // By default the builder should add discovered interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDiscoveredInterceptors());

        // The builder only provides a no‑arg method to enable discovered interceptors.
        // Invoking it should leave the flag true.
        builder.addDiscoveredInterceptors();
        assertTrue("After calling addDiscoveredInterceptors(), should still be true",
                builder.isAddDiscoveredInterceptors());

        // No API is available to disable discovered interceptors in this version,
        // so we only verify that the flag remains true after the enable call.
    }
}
