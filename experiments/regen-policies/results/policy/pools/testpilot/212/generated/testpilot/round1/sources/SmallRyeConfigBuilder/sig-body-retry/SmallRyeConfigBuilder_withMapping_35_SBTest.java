package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_35_SBTest {

    // Simple mapping interface – no annotations required because the prefix is supplied via withMapping(...)
    public interface MyConfig {
        String name();
    }

    @Test
    public void testWithMapping() {
        // 1. Create a ConfigSource that provides a single property "my.name"
        ConfigSource source = new ConfigSource() {
            private final Map<String, String> props = Collections.singletonMap("my.name", "hello");

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // any ordinal > 0 works; 100 is a typical default
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // 2. Build the configuration, registering the source and the mapping
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                .withMapping(MyConfig.class, "my"); // the method under test

        SmallRyeConfig config = builder.build();

        // 3. Retrieve the mapping and verify it works
        MyConfig mapping = config.getConfigMapping(MyConfig.class);
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("hello", mapping.name());
    }
}
