package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_unwrap_43_SUTest {

    @Test
    public void testUnwrap() {
        // Build a SmallRyeConfig instance using the builder.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // include system properties, env vars, etc.
                .addDiscoveredSources()       // discover any @ConfigSource on the classpath
                .addDiscoveredConverters()    // discover any @Converter on the classpath
                .build();

        // 1. Unwrapping to SmallRyeConfig should return the same instance.
        SmallRyeConfig unwrapped = config.unwrap(SmallRyeConfig.class);
        assertSame("unwrap(SmallRyeConfig.class) must return the original instance", config, unwrapped);

        // 2. Unwrapping to an unrelated type should return null (the contract of Config.unwrap).
        String notAConfig = config.unwrap(String.class);
        assertNull("unwrap(String.class) must return null for unrelated types", notAConfig);
    }
}
