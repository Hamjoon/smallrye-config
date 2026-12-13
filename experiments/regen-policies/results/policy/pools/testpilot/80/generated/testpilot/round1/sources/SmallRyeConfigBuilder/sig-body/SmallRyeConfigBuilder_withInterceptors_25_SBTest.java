package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SmallRyeConfigBuilder#withInterceptors(ConfigSourceInterceptor...)}.
 */
public class SmallRyeConfigBuilder_withInterceptors_25_SBTest {

    /**
     * Verifies that an interceptor supplied via {@code withInterceptors} is actually invoked
     * when a configuration value is requested. The test interceptor returns a fixed value
     * for a known key without delegating to the underlying configuration sources.
     */
    @Test
    public void testWithInterceptors() {
        // a simple interceptor that returns a constant value for the key "my.prop"
        ConfigSourceInterceptor testInterceptor = new ConfigSourceInterceptor() {
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                if ("my.prop".equals(name)) {
                    return ConfigValue.builder()
                            .withName(name)
                            .withValue("intercepted")
                            .build();
                }
                // otherwise let the chain continue (there are no other sources in this test)
                return context.proceed(name);
            }
        };

        // Build a SmallRyeConfig instance with the interceptor attached
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withInterceptors(testInterceptor)   // method under test
                .build();

        // The interceptor should supply the value, so the config must return it
        String value = config.getValue("my.prop", String.class);
        assertEquals("intercepted", value);
    }
}
