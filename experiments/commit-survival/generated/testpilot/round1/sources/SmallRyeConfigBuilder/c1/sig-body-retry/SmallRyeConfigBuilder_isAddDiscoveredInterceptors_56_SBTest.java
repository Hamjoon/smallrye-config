package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredInterceptors_56_SBTest {

    @Test
    public void testIsAddDiscoveredInterceptors() {
        // Create a new builder – by default the flag should be true (the default in SmallRyeConfigBuilder)
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of addDiscoveredInterceptors should be true",
                builder.isAddDiscoveredInterceptors());

        // The builder only provides a no‑arg method to enable discovery.
        // Calling it should leave the flag true (it is already enabled by default).
        builder.addDiscoveredInterceptors();
        assertTrue("After calling addDiscoveredInterceptors() the flag should still be true",
                builder.isAddDiscoveredInterceptors());
    }
}
