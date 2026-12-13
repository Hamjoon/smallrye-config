package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource; // corrected import
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.NoSuchElementException;

public class SmallRyeConfig_getValue_15_SBTest {

    @Test
    public void testGetValue() {
        // Prepare a simple in‑memory config source
        Map<String, String> props = new HashMap<>();
        props.put("app.name", "SmallRye");
        props.put("app.port", "8080");
        props.put("app.enabled", "true");

        ConfigSource source = new ConfigSource() {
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
                // default ordinal
                return 100;
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Verify that String values are returned correctly
        String name = config.getValue("app.name", String.class);
        assertEquals("SmallRye", name);

        // 2. Verify that Integer conversion works
        Integer port = config.getValue("app.port", Integer.class);
        assertEquals(Integer.valueOf(8080), port);

        // 3. Verify that Boolean conversion works
        Boolean enabled = config.getValue("app.enabled", Boolean.class);
        assertTrue(enabled);

        // 4. Verify that requesting a missing property throws NoSuchElementException
        try {
            config.getValue("app.missing", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }

        // 5. Verify that a conversion failure (e.g., non‑numeric to Integer) also throws
        props.put("app.badint", "not-a-number");
        try {
            config.getValue("app.badint", Integer.class);
            fail("Expected IllegalArgumentException for bad integer conversion");
        } catch (IllegalArgumentException | NoSuchElementException e) {
            // SmallRyeConfig wraps conversion errors in IllegalArgumentException
            // Accept either as the implementation detail may vary
        }
    }
}
