package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.PropertiesConfigSource;
import java.util.Properties;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_SUTest {

    @Test
    public void testGetValue() {
        // Prepare a simple in‑memory properties source
        Properties props = new Properties();
        props.setProperty("my.int", "42");
        props.setProperty("my.bool", "true");
        props.setProperty("my.string", "hello");

        // Build the SmallRyeConfig with that source only
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(props, "test"))
                .build();

        // Verify integer conversion
        Integer intValue = config.getValue("my.int", Converters.newIntegerConverter());
        assertEquals(Integer.valueOf(42), intValue);

        // Verify boolean conversion
        Boolean boolValue = config.getValue("my.bool", Converters.newBooleanConverter());
        assertEquals(Boolean.TRUE, boolValue);

        // Verify string conversion (identity converter)
        String strValue = config.getValue("my.string", Converters.identityConverter());
        assertEquals("hello", strValue);
    }
}
