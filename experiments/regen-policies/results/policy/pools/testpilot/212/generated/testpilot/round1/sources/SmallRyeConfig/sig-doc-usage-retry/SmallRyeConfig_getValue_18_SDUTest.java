package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.Assert.*;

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
                    public String getName() {
                        return "TestSource";
                    }

                    @Override
                    public Map<String, String> getProperties() {
                        // Provide the full map of properties for the source
                        return Map.of(
                                "my.int", "42",
                                "my.bool", "true"
                        );
                    }

                    @Override
                    public String getValue(String propertyName) {
                        // Delegate to the map returned by getProperties()
                        return getProperties().get(propertyName);
                    }

                    @Override
                    public Set<String> getPropertyNames() {
                        // This method is not part of the MP ConfigSource API,
                        // but SmallRye's internal handling may call it via default methods.
                        // Returning the key set of the map satisfies any such usage.
                        return getProperties().keySet();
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
