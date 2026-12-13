package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.source.PropertiesConfigSource;
import org.junit.Test;

import java.util.Properties;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_32_SBTest {

    // Simple config mapping interface – no annotations are required because the prefix is supplied
    // via SmallRyeConfigBuilder#withMapping.
    public interface MyConfig {
        String name();
    }

    @Test
    public void testWithMapping() {
        // Prepare a property source with the expected property.
        Properties props = new Properties();
        props.setProperty("my.name", "hello");

        // Build the configuration, registering the mapping and the property source.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withMapping(MyConfig.class, "my")                     // <-- method under test
                .withSources(new PropertiesConfigSource(props, "test", 100));

        SmallRyeConfig config = builder.build();

        // Retrieve the mapping and verify that it reflects the supplied property.
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("The config mapping should be present", mapping);
        assertEquals("The mapped value should be read from the supplied property source",
                "hello", mapping.name());
    }
}
