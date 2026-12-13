package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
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
        Integer intValue = config.getValue("my.int", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        // Verify boolean conversion
        Boolean boolValue = config.getValue("my.bool", Boolean.class);
        assertEquals(Boolean.TRUE, boolValue);

        // Verify string conversion (identity conversion)
        String strValue = config.getValue("my.string", String.class);
        assertEquals("hello", strValue);
    }
}
