package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_discoverInterceptors_9_STest {

    @Test
    public void testDiscoverInterceptors() {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Mock a custom interceptor
        ConfigSourceInterceptor customInterceptor = Mockito.mock(ConfigSourceInterceptor.class);

        // Register the custom interceptor directly with the builder
        // (the builder API provides a method for this)
        builder.addConfigSourceInterceptor(customInterceptor);

        // Discover all interceptors
        List<SmallRyeConfigBuilder.InterceptorWithPriority> discovered = builder.discoverInterceptors();

        // The list must contain at least the built‑in ProfileConfigSourceInterceptor
        assertThat("Built‑in ProfileConfigSourceInterceptor should be present",
                discovered,
                hasItem(hasProperty("interceptor", instanceOf(ProfileConfigSourceInterceptor.class))));

        // The list must also contain the custom interceptor we registered
        assertThat("Custom interceptor should be present",
                discovered,
                hasItem(hasProperty("interceptor", is(customInterceptor))));

        // Ensure the list is sorted by priority (higher priority first)
        // The built‑in ProfileConfigSourceInterceptor has a known priority of 100 (as per SmallRyeConfig defaults)
        // The custom interceptor, having no explicit priority, defaults to 0.
        // Therefore the built‑in interceptor should appear before the custom one.
        ConfigSourceInterceptorContext dummyContext = Mockito.mock(ConfigSourceInterceptorContext.class);

        int profileIndex = -1;
        int customIndex = -1;
        for (int i = 0; i < discovered.size(); i++) {
            ConfigSourceInterceptor interceptor = discovered.get(i).getInterceptor(dummyContext);
            if (interceptor instanceof ProfileConfigSourceInterceptor) {
                profileIndex = i;
            }
            if (interceptor == customInterceptor) {
                customIndex = i;
            }
        }
        assertTrue("Profile interceptor should appear before custom interceptor",
                profileIndex != -1 && customIndex != -1 && profileIndex < customIndex);
    }
}
