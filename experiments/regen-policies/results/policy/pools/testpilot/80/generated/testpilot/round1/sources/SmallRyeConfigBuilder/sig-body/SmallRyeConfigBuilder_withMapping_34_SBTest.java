package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.source.map.MapConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_34_SBTest {

    @ConfigMapping(prefix = "my")
    public static interface MyMapping {
        String name();
    }

    @Test
    public void testWithMapping() {
        // Prepare a simple map‑based config source with a property that matches the mapping prefix
        Map<String, String> values = new HashMap<>();
        values.put("my.name", "test-value");

        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource(values, "test-source"))
                .withMapping(MyMapping.class); // the method under test

        SmallRyeConfig config = builder.build();

        // Retrieve the mapping instance from the built config
        MyMapping mapping = config.getConfigMapping(MyMapping.class);
        assertNotNull("Mapping instance should not be null", mapping);
        assertEquals("The mapped property should be resolved correctly",
                "test-value", mapping.name());
    }
}
