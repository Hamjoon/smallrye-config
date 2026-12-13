package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredInterceptors_60_STest {

    @Test
    public void testIsAddDiscoveredInterceptors() {
        // By default the builder should add discovered interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add discovered interceptors", builder.isAddDiscoveredInterceptors());

        // The builder only provides a no‑arg method to enable discovered interceptors.
        // Invoking it should leave the flag true (it is already true by default).
        builder.addDiscoveredInterceptors();
        assertTrue("After calling addDiscoveredInterceptors(), the flag should still be true", 
                   builder.isAddDiscoveredInterceptors());
    }
}
