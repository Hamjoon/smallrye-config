package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.PropertiesConfigSource;
import io.smallrye.config.ConfigItem;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_35_STest {

    // Simple config mapping interface used for the test
    public interface MyMapping {
        @ConfigItem(name = "value")
        String value();
    }

    @Test
    public void testWithMapping() {
        // Prepare a property source that contains a value for the mapping
        Properties props = new Properties();
        props.put("my.prefix.value", "hello");

        // Build the configuration, registering the mapping with the given prefix
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(props, "test"))
                .withMapping(MyMapping.class, "my.prefix")
                .build();

        // Retrieve the mapping instance from the built config
        MyMapping mapping = config.getConfigMapping(MyMapping.class);
        assertNotNull("Mapping instance should not be null", mapping);
        assertEquals("Mapping should resolve the prefixed property", "hello", mapping.value());
    }
}
