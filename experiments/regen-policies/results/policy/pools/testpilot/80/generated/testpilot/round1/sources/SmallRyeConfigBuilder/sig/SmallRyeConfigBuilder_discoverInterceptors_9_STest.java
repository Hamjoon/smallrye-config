package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ProfileConfigSourceInterceptor;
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

        // Mock a custom interceptor factory and the interceptor it creates
        ConfigSourceInterceptorFactory customFactory = Mockito.mock(ConfigSourceInterceptorFactory.class);
        ConfigSourceInterceptor customInterceptor = Mockito.mock(ConfigSourceInterceptor.class);
        Mockito.when(customFactory.getConfigSourceInterceptor(Mockito.any()))
               .thenReturn(customInterceptor);

        // Register the custom factory with the builder
        builder.addConfigSourceInterceptorFactory(customFactory);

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

        // Verify that the custom factory was actually invoked during discovery
        Mockito.verify(customFactory, Mockito.atLeastOnce())
               .getConfigSourceInterceptor(Mockito.any());

        // Ensure the list is sorted by priority (higher priority first)
        // The built‑in ProfileConfigSourceInterceptor has a known priority of 100 (as per SmallRyeConfig defaults)
        // The custom interceptor, having no explicit priority, defaults to 0.
        // Therefore the built‑in interceptor should appear before the custom one.
        int profileIndex = -1;
        int customIndex = -1;
        for (int i = 0; i < discovered.size(); i++) {
            Object interceptor = discovered.get(i).getInterceptor();
            if (interceptor instanceof ProfileConfigSourceInterceptor) {
                profileIndex = i;
            }
            if (interceptor == customInterceptor) {
                customIndex = i;
            }
        }
        assertTrue("Profile interceptor should appear before custom interceptor", profileIndex != -1 && customIndex != -1 && profileIndex < customIndex);
    }
}
