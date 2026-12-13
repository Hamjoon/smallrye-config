package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;
import java.util.Set;
import java.util.List;
import java.util.Arrays;

/**
 * Tests for {@link SmallRyeConfig#getValue(String, Converter)}.
 */
public class SmallRyeConfig_getValue_16_SDUTest {

    @Test
    public void testGetValue() {
        // Prepare an in‑memory config source
        final Map<String, String> data = new HashMap<>();
        data.put("my.int", "42");
        data.put("my.list", "a,b,c");

        ConfigSource source = new ConfigSource() {
            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return data.keySet();
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "TestInMemorySource";
            }
        };

        // Build the SmallRyeConfig instance
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Use a built‑in converter (INTEGER)
        Integer intValue = config.getValue("my.int", Converters.INTEGER);
        assertEquals(Integer.valueOf(42), intValue);

        // 2. Use a custom converter (comma‑separated list → List<String>)
        Converter<List<String>> listConverter = new Converter<List<String>>() {
            @Override
            public List<String> convert(String value) {
                return Arrays.asList(value.split(","));
            }
        };
        List<String> listValue = config.getValue("my.list", listConverter);
        assertThat(listValue, Matchers.contains("a", "b", "c"));
    }
}
