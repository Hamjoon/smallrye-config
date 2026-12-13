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

        // The current API only provides a no‑arg method to add the default interceptors.
        // Invoking it should leave the flag unchanged (still true).
        builder.addDefaultInterceptors();
        assertTrue("After invoking addDefaultInterceptors(), the flag should remain true",
                builder.isAddDefaultInterceptors());
    }
}
