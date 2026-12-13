package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_33_SBTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String value();
    }

    @Test
    public void testGetConfigMapping() {
        // a simple ConfigSource that provides the property my.value=hello
        ConfigSource testSource = new ConfigSource() {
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

            // New method required by the current ConfigSource API
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // build a SmallRyeConfig that knows about the mapping and the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .withMapping(MyConfig.class) // registers the mapping
                .build();

        // ----- successful lookup with the correct prefix -----
        MyConfig mapping = config.getConfigMapping(MyConfig.class, "my");
        assertNotNull("Mapping should not be null", mapping);
        assertEquals("hello", mapping.value());

        // ----- lookup with an unknown prefix should fail -----
        try {
            config.getConfigMapping(MyConfig.class, "unknown");
            fail("Expected an exception for an unknown mapping prefix");
        } catch (RuntimeException e) {
            // The exact exception type is ConfigException, but we only need to verify that
            // the message mentions the missing prefix.
            assertTrue(e.getMessage().contains("mappingPrefixNotFound"));
        }
    }
}
