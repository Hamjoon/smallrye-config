package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_activeName_5_STest {

    @Test
    public void testActiveName() {
        // Normal case: a non‑empty profiles array – the first profile should be used as a prefix.
        String result = ProfileConfigSourceInterceptor.activeName("my.prop", new String[] { "dev", "test" });
        assertEquals("%dev.my.prop", result);

        // Empty profiles array – the name must be returned unchanged.
        result = ProfileConfigSourceInterceptor.activeName("my.prop", new String[0]);
        assertEquals("my.prop", result);

        // Null profiles – the name must be returned unchanged.
        result = ProfileConfigSourceInterceptor.activeName("my.prop", null);
        assertEquals("my.prop", result);
    }
}
