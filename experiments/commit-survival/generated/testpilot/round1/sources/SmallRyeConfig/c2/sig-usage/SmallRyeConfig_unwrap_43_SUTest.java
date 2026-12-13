package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_unwrap_43_SUTest {

    @Test
    public void testUnwrap() {
        // Build a SmallRyeConfig instance using the builder with the default sources and converters.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        // 1. Unwrap to SmallRyeConfig – should return the same instance.
        SmallRyeConfig unwrapped = config.unwrap(SmallRyeConfig.class);
        assertSame("unwrap(SmallRyeConfig.class) must return the original config instance", config, unwrapped);

        // 2. Unwrap to an unrelated type – should return null.
        ConfigSourceInterceptor unrelated = config.unwrap(ConfigSourceInterceptor.class);
        assertNull("unwrap of an unrelated type should return null", unrelated);
    }
}
