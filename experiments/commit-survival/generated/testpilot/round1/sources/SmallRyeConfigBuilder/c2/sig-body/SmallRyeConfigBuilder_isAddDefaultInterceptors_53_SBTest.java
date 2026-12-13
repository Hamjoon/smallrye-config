package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultInterceptors_53_SBTest {

    @Test
    public void testIsAddDefaultInterceptors() {
        // Create a new builder – by default it should add the default interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of addDefaultInterceptors should be true", builder.isAddDefaultInterceptors());

        // Disable the default interceptors via the public API
        builder.addDefaultInterceptors(false);
        assertFalse("After disabling, addDefaultInterceptors should be false", builder.isAddDefaultInterceptors());

        // Re‑enable them and verify the flag flips back
        builder.addDefaultInterceptors(true);
        assertTrue("After re‑enabling, addDefaultInterceptors should be true again", builder.isAddDefaultInterceptors());
    }
}
