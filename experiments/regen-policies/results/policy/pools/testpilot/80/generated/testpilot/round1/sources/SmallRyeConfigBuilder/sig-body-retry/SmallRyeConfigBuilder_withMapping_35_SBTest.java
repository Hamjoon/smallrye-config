package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_35_SBTest {

    @ConfigMapping(prefix = "my")
    public interface MyMapping {
        String value();
    }

    @Test
    public void testWithMapping() {
        // Create a simple ConfigSource that provides the property "my.value=hello"
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.value", "hello");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // Required for newer MicroProfile Config versions
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the configuration, registering the mapping with an explicit prefix
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .withMapping(MyMapping.class, "my")
                .build();

        // Retrieve the mapping and verify that the value is correctly bound
        MyMapping mapping = config.getConfigMapping(MyMapping.class);
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("hello", mapping.value());
    }
}
