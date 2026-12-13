package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_activeName_5_SBTest {

    @Test
    public void testActiveName() {
        // Single profile match
        List<String> profiles1 = Arrays.asList("dev");
        String result1 = ProfileConfigSourceInterceptor.activeName("%dev.foo.bar", profiles1);
        assertEquals("foo.bar", result1);

        // Single profile no match – should return original name
        List<String> profiles2 = Arrays.asList("dev");
        String result2 = ProfileConfigSourceInterceptor.activeName("%prod.foo.bar", profiles2);
        assertEquals("%prod.foo.bar", result2);

        // Multiple profiles – match second profile
        List<String> profiles3 = Arrays.asList("prod");
        String result3 = ProfileConfigSourceInterceptor.activeName("%dev,prod.foo.bar", profiles3);
        assertEquals("foo.bar", result3);

        // Multiple profiles – no match
        List<String> profiles4 = Arrays.asList("test");
        String result4 = ProfileConfigSourceInterceptor.activeName("%dev,prod.foo.bar", profiles4);
        assertEquals("%dev,prod.foo.bar", result4);

        // Name does not start with '%' – should be unchanged
        List<String> profiles5 = Arrays.asList("any");
        String result5 = ProfileConfigSourceInterceptor.activeName("regular.property", profiles5);
        assertEquals("regular.property", result5);
    }
}
