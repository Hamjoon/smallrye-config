package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public class ProfileConfigSourceInterceptor_convertProfile_6_SBTest {

    @Test
    public void testConvertProfile() {
        // Normal conversion – comma‑separated values should be split and trimmed
        List<String> profiles = ProfileConfigSourceInterceptor.convertProfile("dev, prod ,test");
        assertEquals(3, profiles.size());
        assertThat(profiles, contains("dev", "prod", "test"));

        // Null input – should result in an empty list, never null
        List<String> empty = ProfileConfigSourceInterceptor.convertProfile(null);
        assertNotNull(empty);
        assertTrue(empty.isEmpty());
    }
}
