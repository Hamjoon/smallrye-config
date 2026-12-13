package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.MapConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests that {@code SmallRyeConfigBuilder#withMapping(Class<?>, String)} correctly registers a
 * configuration mapping and that the resulting {@link SmallRyeConfig} can resolve values for it.
 */
public class SmallRyeConfigBuilder_withMapping_32_STest {

    // Simple configuration mapping interface – no annotations required because the prefix is supplied
    // via {@code withMapping}.
    public interface MyConfig {
        String name();
    }

    @Test
    public void testWithMapping() {
        // Prepare a minimal configuration source containing the property that the mapping expects.
        Map<String, String> props = Collections.singletonMap("my.name", "John");
        // MapConfigSource is a built‑in ConfigSource implementation that can be created directly from a Map.
        MapConfigSource source = new MapConfigSource(props, "test-source");

        // Build the configuration, registering the mapping with the prefix "my".
        SmallRyeConfig config = (SmallRyeConfig) new SmallRyeConfigBuilder()
                .withMapping(MyConfig.class, "my")
                .withSources(source)
                .build();

        // Retrieve the mapping instance and verify that the property value is correctly bound.
        MyConfig myConfig = config.getConfigMapping(MyConfig.class);
        assertEquals("John", myConfig.name());
    }
}
