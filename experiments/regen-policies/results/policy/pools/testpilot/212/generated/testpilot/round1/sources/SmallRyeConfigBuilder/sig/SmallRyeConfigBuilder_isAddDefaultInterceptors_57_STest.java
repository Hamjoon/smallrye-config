package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDefaultInterceptors_57_STest {

    @Test
    public void testIsAddDefaultInterceptors() {
        // Create a new builder – by default it should add the default interceptors
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default builder should add default interceptors", builder.isAddDefaultInterceptors());

        // Disable the default interceptors and verify the flag changes
        builder.addDefaultInterceptors(false);
        assertFalse("Builder should not add default interceptors after disabling", builder.isAddDefaultInterceptors());

        // Re‑enable the default interceptors and verify again
        builder.addDefaultInterceptors(true);
        assertTrue("Builder should add default interceptors after re‑enabling", builder.isAddDefaultInterceptors());
    }
}
