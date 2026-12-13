package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultInterceptors_56_STest {

    @Test
    public void testIsAddDefaultInterceptors() {
        // By default the builder should add the default interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be to add default interceptors", builder.isAddDefaultInterceptors());

        // Disable the default interceptors and verify the flag changes
        builder.addDefaultInterceptors(false);
        assertFalse("After disabling, the flag should be false", builder.isAddDefaultInterceptors());

        // Re‑enable the default interceptors and verify again
        builder.addDefaultInterceptors(true);
        assertTrue("After re‑enabling, the flag should be true", builder.isAddDefaultInterceptors());
    }
}
