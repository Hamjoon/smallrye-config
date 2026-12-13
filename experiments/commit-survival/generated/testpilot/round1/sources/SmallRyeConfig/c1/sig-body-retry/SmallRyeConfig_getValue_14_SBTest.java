package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;   // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SmallRyeConfig#getValue(String, Class)}.
 */
public class SmallRyeConfig_getValue_14_SBTest {

    @Test
    public void testGetValue() {
        // Prepare a simple in‑memory config source
        final Map<String, String> data = new HashMap<>();
        data.put("my.string", "hello");
        data.put("my.int", "42");
        data.put("my.bool", "true");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public String getValue(String key) {
                return data.get(key);
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(data);
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Verify conversion to String
        String stringValue = config.getValue("my.string", String.class);
        assertEquals("hello", stringValue);

        // Verify conversion to Integer
        Integer intValue = config.getValue("my.int", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        // Verify conversion to Boolean
        Boolean boolValue = config.getValue("my.bool", Boolean.class);
        assertTrue(boolValue);

        // Verify that a missing property results in NoSuchElementException
        try {
            config.getValue("missing.key", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
