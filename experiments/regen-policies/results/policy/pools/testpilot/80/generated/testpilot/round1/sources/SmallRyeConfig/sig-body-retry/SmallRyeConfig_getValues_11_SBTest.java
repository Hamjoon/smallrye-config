package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfig_getValues_11_SBTest {

    @Test
    public void testGetValues() {
        // Prepare a simple ConfigSource that contains map‑of‑collections entries
        Map<String, String> raw = new HashMap<>();
        raw.put("my.map.foo[0]", "10");
        raw.put("my.map.foo[1]", "20");
        raw.put("my.map.bar[0]", "30");
        raw.put("my.map.bar[1]", "40");
        raw.put("my.map.bar[2]", "50");

        ConfigSource testSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return raw;
            }

            @Override
            public String getValue(String propertyName) {
                return raw.get(propertyName);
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
            public java.util.Set<String> getPropertyNames() {
                return raw.keySet();
            }
        };

        // Build the SmallRyeConfig with the test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)
                .build();

        // Use a LinkedList factory to verify that the supplied factory is honoured
        IntFunction<LinkedList<Integer>> factory = size -> new LinkedList<>();

        Map<String, LinkedList<Integer>> result = config.getValues(
                "my.map",
                String.class,
                Integer.class,
                factory);

        // Verify the map contains the expected keys
        assertEquals(2, result.size());
        assertTrue(result.containsKey("foo"));
        assertTrue(result.containsKey("bar"));

        // Verify the collections are LinkedLists and contain the correct values
        LinkedList<Integer> fooValues = result.get("foo");
        LinkedList<Integer> barValues = result.get("bar");

        assertTrue(fooValues instanceof LinkedList);
        assertTrue(barValues instanceof LinkedList);

        assertEquals(List.of(10, 20), fooValues);
        assertEquals(List.of(30, 40, 50), barValues);
    }
}
