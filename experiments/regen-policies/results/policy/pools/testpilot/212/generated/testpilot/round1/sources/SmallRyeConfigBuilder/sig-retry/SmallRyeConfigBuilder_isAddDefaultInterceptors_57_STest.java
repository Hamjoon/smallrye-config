package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultInterceptors_57_STest {

    @Test
    public void testIsAddDefaultInterceptors() {
        // By default the builder should add default interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default builder should add default interceptors", builder.isAddDefaultInterceptors());

        // The builder provides a no‑arg addDefaultInterceptors() method that enables the flag.
        // Calling it should keep the flag true.
        builder.addDefaultInterceptors();
        assertTrue("Builder should still add default interceptors after calling addDefaultInterceptors()", builder.isAddDefaultInterceptors());
    }
}
