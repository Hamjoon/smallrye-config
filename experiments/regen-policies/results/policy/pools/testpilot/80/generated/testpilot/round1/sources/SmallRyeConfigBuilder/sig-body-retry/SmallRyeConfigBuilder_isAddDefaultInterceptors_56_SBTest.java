package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultInterceptors_56_SBTest {

    @Test
    public void testIsAddDefaultInterceptors() {
        // Create a fresh builder – the default should be to add the interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("By default SmallRyeConfigBuilder should add default interceptors",
                builder.isAddDefaultInterceptors());

        // Explicitly disable the default interceptors and verify the flag changes
        builder.setAddDefaultInterceptors(false);
        assertFalse("After calling setAddDefaultInterceptors(false) the flag must be false",
                builder.isAddDefaultInterceptors());
    }
}
