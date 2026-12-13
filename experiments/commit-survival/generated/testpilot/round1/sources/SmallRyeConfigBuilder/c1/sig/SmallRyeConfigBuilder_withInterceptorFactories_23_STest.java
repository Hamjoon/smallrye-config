package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.source.MapConfigSource;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Tests for {@link SmallRyeConfigBuilder#withInterceptorFactories(ConfigSourceInterceptorFactory...)}.
 */
public class SmallRyeConfigBuilder_withInterceptorFactories_23_STest {

    /**
     * Verifies that a custom {@link ConfigSourceInterceptorFactory} supplied via
     * {@code withInterceptorFactories} is invoked when the configuration is built.
     * The interceptor simply prefixes the original value with {@code "intercepted-"}.
     */
    @Test
    public void testWithInterceptorFactories() {
        // --- arrange ---------------------------------------------------------
        // a simple map‑based config source containing a single property
        MapConfigSource source = new MapConfigSource(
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
