package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSource;
import org.junit.Test;

import java.time.Duration;
import java.util.NoSuchElementException;
import java.util.Properties;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValue_15_SUTest {

    @Test
    public void testGetValue() {
        // Prepare a set of properties covering several built‑in converters
        Properties props = new Properties();
        props.setProperty("app.name", "TestApp");
        props.setProperty("app.port", "8080");
        props.setProperty("app.enabled", "true");
        props.setProperty("app.rate", "3.14");
        props.setProperty("app.timeout", "PT5S"); // ISO‑8601 duration

        // Build a SmallRyeConfig instance that only sees the above source.
        // The PropertiesConfigSource constructor expects a name (String) as the second argument,
        // not an ordinal. The ordinal can be set later if needed, but for this test the default
        // is sufficient.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new PropertiesConfigSource(props, "test-source"))
                .build();

        // 1. Simple String conversion
        String name = config.getValue("app.name", String.class);
        assertEquals("TestApp", name);

        // 2. Primitive int conversion
        int port = config.getValue("app.port", int.class);
        assertEquals(8080, port);

        // 3. Primitive boolean conversion
        boolean enabled = config.getValue("app.enabled", boolean.class);
        assertTrue(enabled);

        // 4. Primitive double conversion
        double rate = config.getValue("app.rate", double.class);
        assertEquals(3.14, rate, 0.0001);

        // 5. JDK type conversion (java.time.Duration)
        Duration timeout = config.getValue("app.timeout", Duration.class);
        assertEquals(Duration.ofSeconds(5), timeout);

        // 6. Missing property should result in NoSuchElementException
        try {
            config.getValue("app.missing", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected path
        }
    }
}
