package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withProfile_26_SBTest {

    @Test
    public void testWithProfile() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        builder.withProfile("test-profile");

        // -----------------------------------------------------------------
        // Verify that the profile string has been converted and stored
        // -----------------------------------------------------------------
        Field profilesField = SmallRyeConfigBuilder.class.getDeclaredField("profiles");
        profilesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> profiles = (List<String>) profilesField.get(builder);
        assertNotNull("Profiles list should not be null", profiles);
        assertEquals("Exactly one profile should have been added", 1, profiles.size());
        assertEquals("The stored profile should match the supplied value", "test-profile", profiles.get(0));

        // -----------------------------------------------------------------
        // Verify that the default interceptor (ProfileConfigSourceInterceptor)
        // has been added by the call to addDefaultInterceptors()
        // -----------------------------------------------------------------
        Field interceptorFactoriesField = SmallRyeConfigBuilder.class.getDeclaredField("interceptorFactories");
        interceptorFactoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptorFactory> factories = (List<ConfigSourceInterceptorFactory>) interceptorFactoriesField.get(builder);
        assertNotNull("Interceptor factories list should not be null", factories);

        // Use a name‑based check to avoid compile‑time coupling to the exact factory class name.
        boolean hasProfileFactory = factories.stream()
                .anyMatch(f -> f.getClass().getSimpleName().contains("ProfileConfigSourceInterceptor"));
        assertTrue("ProfileConfigSourceInterceptor factory should be present after withProfile()", hasProfileFactory);
    }
}
