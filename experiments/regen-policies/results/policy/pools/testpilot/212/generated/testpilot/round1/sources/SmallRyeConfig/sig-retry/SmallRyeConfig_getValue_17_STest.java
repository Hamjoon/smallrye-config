package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_17_STest {

    @Test
    public void testGetValue() {
        // Prepare a simple ConfigSource backed by a Map
        final Map<String, String> props = Map.of(
                "app.name", "TestApp",
                "app.port", "8080",
                "app.enabled", "true"
        );

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(props);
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
                // High enough to win over default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Retrieve a String value
        String name = config.getValue("app.name", String.class);
        assertEquals("TestApp", name);

        // 2. Retrieve an Integer value (conversion from String)
        Integer port = config.getValue("app.port", Integer.class);
        assertEquals(Integer.valueOf(8080), port);

        // 3. Retrieve a Boolean value (conversion from String)
        Boolean enabled = config.getValue("app.enabled", Boolean.class);
        assertTrue(enabled);

        // 4. Verify that a missing property results in NoSuchElementException
        try {
            config.getValue("app.missing", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected path
        }
    }
}
