package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverInterceptors_9_STest {

    // A simple interceptor that does nothing but allows us to control the @Priority value
    @Priority(200)
    public static class HighPriorityFactory implements ConfigSourceInterceptorFactory {
        @Override
        public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
            // a no‑op interceptor that simply forwards the call
            return (configSource, ctx) -> ctx.proceed(configSource);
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
            Object factoryObj = factoryField.get(iwp);

            if (factoryObj instanceof ConfigSourceInterceptorFactory) {
                ConfigSourceInterceptorFactory factory = (ConfigSourceInterceptorFactory) factoryObj;
                // invoke the factory with a dummy context to obtain the interceptor instance
                ConfigSourceInterceptor interceptor = factory.getInterceptor(new ConfigSourceInterceptorContext() {
                    @Override
                    public ConfigValue proceed(ConfigSource configSource) {
                        return null; // we only need the type, not the actual value
                    }
                });
                if (interceptor instanceof ProfileConfigSourceInterceptor) {
                    foundProfile = true;
                    break;
                }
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
            Object factoryObj = factoryField.get(iwp);

            // check for our custom factory
            if (factoryObj instanceof HighPriorityFactory) {
                foundCustom = true;
                customIndex = idx;

                // also check the stored priority matches the @Priority value
                Field priorityField = SmallRyeConfigBuilder.InterceptorWithPriority.class
                        .getDeclaredField("priority");
                priorityField.setAccessible(true);
                int priority = (int) priorityField.get(iwp);
                assertEquals("Custom factory priority should be 200", 200, priority);
            }

            // check for the built‑in profile interceptor (by creating the interceptor instance)
            if (factoryObj instanceof ConfigSourceInterceptorFactory) {
                ConfigSourceInterceptorFactory factory = (ConfigSourceInterceptorFactory) factoryObj;
                ConfigSourceInterceptor interceptor = factory.getInterceptor(new ConfigSourceInterceptorContext() {
                    @Override
                    public ConfigValue proceed(ConfigSource configSource) {
                        return null;
                    }
                });
                if (interceptor instanceof ProfileConfigSourceInterceptor) {
                    profileIndex = idx;
                }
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
