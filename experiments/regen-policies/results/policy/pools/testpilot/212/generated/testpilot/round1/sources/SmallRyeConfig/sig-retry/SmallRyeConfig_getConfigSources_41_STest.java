package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.stream.StreamSupport;

import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link SmallRyeConfig#getConfigSources(Class)}.
 */
public class SmallRyeConfig_getConfigSources_41_STest {

    // -----------------------------------------------------------------------
    // Test data
    // -----------------------------------------------------------------------
    static final class MyConfigSource implements ConfigSource {
        @Override
        public String getName() {
            return "my-config-source";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }

    static final class MyInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            return context.proceed(name);
        }

        @Override
        public ConfigValue getConfigValue(ConfigSourceInterceptorContext context, String name) {
            return context.proceed(name);
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceInterceptorContext context) {
            return context.proceed();
        }

        @Override
        public Iterable<String> getConfigSourceNames(ConfigSourceInterceptorContext context) {
            return context.proceed();
        }
    }

    // -----------------------------------------------------------------------
    // Test
    // -----------------------------------------------------------------------
    @Test
    public void testGetConfigSources() {
        // Build a SmallRyeConfig with a custom ConfigSource and a custom Interceptor.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources(false)
                .addDiscoveredSources(false)
                .addDefaultInterceptors(false)
                .addDiscoveredInterceptors(false)
                .withSources(new MyConfigSource())
                .withInterceptors(new MyInterceptor())
                .build();

        // -------------------------------------------------------------------
        // Verify that the custom ConfigSource is returned when we ask for
        // ConfigSource.class.
        // -------------------------------------------------------------------
        Iterable<ConfigSource> sources = config.getConfigSources(ConfigSource.class);
        boolean sourceFound = StreamSupport.stream(sources.spliterator(), false)
                .anyMatch(s -> s instanceof MyConfigSource);
        assertTrue("Custom ConfigSource should be present", sourceFound);

        // -------------------------------------------------------------------
        // Verify that the custom Interceptor is returned when we ask for
        // ConfigSourceInterceptor.class.
        // -------------------------------------------------------------------
        Iterable<ConfigSourceInterceptor> interceptors = config.getConfigSources(ConfigSourceInterceptor.class);
        boolean interceptorFound = StreamSupport.stream(interceptors.spliterator(), false)
                .anyMatch(i -> i instanceof MyInterceptor);
        assertTrue("Custom ConfigSourceInterceptor should be present", interceptorFound);
    }
}
