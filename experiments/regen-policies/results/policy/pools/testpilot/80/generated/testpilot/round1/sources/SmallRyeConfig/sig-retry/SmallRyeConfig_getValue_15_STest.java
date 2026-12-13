package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_STest {

    @Test
    public void testGetValue() {
        // Prepare a simple ConfigSource backed by a Map
        final Map<String, String> props = new HashMap<>();
        props.put("my.string", "hello");
        props.put("my.int", "42");
        props.put("my.bool", "true");

        ConfigSource mapSource = new ConfigSource() {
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
                return "test-map-source";
            }

            @Override
            public int getOrdinal() {
                // High ordinal to make sure it wins over defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(props.keySet());
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)   // use the current builder API
                .build();

        // Verify String conversion
        String stringValue = config.getValue("my.string", String.class);
        assertEquals("hello", stringValue);

        // Verify Integer conversion
        Integer intValue = config.getValue("my.int", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        // Verify Boolean conversion
        Boolean boolValue = config.getValue("my.bool", Boolean.class);
        assertTrue(boolValue);

        // Verify that a missing property throws NoSuchElementException
        try {
            config.getValue("missing.key", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
