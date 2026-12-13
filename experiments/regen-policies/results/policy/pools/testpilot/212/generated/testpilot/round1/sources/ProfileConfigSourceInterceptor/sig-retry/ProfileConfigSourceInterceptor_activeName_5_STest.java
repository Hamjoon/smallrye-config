package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ProfileConfigSourceInterceptor_activeName_5_STest {

    @Test
    public void testActiveNameWithProfiles() {
        // When a list of profiles is supplied, the first profile should be used to
        // prefix the property name with the "%profile." syntax.
        List<String> profiles = Arrays.asList("dev", "test");
        String prefixed = ProfileConfigSourceInterceptor.activeName("my.prop", profiles);
        assertEquals("%dev.my.prop", prefixed);
    }

    @Test
    public void testActiveNameWithoutProfiles() {
        // When the profile list is empty, the original name must be returned unchanged.
        String unchanged = ProfileConfigSourceInterceptor.activeName("my.prop", Collections.emptyList());
        assertEquals("my.prop", unchanged);
    }
}
