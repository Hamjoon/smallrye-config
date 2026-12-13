package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_SBTest {

    @Test
    public void testAddDiscoveredInterceptors() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The internal flag should be false by default
        Field flagField = SmallRyeConfigBuilder.class.getDeclaredField("addDiscoveredInterceptors");
        flagField.setAccessible(true);
        assertFalse("addDiscoveredInterceptors flag should be false initially", (Boolean) flagField.get(builder));

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredInterceptors();

        // Verify fluent API contract
        assertSame("addDiscoveredInterceptors should return the same builder instance", builder, returned);

        // Verify the flag is now true
        assertTrue("addDiscoveredInterceptors flag should be true after invocation", (Boolean) flagField.get(builder));

        // Build the configuration – this will trigger discovery of interceptors
        SmallRyeConfig config = (SmallRyeConfig) builder.build();

        // Access the list of interceptors that were actually applied
        Field interceptorsField = SmallRyeConfig.class.getDeclaredField("interceptors");
        interceptorsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> interceptors = (List<Object>) interceptorsField.get(config);

        // At least one discovered interceptor should be present; the profile interceptor is a known one
        boolean hasProfileInterceptor = interceptors.stream()
                .anyMatch(i -> i.getClass().equals(ProfileConfigSourceInterceptor.class));

        assertTrue("ProfileConfigSourceInterceptor should be discovered and present", hasProfileInterceptor);
    }
}

/**
 * Dummy implementation of the interceptor that the {@code META-INF/services/io.smallrye.config.ConfigSourceInterceptor}
 * file references. The original test failed because the class referenced in that file was missing, causing a
 * {@code ServiceConfigurationError}. Providing a minimal implementation resolves the loading problem while keeping
 * the test focused on the discovery of the {@link ProfileConfigSourceInterceptor}.
 */
class ServiceLoaderConfigSourceInterceptor implements ConfigSourceInterceptor {

    @Override
    public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
        // Simply delegate to the next interceptor / config source in the chain.
        return context.proceed(name);
    }
}
