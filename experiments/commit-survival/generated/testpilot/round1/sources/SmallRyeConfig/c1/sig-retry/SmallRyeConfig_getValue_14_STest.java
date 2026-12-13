package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Map;
import java.util.NoSuchElementException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

/**
 * Tests for {@link SmallRyeConfig#getValue(String, Class)}.
 */
public class SmallRyeConfig_getValue_14_STest {

    @Test
    public void testGetValue() {
        // Build a SmallRyeConfig with a simple in‑memory ConfigSource
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        return Map.of(
                                "my.string", "hello",
                                "my.int", "42",
                                "my.bool", "true"
                        );
                    }

                    @Override
                    public String getValue(String name) {
                        return getProperties().get(name);
                    }

                    @Override
                    public String getName() {
                        return "test-source";
                    }

                    @Override
                    public int getOrdinal() {
                        return 100;
                    }
                })
                .build();

        // Verify conversion to String
        assertEquals("hello", config.getValue("my.string", String.class));

        // Verify conversion to Integer (uses built‑in converter)
        assertEquals(Integer.valueOf(42), config.getValue("my.int", Integer.class));

        // Verify conversion to Boolean (uses built‑in converter)
        assertEquals(Boolean.TRUE, config.getValue("my.bool", Boolean.class));

        // Verify that a missing property results in NoSuchElementException
        try {
            config.getValue("missing.property", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
