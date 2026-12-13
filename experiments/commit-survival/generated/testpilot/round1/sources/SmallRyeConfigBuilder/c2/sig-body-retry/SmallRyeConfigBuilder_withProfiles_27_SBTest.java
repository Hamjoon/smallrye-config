package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Field;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfiles_27_SBTest {

    @Test
    public void testWithProfiles() {
        // given
        List<String> profiles = Arrays.asList("dev", "test");
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // when
        builder.withProfiles(profiles);

        // then – verify that the profiles list was populated
        try {
            Field profilesField = SmallRyeConfigBuilder.class.getDeclaredField("profiles");
            profilesField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> actualProfiles = (List<String>) profilesField.get(builder);
            assertEquals("Builder should contain the supplied profiles", profiles, actualProfiles);
        } catch (Exception e) {
            fail("Unable to access profiles field via reflection: " + e);
        }

        // then – verify that the default interceptor (ProfileConfigSourceInterceptor.Factory) was added
        try {
            Field interceptorsField = SmallRyeConfigBuilder.class.getDeclaredField("interceptors");
            interceptorsField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<Object> interceptors = (List<Object>) interceptorsField.get(builder);
            assertFalse("Interceptors list should not be empty after withProfiles()", interceptors.isEmpty());

            // The factory class may be a nested static class; avoid a direct compile‑time reference.
            final String expectedFactoryClassName = ProfileConfigSourceInterceptor.class.getName() + "$Factory";

            boolean hasProfileFactory = interceptors.stream()
                    .anyMatch(i -> i != null && i.getClass().getName().equals(expectedFactoryClassName));
            assertTrue("ProfileConfigSourceInterceptor.Factory must be added by withProfiles()", hasProfileFactory);
        } catch (Exception e) {
            fail("Unable to access interceptors field via reflection: " + e);
        }
    }
}
