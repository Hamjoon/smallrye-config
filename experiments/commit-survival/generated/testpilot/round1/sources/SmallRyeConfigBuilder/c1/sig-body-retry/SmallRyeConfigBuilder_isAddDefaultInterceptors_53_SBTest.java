package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultInterceptors_53_SBTest {

    @Test
    public void testIsAddDefaultInterceptors() {
        // By default the builder should add the default interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of addDefaultInterceptors should be true",
                builder.isAddDefaultInterceptors());

        // The builder provides a no‑arg method to explicitly add the default interceptors.
        // Invoking it should leave the flag true.
        builder.addDefaultInterceptors();
        assertTrue("addDefaultInterceptors should still be true after calling the no‑arg method",
                builder.isAddDefaultInterceptors());

        // Re‑invoking the method must not change the flag either.
        builder.addDefaultInterceptors();
        assertTrue("addDefaultInterceptors should remain true after repeated calls",
                builder.isAddDefaultInterceptors());
    }
}
