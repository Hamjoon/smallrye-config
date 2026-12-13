package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.NoSuchElementException;

public class SmallRyeConfig_getValue_18_SDUTest {

    @Test
    public void testGetValue() {
        // Build a SmallRyeConfig with a simple in‑memory ConfigSource
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public int getOrdinal() {
                        return 100;
                    }

                    @Override
                    public Set<String> getPropertyNames() {
                        return Set.of("my.int", "my.bool");
                    }

                    @Override
                    public String getValue(String propertyName) {
                        return switch (propertyName) {
                            case "my.int" -> "42";
                            case "my.bool" -> "true";
                            default -> null;
                        };
                    }

                    @Override
                    public String getName() {
                        return "TestSource";
                    }
                })
                .build();

        // 1. Verify integer conversion
        Integer intValue = config.getValue("my.int", Converters.INTEGER);
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Verify boolean conversion
        Boolean boolValue = config.getValue("my.bool", Converters.BOOLEAN);
        assertTrue(boolValue);

        // 3. Verify that a missing property results in NoSuchElementException
        try {
            config.getValue("missing.property", Converters.STRING);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
