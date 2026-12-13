package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_31_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyMapping {
        String prop();
    }

    @Test
    public void testWithMapping() {
        // Prepare a simple config source containing the property expected by the mapping
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "hello");

        // Build the configuration, registering the mapping class
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSourceProvider(Collections.singletonMap("my.prop", "hello")))
                .withMapping(MyMapping.class)
                .build();

        // Retrieve the generated mapping implementation
        MyMapping mapping = config.getConfigMapping(MyMapping.class);
        assertNotNull("Mapping instance should not be null", mapping);
        assertEquals("The value from the config source should be injected into the mapping", "hello", mapping.prop());
    }
}
