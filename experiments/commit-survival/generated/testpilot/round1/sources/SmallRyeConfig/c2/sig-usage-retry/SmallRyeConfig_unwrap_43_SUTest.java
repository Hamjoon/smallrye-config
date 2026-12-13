package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_unwrap_43_SUTest {

    @Test
    public void testUnwrapSupportedType() {
        // Build a SmallRyeConfig instance using the builder with the default sources and converters.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // 1. Unwrap to SmallRyeConfig – should return the same instance.
        SmallRyeConfig unwrapped = config.unwrap(SmallRyeConfig.class);
        assertSame("unwrap(SmallRyeConfig.class) must return the original config instance", config, unwrapped);
    }

    @Test
    public void testUnwrapUnsupportedType() {
        // Build a SmallRyeConfig instance using the builder with the default sources and converters.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // 2. Unwrap to an unsupported type – should throw IllegalArgumentException.
        try {
            config.unwrap(ConfigSourceInterceptor.class);
            fail("Expected IllegalArgumentException when unwrapping an unsupported type");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes.
        }
    }
}
