package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Properties;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_SBUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Prepare a SmallRyeConfig instance with a few known properties
        // -----------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "42");
        props.put("my.str", "hello");

        // PropertiesConfigSource expects a java.util.Properties instance
        Properties properties = new Properties();
        properties.putAll(props);

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(properties, "test-source"))
                .build();

        // -----------------------------------------------------------------
        // 1. Normal conversion – integer
        // -----------------------------------------------------------------
        int intValue = config.getValue("my.int", Converters.INTEGER_CONVERTER);
        assertEquals("Integer conversion failed", 42, intValue);

        // -----------------------------------------------------------------
        // 2. Normal conversion – string
        // -----------------------------------------------------------------
        String strValue = config.getValue("my.str", Converters.STRING_CONVERTER);
        assertEquals("String conversion failed", "hello", strValue);

        // -----------------------------------------------------------------
        // 3. Special handling for ConfigValue converter
        // -----------------------------------------------------------------
        ConfigValue cv = config.getValue("my.int", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull("ConfigValue should not be null", cv);
        assertEquals("ConfigValue should contain the raw string", "42", cv.getValue());

        // -----------------------------------------------------------------
        // 4. Optional conversion – the method should wrap the ConfigValue
        //    when the delegate is the ConfigValue converter, and otherwise
        //    behave like a normal optional conversion.
        // -----------------------------------------------------------------
        // a) Optional of a normal type (Integer)
        Optional<Integer> optInt = config.getOptionalValue("my.int", Integer.class);
        assertTrue("Optional<Integer> should be present", optInt.isPresent());
        assertEquals("Optional<Integer> value mismatch", Integer.valueOf(42), optInt.get());

        // b) Optional of ConfigValue (triggering the special branch)
        Optional<ConfigValue> optCv = config.getOptionalValue("my.int", ConfigValue.class);
        assertTrue("Optional<ConfigValue> should be present", optCv.isPresent());
        assertEquals("Optional<ConfigValue> raw value mismatch", "42", optCv.get().getValue());
    }
}
