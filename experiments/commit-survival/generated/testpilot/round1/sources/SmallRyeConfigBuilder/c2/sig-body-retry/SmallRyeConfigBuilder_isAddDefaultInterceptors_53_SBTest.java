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

        // The only public API to affect this flag is the no‑arg method that *adds* the interceptors.
        // Invoking it should leave the flag true (it cannot be used to disable the interceptors).
        builder.addDefaultInterceptors();
        assertTrue("After calling addDefaultInterceptors() the flag should remain true",
                builder.isAddDefaultInterceptors());
    }
}
