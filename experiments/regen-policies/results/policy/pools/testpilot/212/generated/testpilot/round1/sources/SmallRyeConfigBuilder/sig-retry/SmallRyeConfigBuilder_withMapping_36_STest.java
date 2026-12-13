package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link SmallRyeConfigBuilder#withMapping(ConfigClass)}.
 */
public class SmallRyeConfigBuilder_withMapping_36_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String value();
    }

    @Test
    public void testWithMapping() {
        // Build a ConfigClass instance for the mapping interface
        ConfigClass configClass = ConfigMappings.getConfigClass(MyConfig.class);

        // Simple in‑memory ConfigSource that provides the property my.value=hello
        Map<String, String> props = new HashMap<>();
        props.put("my.value", "hello");
        ConfigSource source = new ConfigSource() {
            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public Map<String, String> getProperties() {
                return props;
            }
        };

        // Build the configuration, registering the mapping
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withMapping(configClass)
                .withSources(source)
                .build();

        // Retrieve the mapping and verify the value is correctly injected
        MyConfig myConfig = config.getConfigMapping(MyConfig.class);
        assertEquals("hello", myConfig.value());
    }
}
