package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * Tests for {@link SmallRyeConfig#getValue(String, Class)}.
 */
public class SmallRyeConfig_getValue_14_SBTest {

    @Test
    public void testGetValue() {
        // Prepare a simple ConfigSource backed by a Map
        final Map<String, String> data = new HashMap<>();
        data.put("app.name", "SmallRye");
        data.put("app.port", "8080");
        data.put("app.enabled", "true");

        ConfigSource mapSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(data);
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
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
                return Collections.unmodifiableSet(data.keySet());
            }
        };

        // Build the SmallRyeConfig with the custom source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // 1. Retrieve a String value
        String name = config.getValue("app.name", String.class);
        assertEquals("SmallRye", name);

        // 2. Retrieve an Integer value (conversion from String)
        Integer port = config.getValue("app.port", Integer.class);
        assertEquals(Integer.valueOf(8080), port);

        // 3. Retrieve a Boolean value (conversion from String)
        Boolean enabled = config.getValue("app.enabled", Boolean.class);
        assertTrue(enabled);

        // 4. Verify that a missing property throws NoSuchElementException
        try {
            config.getValue("app.missing", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }

        // 5. Verify that a conversion failure (e.g., non‑numeric to Integer) throws
        //    IllegalArgumentException wrapped in ConfigException (SmallRye specific)
        data.put("app.badint", "not-an-int");
        try {
            config.getValue("app.badint", Integer.class);
            fail("Expected IllegalArgumentException for bad integer conversion");
        } catch (Exception e) {
            // SmallRye wraps conversion errors in ConfigException, which extends RuntimeException.
            // The exact type may vary, so we just assert that it is a RuntimeException caused by
            // an IllegalArgumentException.
            assertTrue(e instanceof RuntimeException);
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }
    }
}
