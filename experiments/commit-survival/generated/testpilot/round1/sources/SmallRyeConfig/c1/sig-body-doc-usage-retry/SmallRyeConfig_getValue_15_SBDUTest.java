package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Properties;

public class SmallRyeConfig_getValue_15_SBDUTest {

    @Test
    public void testGetValue() {
        // Prepare a simple property source
        Properties props = new Properties();
        props.setProperty("my.int", "42");
        props.setProperty("my.str", "hello");
        // The current SmallRye Config API expects a name (String) for the source, not an ordinal.
        PropertiesConfigSource source = new PropertiesConfigSource(props, "test-source");

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Normal conversion: String -> Integer
        Integer intValue = config.getValue("my.int", Converters.INTEGER_CONVERTER);
        assertNotNull(intValue);
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Normal conversion: String -> String (identity)
        String strValue = config.getValue("my.str", Converters.STRING_CONVERTER);
        assertNotNull(strValue);
        assertEquals("hello", strValue);

        // 3. Using the special CONFIG_VALUE_CONVERTER should return a ConfigValue
        ConfigValue configValue = config.getValue("my.int", Converters.CONFIG_VALUE_CONVERTER);
        assertNotNull(configValue);
        assertEquals("my.int", configValue.getName());
        assertEquals("42", configValue.getValue());

        // The ConfigValue returned by getValue should be the same as the one obtained via getConfigValue
        ConfigValue direct = config.getConfigValue("my.int");
        assertSame(direct, configValue);
    }
}
