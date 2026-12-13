package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_activeName_5_SBTest {

    @Test
    public void testActiveName() {
        // 1. Name does not start with '%' -> should be returned unchanged
        assertEquals("plain.name", ProfileConfigSourceInterceptor.activeName("plain.name", new String[]{"dev"}));

        // 2. Single‑profile property that matches the active profile
        assertEquals("foo.bar", ProfileConfigSourceInterceptor.activeName("%dev.foo.bar", new String[]{"dev"}));

        // 3. Single‑profile property that does NOT match any active profile
        assertEquals("%test.foo", ProfileConfigSourceInterceptor.activeName("%test.foo", new String[]{"dev"}));

        // 4. Multiple‑profile property where the first profile matches
        assertEquals("value", ProfileConfigSourceInterceptor.activeName("%dev,prod.value", new String[]{"dev", "prod"}));

        // 5. Multiple‑profile property where a later profile matches
        assertEquals("value", ProfileConfigSourceInterceptor.activeName("%dev,prod.value", new String[]{"prod"}));

        // 6. Multiple‑profile property where none of the profiles match
        assertEquals("%stage,qa.value", ProfileConfigSourceInterceptor.activeName("%stage,qa.value", new String[]{"dev"}));

        // 7. Multiple‑profile property with more than two profiles, matching the middle one
        assertEquals("final", ProfileConfigSourceInterceptor.activeName("%dev,prod,qa.final", new String[]{"qa"}));

        // 8. Multiple‑profile property with duplicate profiles in the active list
        assertEquals("shared", ProfileConfigSourceInterceptor.activeName("%dev,prod.shared", new String[]{"dev", "dev"}));

        // 9. Empty profile list – any '%' prefixed name should be returned unchanged
        assertEquals("%dev.only", ProfileConfigSourceInterceptor.activeName("%dev.only", new String[]{}));

        // 10. Name with a profile that is a prefix of another profile (e.g., "dev" vs "devops")
        //    Only an exact match should succeed.
        assertEquals("%devops.service", ProfileConfigSourceInterceptor.activeName("%devops.service", new String[]{"dev"}));
        assertEquals("service", ProfileConfigSourceInterceptor.activeName("%dev.service", new String[]{"devops", "dev"}));
    }
}
