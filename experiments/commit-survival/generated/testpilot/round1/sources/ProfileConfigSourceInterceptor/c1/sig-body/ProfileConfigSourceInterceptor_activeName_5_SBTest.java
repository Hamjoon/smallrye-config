package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_activeName_5_SBTest {

    @Test
    public void testActiveName() {
        // Single profile – matching
        assertEquals("foo", ProfileConfigSourceInterceptor.activeName("%dev.foo", new String[]{"dev"}));

        // Single profile – not matching
        assertEquals("%test.foo", ProfileConfigSourceInterceptor.activeName("%test.foo", new String[]{"dev"}));

        // Multiple profiles – match first profile
        assertEquals("bar", ProfileConfigSourceInterceptor.activeName("%dev,prod.bar", new String[]{"dev", "prod"}));

        // Multiple profiles – match second profile
        assertEquals("baz", ProfileConfigSourceInterceptor.activeName("%test,prod.baz", new String[]{"prod"}));

        // Multiple profiles – no match
        assertEquals("%test,stage.qux", ProfileConfigSourceInterceptor.activeName("%test,stage.qux", new String[]{"dev"}));

        // Name does not start with '%'
        assertEquals("plain.name", ProfileConfigSourceInterceptor.activeName("plain.name", new String[]{"dev"}));

        // Empty name
        assertEquals("", ProfileConfigSourceInterceptor.activeName("", new String[]{"dev"}));
    }
}
