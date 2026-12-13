package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultInterceptors_53_STest {

    @Test
    public void testIsAddDefaultInterceptors() {
        // By default the builder should add the default interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of addDefaultInterceptors should be true", builder.isAddDefaultInterceptors());

        // Disable the default interceptors and verify the flag changes
        builder.addDefaultInterceptors(false);
        assertFalse("addDefaultInterceptors should be false after disabling it", builder.isAddDefaultInterceptors());

        // Re‑enable the default interceptors and verify again
        builder.addDefaultInterceptors(true);
        assertTrue("addDefaultInterceptors should be true after re‑enabling it", builder.isAddDefaultInterceptors());
    }
}
