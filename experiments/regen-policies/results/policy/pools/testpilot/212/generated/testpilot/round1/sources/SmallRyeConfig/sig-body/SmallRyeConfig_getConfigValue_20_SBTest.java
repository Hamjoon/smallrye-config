package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigValue_20_SBTest {

    @Test
    public void testGetConfigValue() {
        // Interceptor that returns a ConfigValue for the key "my.key"
        ConfigSourceInterceptor interceptor = (name, context) -> {
            if ("my.key".equals(name)) {
                return ConfigValue.builder()
                        .withName(name)
                        .withValue("myValue")
                        .build();
            }
            // delegate to the next interceptor / config source
            return context.proceed(name);
        };

        // Build a SmallRyeConfig with the interceptor (priority does not matter for this test)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addInterceptor(interceptor)
                .build();

        // 1. Existing key – should return the value supplied by the interceptor
        ConfigValue present = config.getConfigValue("my.key");
        assertNotNull("ConfigValue for existing key must not be null", present);
        assertEquals("my.key", present.getName());
        assertEquals("myValue", present.getValue());

        // 2. Missing key – interceptor returns null, so SmallRyeConfig should create an empty ConfigValue
        ConfigValue missing = config.getConfigValue("unknown.key");
        assertNotNull("ConfigValue for missing key must not be null", missing);
        assertEquals("unknown.key", missing.getName());
        assertNull("Value for missing key should be null", missing.getValue());
    }
}
