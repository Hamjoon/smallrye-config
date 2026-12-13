package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.PropertiesConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.NoSuchElementException;
import java.util.Properties;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_SDUTest {

    @Test
    public void testGetValue() {
        // Prepare a simple in‑memory config source
        Properties props = new Properties();
        props.setProperty("my.int", "42");
        props.setProperty("my.bool", "true");
        PropertiesConfigSource source = new PropertiesConfigSource(props, 100);

        // Build the SmallRyeConfig instance using the source above
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Verify integer conversion
        Integer intValue = config.getValue("my.int", Converters.newInteger());
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Verify boolean conversion
        Boolean boolValue = config.getValue("my.bool", Converters.newBoolean());
        assertTrue(boolValue);

        // 3. Verify that a missing property triggers NoSuchElementException
        try {
            config.getValue("missing.property", Converters.newString());
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected path – test passes
        }
    }
}
