package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_unwrap_45_SUTest {

    @Test
    public void testUnwrap() {
        // Build a SmallRyeConfig instance using the builder.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // add the default config sources (system properties, env vars, etc.)
                .addDiscoveredSources()       // discover any additional sources on the classpath
                .addDiscoveredConverters()    // discover any additional converters on the classpath
                .build();

        // The unwrap method should return the same instance when asked for SmallRyeConfig.class
        SmallRyeConfig unwrapped = config.unwrap(SmallRyeConfig.class);
        assertSame("unwrap(SmallRyeConfig.class) should return the original instance", config, unwrapped);

        // When asked for a type that the config does not support, it should throw IllegalArgumentException.
        try {
            config.unwrap(String.class);
            fail("unwrap(String.class) should have thrown IllegalArgumentException because the type is not supported");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
