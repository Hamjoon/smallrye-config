package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultInterceptors_53_STest {

    @Test
    public void testIsAddDefaultInterceptors() {
        // By default the builder should add the default interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add interceptors", builder.isAddDefaultInterceptors());

        // Disable the default interceptors and verify the flag changes
        builder.addDefaultInterceptors(false);
        assertFalse("Interceptors should be disabled after calling addDefaultInterceptors(false)",
                builder.isAddDefaultInterceptors());

        // Re‑enable the default interceptors and verify the flag changes back
        builder.addDefaultInterceptors(true);
        assertTrue("Interceptors should be enabled after calling addDefaultInterceptors(true)",
                builder.isAddDefaultInterceptors());
    }
}
