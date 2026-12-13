package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultInterceptors_53_STest {

    @Test
    public void testIsAddDefaultInterceptors() {
        // By default the builder should add the default interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of addDefaultInterceptors should be true",
                builder.isAddDefaultInterceptors());

        // The builder only provides a no‑argument method to add the default interceptors.
        // Invoking it should leave the flag set to true.
        builder.addDefaultInterceptors();
        assertTrue("addDefaultInterceptors() should keep the flag true",
                builder.isAddDefaultInterceptors());
    }
}
