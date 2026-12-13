package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.sources.MapConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

public class SmallRyeConfigBuilder_withMapping_35_SBUTest {

    @ConfigMapping(prefix = "unused") // the prefix will be overridden by withMapping
    public interface MyMapping {
        String hello();
    }

    @Test
    public void testWithMapping() {
        // Prepare a simple property source with the expected key/value
        Map<String, String> props = new HashMap<>();
        props.put("my.prefix.hello", "world");

        // Build the config, registering the mapping with an explicit prefix
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withMapping(MyMapping.class, "my.prefix")
                .withSources(new MapConfigSource("test", props, 100))
                .build();

        // Retrieve the mapping instance and verify the value is correctly bound
        MyMapping mapping = config.getConfigMapping(MyMapping.class);
        assertNotNull("Mapping instance should not be null", mapping);
        assertEquals("world", mapping.hello());

        // Also verify that the raw config value is present (sanity check)
        assertEquals("world", config.getValue("my.prefix.hello", String.class));
    }
}
