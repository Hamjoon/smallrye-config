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

        // The builder only provides a no‑arg method to enable default interceptors.
        // Calling it should keep the flag true.
        builder.addDefaultInterceptors();
        assertTrue("Calling addDefaultInterceptors() should keep the flag true",
                builder.isAddDefaultInterceptors());
    }
}
