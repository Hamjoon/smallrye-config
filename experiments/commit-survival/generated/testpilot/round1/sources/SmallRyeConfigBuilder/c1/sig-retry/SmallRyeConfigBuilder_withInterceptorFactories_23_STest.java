package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SmallRyeConfigBuilder#withInterceptorFactories(ConfigSourceInterceptorFactory...)}.
 */
public class SmallRyeConfigBuilder_withInterceptorFactories_23_STest {

    /**
     * Simple {@link ConfigSource} implementation backed by a {@link Map}.
     */
    private static class SimpleMapConfigSource implements ConfigSource {
        private final Map<String, String> map;
        private final String name;
        private final int ordinal;

        SimpleMapConfigSource(Map<String, String> map, String name, int ordinal) {
            this.map = map;
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return map;
        }

        @Override
        public String getValue(String propertyName) {
            return map.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return map.keySet();
        }
    }

    /**
     * Verifies that a custom {@link ConfigSourceInterceptorFactory} supplied via
     * {@code withInterceptorFactories} is invoked when the configuration is built.
     * The interceptor simply prefixes the original value with {@code "intercepted-"}.
     */
    @Test
    public void testWithInterceptorFactories() {
        // --- arrange ---------------------------------------------------------
        // a simple map‑based config source containing a single property
        ConfigSource source = new SimpleMapConfigSource(
                Collections.singletonMap("my.prop", "original"),
                "test-source",
                100);

        // a custom interceptor factory that prefixes any value it sees
        ConfigSourceInterceptorFactory prefixFactory = new ConfigSourceInterceptorFactory() {
            @Override
            public ConfigSourceInterceptor getInterceptor(ConfigSourceInterceptorContext context) {
                return new ConfigSourceInterceptor() {
                    @Override
                    public String getValue(ConfigSourceInterceptorContext ctx, String name) {
                        // obtain the original value from the next interceptor / source
                        String original = ctx.proceed(name);
                        // if a value is present, prefix it; otherwise return null
                        return original != null ? "intercepted-" + original : null;
                    }

                    @Override
                    public Iterable<String> getValueNames(ConfigSourceInterceptorContext ctx) {
                        // delegate name enumeration unchanged
                        return ctx.proceedNames();
                    }
                };
            }
        };

        // build the configuration, registering the source and the interceptor factory
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                .withInterceptorFactories(prefixFactory);

        // --- act -------------------------------------------------------------
        SmallRyeConfig config = builder.build();

        // --- assert ----------------------------------------------------------
        // the interceptor should have transformed the original value
        String value = config.getValue("my.prop", String.class);
        assertEquals("intercepted-original", value);
    }
}
