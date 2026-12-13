package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_activeName_5_SBTest {

    @Test
    public void testActiveName() {
        // 1. No leading '%' – name should be returned unchanged
        assertEquals("foo.bar", ProfileConfigSourceInterceptor.activeName("foo.bar", Arrays.asList("dev")));

        // 2. Single‑profile property name that matches the active profile
        assertEquals("foo.bar", ProfileConfigSourceInterceptor.activeName("%dev.foo.bar", Arrays.asList("dev")));

        // 3. Single‑profile property name that does NOT match the active profile
        assertEquals("%prod.foo.bar", ProfileConfigSourceInterceptor.activeName("%prod.foo.bar", Arrays.asList("dev")));

        // 4. Multiple‑profile property name where the first profile matches
        assertEquals("foo.bar", ProfileConfigSourceInterceptor.activeName("%dev,prod.foo.bar", Arrays.asList("dev")));

        // 5. Multiple‑profile property name where a later profile matches
        assertEquals("foo.bar", ProfileConfigSourceInterceptor.activeName("%test,dev.foo.bar", Arrays.asList("dev")));

        // 6. Multiple‑profile property name with no matching profile
        assertEquals("%test,stage.foo.bar",
                ProfileConfigSourceInterceptor.activeName("%test,stage.foo.bar", Arrays.asList("dev")));

        // 7. Multiple‑profile property name where the active profile list contains several entries
        List<String> activeProfiles = Arrays.asList("stage", "dev");
        assertEquals("foo.bar", ProfileConfigSourceInterceptor.activeName("%dev,stage.foo.bar", activeProfiles));
        assertEquals("foo.bar", ProfileConfigSourceInterceptor.activeName("%stage,prod.foo.bar", activeProfiles));

        // 8. Edge case: empty name should be returned as‑is
        assertEquals("", ProfileConfigSourceInterceptor.activeName("", Arrays.asList("dev")));

        // 9. Edge case: name starts with '%' but has no '.' – should be returned unchanged
        assertEquals("%dev", ProfileConfigSourceInterceptor.activeName("%dev", Arrays.asList("dev")));
    }
}
