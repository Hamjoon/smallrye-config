package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigValue_17_SBTest {

    @Test
    public void testGetConfigValue() {
        // Interceptor that returns a ConfigValue only for the key "my.prop"
        ConfigSourceInterceptor interceptor = new ConfigSourceInterceptor() {
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                if ("my.prop".equals(name)) {
                    return ConfigValue.builder()
                            .withName(name)
                            .withValue("value")
                            .build();
                }
                // Let the chain continue (i.e. return null) for any other key
                return null;
            }
        };

        // Build a SmallRyeConfig with the interceptor.
        // The InterceptorWithPriority constructor takes only the interceptor;
        // the priority is set via the withPriority() fluent method.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withInterceptors(
                        new SmallRyeConfigBuilder.InterceptorWithPriority(interceptor)
                                .withPriority(0))
                .build();

        // 1. Existing key – should return the value supplied by the interceptor
        ConfigValue cvPresent = config.getConfigValue("my.prop");
        assertNotNull("ConfigValue should not be null for existing key", cvPresent);
        assertEquals("my.prop", cvPresent.getName());
        assertEquals("value", cvPresent.getValue());

        // 2. Missing key – should return a ConfigValue with the name set and no value
        ConfigValue cvMissing = config.getConfigValue("unknown.prop");
        assertNotNull("ConfigValue should never be null", cvMissing);
        assertEquals("unknown.prop", cvMissing.getName());
        assertNull("Value should be null for unknown key", cvMissing.getValue());
    }
}
