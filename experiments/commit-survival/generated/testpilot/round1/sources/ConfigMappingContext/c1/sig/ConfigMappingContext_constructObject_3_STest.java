package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.source.map.MapConfigSource;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingContext_constructObject_3_STest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int count();
    }

    @Test
    public void testConstructObject() {
        // Prepare a simple configuration source
        Map<String, String> values = new HashMap<>();
        values.put("my.name", "TestName");
        values.put("my.count", "42");
        MapConfigSource source = new MapConfigSource(values, "test-source");

        // Build the MicroProfile Config implementation (SmallRye)
        Config config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Build the ConfigMappingContext using the created Config
        ConfigMappingContext context = ConfigMappingContext.builder()
                .withConfig(config)
                .build();

        // Use the method under test: constructObject for the prefix "my"
        ConfigMappingContext.ObjectCreator<MyConfig> creator = context.constructObject("my");

        // Create the mapped object and verify its values
        MyConfig mapped = creator.create(MyConfig.class);
        assertNotNull("Mapped object must not be null", mapped);
        assertEquals("TestName", mapped.name());
        assertEquals(42, mapped.count());
    }
}
