package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_activeName_5_STest {

    @Test
    public void testActiveName() {
        // Matching the first profile in the list (active profile = "dev")
        assertEquals("my.prop",
                ProfileConfigSourceInterceptor.activeName("my.prop%dev", "dev"));

        // Matching the second profile in the list (active profile = "test")
        assertEquals("my.prop",
                ProfileConfigSourceInterceptor.activeName("my.prop%test", "test"));

        // No matching profile – the original name should be returned unchanged
        assertEquals("my.prop%prod",
                ProfileConfigSourceInterceptor.activeName("my.prop%prod", "dev"));

        // No profile suffix at all – the name should be returned unchanged
        assertEquals("my.prop",
                ProfileConfigSourceInterceptor.activeName("my.prop", "dev"));
    }
}
