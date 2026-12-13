package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Properties;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_14_SUTest {

    @Test
    public void testGetValue() {
        // Prepare an in‑memory config source with a few properties
        Map<String, String> data = new HashMap<>();
        data.put("app.port", "8080");
        data.put("app.enabled", "true");
        data.put("app.name", "SmallRye");

        // Convert the Map to java.util.Properties because PropertiesConfigSource expects a Properties instance
        Properties props = new Properties();
        props.putAll(data);

        // Build the SmallRyeConfig using the in‑memory source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(new PropertiesConfigSource(props, "test-source"))
                .build();

        // 1. Verify integer conversion
        Integer port = config.getValue("app.port", Integer.class);
        assertEquals(Integer.valueOf(8080), port);

        // 2. Verify boolean conversion
        Boolean enabled = config.getValue("app.enabled", Boolean.class);
        assertTrue(enabled);

        // 3. Verify string (no conversion needed)
        String name = config.getValue("app.name", String.class);
        assertEquals("SmallRye", name);

        // 4. Verify that a missing property results in NoSuchElementException
        try {
            config.getValue("app.missing", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
