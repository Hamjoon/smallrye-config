package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigItem;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfigBuilder#withMapping(Class, String)}.
 */
public class SmallRyeConfigBuilder_withMapping_35_STest {

    // Simple mapping interface used in the test
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        @ConfigItem(name = "value")
        String value();
    }

    @Test
    public void testWithMapping() {
        // Prepare a config source that provides the property "my.value=hello"
        Map<String, String> props = new HashMap<>();
        props.put("my.value", "hello");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String name) {
                return props.get(name);
            }

            @Override
            public String getName() {
                return "testSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // Build the configuration with the mapping
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .withMapping(MyConfig.class, "my")
                .build();

        // Retrieve the mapping implementation
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("hello", mapping.value());
    }
}
