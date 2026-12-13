package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_14_SUTest {

    @Test
    public void testGetValue() {
        // Prepare an in‑memory config source
        final Map<String, String> data = new HashMap<>();
        data.put("app.name", "SmallRye");
        data.put("app.port", "8080");
        data.put("app.enabled", "true");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return data.keySet();
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "TestSource";
            }
        };

        // Build the SmallRyeConfig instance with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Verify conversion to String
        assertEquals("SmallRye", config.getValue("app.name", String.class));

        // Verify conversion to Integer
        assertEquals(Integer.valueOf(8080), config.getValue("app.port", Integer.class));

        // Verify conversion to Boolean
        assertEquals(Boolean.TRUE, config.getValue("app.enabled", Boolean.class));

        // Verify that a missing property results in NoSuchElementException
        try {
            config.getValue("app.missing", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
