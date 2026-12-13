package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.util.NoSuchElementException;

public class SmallRyeConfig_getValue_16_SDTest {

    @Test
    public void testGetValue() {
        // Build a SmallRyeConfig with a simple in‑memory ConfigSource
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new ConfigSource() {
                    @Override
                    public Map<String, String> getProperties() {
                        Map<String, String> map = new HashMap<>();
                        map.put("my.int", "42");
                        map.put("my.bool", "true");
                        return map;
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

        // Integer conversion
        Integer intVal = config.getValue("my.int", Converters.INTEGER);
        assertEquals(Integer.valueOf(42), intVal);

        // Boolean conversion
        Boolean boolVal = config.getValue("my.bool", Converters.BOOLEAN);
        assertTrue(boolVal);

        // Missing property should raise NoSuchElementException
        try {
            config.getValue("missing.prop", Converters.STRING);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException expected) {
            // expected exception
        }
    }
}
