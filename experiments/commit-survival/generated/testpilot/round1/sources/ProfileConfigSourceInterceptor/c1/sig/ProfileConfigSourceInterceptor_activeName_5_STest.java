package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_activeName_5_STest {

    @Test
    public void testActiveName() {
        String[] profiles = { "dev", "test" };

        // Matching the first profile in the list
        assertEquals("my.prop",
                ProfileConfigSourceInterceptor.activeName("my.prop%dev", profiles));

        // Matching the second profile in the list
        assertEquals("my.prop",
                ProfileConfigSourceInterceptor.activeName("my.prop%test", profiles));

        // No matching profile – the original name should be returned unchanged
        assertEquals("my.prop%prod",
                ProfileConfigSourceInterceptor.activeName("my.prop%prod", profiles));

        // No profile suffix at all – the name should be returned unchanged
        assertEquals("my.prop",
                ProfileConfigSourceInterceptor.activeName("my.prop", profiles));
    }
}
