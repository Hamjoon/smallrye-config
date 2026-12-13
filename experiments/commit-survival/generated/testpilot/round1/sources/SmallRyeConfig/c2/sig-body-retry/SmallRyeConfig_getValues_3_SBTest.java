package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_3_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a config source containing both a comma‑separated value and indexed values
        Map<String, String> props = new HashMap<>();
        props.put("my.list", "a,b,c");
        props.put("my.indexed[0]", "x");
        props.put("my.indexed[1]", "y");

        ConfigSource source = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build the SmallRyeConfig instance with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // 1. Verify that a comma‑separated property is split into a collection
        List<String> list = config.getValues("my.list", Converters.STRING_CONVERTER,
                (IntFunction<List<String>>) ArrayList::new);
        assertEquals("Expected three elements from the comma‑separated value", 3, list.size());
        assertEquals("a", list.get(0));
        assertEquals("b", list.get(1));
        assertEquals("c", list.get(2));

        // 2. Verify that when the property itself is missing, indexed properties are collected
        List<String> indexed = config.getValues("my.indexed", Converters.STRING_CONVERTER,
                (IntFunction<List<String>>) ArrayList::new);
        assertEquals("Expected two elements from the indexed values", 2, indexed.size());
        assertEquals("x", indexed.get(0));
        assertEquals("y", indexed.get(1));
    }
}
