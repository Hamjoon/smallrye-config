package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import jakarta.annotation.Priority;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverInterceptors_9_STest {

    // A simple interceptor that does nothing but allows us to control the @Priority value
    @Priority(200)
    public static class HighPriorityFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getConfigSourceInterceptor(ConfigSourceInterceptorContext context) {
            // a no‑op interceptor
            return (configSource, next) -> next.apply(configSource);
        }
    }

    @Test
    public void testDiscoverInterceptors() throws Exception {
        // Build a config builder and register our custom factory
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        builder.addConfigSourceInterceptorFactory(new HighPriorityFactory());

        // Invoke the package‑private discoverInterceptors() method
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.discoverInterceptors();

        // -----------------------------------------------------------------
        // Verify that the built‑in ProfileConfigSourceInterceptor is present
        // -----------------------------------------------------------------
        boolean foundProfile = false;
        for (SmallRyeConfigBuilder.InterceptorWithPriority iwp : interceptors) {
            Field factoryField = SmallRyeConfigBuilder.InterceptorWithPriority.class
                    .getDeclaredField("interceptorFactory");
            factoryField.setAccessible(true);
            Object factory = factoryField.get(iwp);
            if (factory instanceof ProfileConfigSourceInterceptor) {
                foundProfile = true;
                break;
            }
        }
        assertTrue("ProfileConfigSourceInterceptor should be discovered", foundProfile);

        // -----------------------------------------------------------------
        // Verify that our custom factory is present and has the correct priority
        // -----------------------------------------------------------------
        boolean foundCustom = false;
        int customIndex = -1;
        int profileIndex = -1;

        for (int idx = 0; idx < interceptors.size(); idx++) {
            SmallRyeConfigBuilder.InterceptorWithPriority iwp = interceptors.get(idx);
            Field factoryField = SmallRyeConfigBuilder.InterceptorWithPriority.class
                    .getDeclaredField("interceptorFactory");
            factoryField.setAccessible(true);
            Object factory = factoryField.get(iwp);

            if (factory instanceof HighPriorityFactory) {
                foundCustom = true;
                customIndex = idx;
                // also check the stored priority matches the @Priority value
                Field priorityField = SmallRyeConfigBuilder.InterceptorWithPriority.class
                        .getDeclaredField("priority");
                priorityField.setAccessible(true);
                int priority = (int) priorityField.get(iwp);
                assertEquals("Custom factory priority should be 200", 200, priority);
            }
            if (factory instanceof ProfileConfigSourceInterceptor) {
                profileIndex = idx;
            }
        }

        assertTrue("Custom HighPriorityFactory should be discovered", foundCustom);
        assertTrue("ProfileConfigSourceInterceptor should have been located", profileIndex >= 0);
        // The list is sorted by priority (ascending). The built‑in interceptor has a lower
        // priority than our custom one, therefore it must appear before the custom interceptor.
        assertTrue("Profile interceptor should appear before the custom interceptor",
                profileIndex < customIndex);
    }
}
