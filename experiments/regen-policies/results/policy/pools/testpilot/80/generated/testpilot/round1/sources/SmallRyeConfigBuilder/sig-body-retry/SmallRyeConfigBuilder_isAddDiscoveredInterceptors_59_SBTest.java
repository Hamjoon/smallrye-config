package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredInterceptors_59_SBTest {

    @Test
    public void testIsAddDiscoveredInterceptors() {
        // By default the builder should add discovered interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of addDiscoveredInterceptors should be true",
                builder.isAddDiscoveredInterceptors());

        // The builder provides a no‑arg method to enable discovery; calling it should keep the flag true
        builder.addDiscoveredInterceptors();
        assertTrue("After calling addDiscoveredInterceptors(), the flag should still be true",
                builder.isAddDiscoveredInterceptors());
    }
}
