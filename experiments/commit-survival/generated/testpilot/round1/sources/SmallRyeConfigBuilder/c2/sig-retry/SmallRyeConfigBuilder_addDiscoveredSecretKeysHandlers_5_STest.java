package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSources;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigBuilder_addDiscoveredSecretKeysHandlers_5_STest {

    @Test
    public void testAddDiscoveredSecretKeysHandlers() {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // The method should be fluent – it must return the same builder instance
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();
        assertSame("addDiscoveredSecretKeysHandlers should return the same builder instance", builder, returned);

        // Calling it a second time must still return the same instance and must not break the builder
        SmallRyeConfigBuilder secondReturned = builder.addDiscoveredSecretKeysHandlers();
        assertSame("Repeated calls must keep returning the original builder", builder, secondReturned);

        // Build a config – even when no secret‑key handlers are discovered the builder must still produce a config
        SmallRyeConfig config = builder.build();
        assertNotNull("Config built after addDiscoveredSecretKeysHandlers must not be null", config);
        assertThat("Resulting config should be an instance of SmallRyeConfig", config, instanceOf(SmallRyeConfig.class));

        // Verify that the config can resolve a simple property (ensuring the builder is still functional)
        // Add a property source programmatically to be sure the config works
        Map<String, String> props = Collections.singletonMap("test.key", "testValue");
        builder.withSources(ConfigSources.fromMap(props, "test-source"));
        SmallRyeConfig configWithProp = builder.build();
        assertEquals("testValue", configWithProp.getValue("test.key", String.class));
    }
}
