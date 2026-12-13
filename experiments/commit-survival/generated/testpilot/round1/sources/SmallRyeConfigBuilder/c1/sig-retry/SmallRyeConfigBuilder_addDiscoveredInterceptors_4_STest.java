package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_STest {

    @Test
    public void testAddDiscoveredInterceptors() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the fluent API returns the same instance
        assertSame("addDiscoveredInterceptors should return the builder itself",
                builder, builder.addDiscoveredInterceptors());

        // Use reflection to obtain the internal list of interceptor factories
        Field factoriesField = SmallRyeConfigBuilder.class.getDeclaredField("interceptorFactories");
        factoriesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigSourceInterceptorFactory> factories =
                (List<ConfigSourceInterceptorFactory>) factoriesField.get(builder);

        // The list must contain the built‑in factories that are always discovered:
        //   * ProfileConfigSourceInterceptor (or its factory)
        //   * Converters (or its factory)
        boolean hasProfileFactory = factories.stream()
                .anyMatch(f -> f.getClass().getName()
                        .contains("ProfileConfigSourceInterceptor"));
        boolean hasConvertersFactory = factories.stream()
                .anyMatch(f -> f.getClass().getName()
                        .contains("Converters"));

        assertTrue("Discovered interceptors should include the ProfileConfigSourceInterceptor factory",
                hasProfileFactory);
        assertTrue("Discovered interceptors should include the Converters factory",
                hasConvertersFactory);
    }
}
