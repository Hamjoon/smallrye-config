package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_32_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
    }

    @ConfigMapping(prefix = "my")
    public interface UnregisteredConfig {
        String name();
    }

    @Test
    public void testGetConfigMapping() {
        // -----------------------------------------------------------------
        // Build a SmallRyeConfig with a simple MapConfigSource and register
        // the MyConfig mapping.
        // -----------------------------------------------------------------
        Map<String, String> values = new HashMap<>();
        values.put("my.name", "TestValue");

        ConfigSource source = new io.smallrye.config.MapConfigSource("test-source", values);
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .addConfigMapping(MyConfig.class) // registers the mapping with prefix "my"
                .build();

        // -----------------------------------------------------------------
        // 1. Successful lookup using explicit prefix
        // -----------------------------------------------------------------
        MyConfig explicit = config.getConfigMapping(MyConfig.class, "my");
        assertNotNull("Mapping should not be null", explicit);
        assertEquals("TestValue", explicit.name());

        // -----------------------------------------------------------------
        // 2. Successful lookup using null prefix (delegates to default prefix)
        // -----------------------------------------------------------------
        MyConfig implicit = config.getConfigMapping(MyConfig.class, null);
        assertNotNull("Mapping with null prefix should not be null", implicit);
        assertEquals("TestValue", implicit.name());

        // -----------------------------------------------------------------
        // 3. Prefix not registered – expect ConfigMessages.msg.mappingPrefixNotFound
        // -----------------------------------------------------------------
        try {
            config.getConfigMapping(MyConfig.class, "unknown");
            fail("Expected an exception for an unknown prefix");
        } catch (RuntimeException e) {
            String expected = ConfigMessages.msg.mappingPrefixNotFound(MyConfig.class.getName(), "unknown").getMessage();
            assertEquals(expected, e.getMessage());
        }

        // -----------------------------------------------------------------
        // 4. Mapping type not registered – expect ConfigMessages.msg.mappingNotFound
        // -----------------------------------------------------------------
        try {
            config.getConfigMapping(UnregisteredConfig.class, "my");
            fail("Expected an exception for an unregistered mapping type");
        } catch (RuntimeException e) {
            String expected = ConfigMessages.msg.mappingNotFound(UnregisteredConfig.class.getName()).getMessage();
            assertEquals(expected, e.getMessage());
        }
    }
}
