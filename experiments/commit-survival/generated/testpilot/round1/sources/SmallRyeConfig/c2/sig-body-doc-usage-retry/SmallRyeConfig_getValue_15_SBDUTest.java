package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Properties;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_SBDUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Prepare an in‑memory config source with a few properties
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "42");
        props.put("my.bool", "true");

        // Convert the Map to java.util.Properties because the current
        // PropertiesConfigSource constructor expects a Properties instance.
        Properties properties = new Properties();
        properties.putAll(props);

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(properties, 100))
                .build();

        // -----------------------------------------------------------------
        // 1. Simple type conversion (Integer, Boolean)
        // -----------------------------------------------------------------
        int intValue = config.getValue("my.int", Integer.class);
        assertEquals(42, intValue);

        boolean boolValue = config.getValue("my.bool", Boolean.class);
        assertTrue(boolValue);

        // -----------------------------------------------------------------
        // 2. Direct ConfigValue conversion
        // -----------------------------------------------------------------
        ConfigValue cv = config.getValue("my.int", ConfigValue.class);
        assertNotNull(cv);
        assertEquals("42", cv.getValue());

        // -----------------------------------------------------------------
        // 3. Optional conversion for a regular type
        // -----------------------------------------------------------------
        Optional<Integer> optInt = config.getOptionalValue("my.int", Integer.class);
        assertTrue(optInt.isPresent());
        assertEquals(Integer.valueOf(42), optInt.get());

        // -----------------------------------------------------------------
        // 4. Optional conversion when the delegate is ConfigValue
        // -----------------------------------------------------------------
        Optional<ConfigValue> optCv = config.getOptionalValue("my.int", ConfigValue.class);
        assertTrue(optCv.isPresent());
        assertEquals("42", optCv.get().getValue());

        // -----------------------------------------------------------------
        // 5. Missing property should throw NoSuchElementException
        // -----------------------------------------------------------------
        try {
            config.getValue("missing.prop", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected
        }
    }
}
