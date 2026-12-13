package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverInterceptors_9_STest {

    @Test
    public void testDiscoverInterceptors() throws Exception {
        // Builder without a profile – the Profile interceptor must NOT be present
        SmallRyeConfigBuilder builderNoProfile = new SmallRyeConfigBuilder();
        List<?> noProfileInterceptors = builderNoProfile.discoverInterceptors();
        assertNotNull(noProfileInterceptors);
        assertTrue(noProfileInterceptors.isEmpty() || noProfileInterceptors.stream()
                .noneMatch(this::isProfileInterceptor));

        // Builder with a profile – the Profile interceptor MUST be present
        SmallRyeConfigBuilder builderWithProfile = new SmallRyeConfigBuilder();

        // The public API to set a profile (`setProfile`) is not available in the version
        // of SmallRyeConfigBuilder used for the test. We therefore set the profile
        // field via reflection.
        Field profileField = SmallRyeConfigBuilder.class.getDeclaredField("profile");
        profileField.setAccessible(true);
        profileField.set(builderWithProfile, "dev");

        List<?> withProfileInterceptors = builderWithProfile.discoverInterceptors();
        assertNotNull(withProfileInterceptors);
        assertFalse(withProfileInterceptors.isEmpty());

        boolean foundProfile = withProfileInterceptors.stream()
                .anyMatch(this::isProfileInterceptor);
        assertTrue("ProfileConfigSourceInterceptor should be discovered when a profile is set", foundProfile);
    }

    /**
     * Helper that inspects the {@code InterceptorWithPriority} wrapper used by
     * {@link SmallRyeConfigBuilder#discoverInterceptors()} and returns {@code true}
     * if the wrapped interceptor is an instance of {@link ProfileConfigSourceInterceptor}.
     */
    private boolean isProfileInterceptor(Object wrapper) {
        try {
            Field interceptorField = wrapper.getClass().getDeclaredField("interceptor");
            interceptorField.setAccessible(true);
            Object interceptor = interceptorField.get(wrapper);
            return interceptor instanceof ProfileConfigSourceInterceptor;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the structure of the wrapper changes, the test should fail loudly.
            throw new AssertionError("Unable to inspect interceptor wrapper", e);
        }
    }
}
