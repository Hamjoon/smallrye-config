package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;
import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValues_26_SBTest {

    // Simple ConfigSource backed by a Map
    private static class MapConfigSource implements ConfigSource {
        private final String name;
        private final Map<String, String> properties;
        private final int ordinal;

        MapConfigSource(String name, Map<String, String> properties, int ordinal) {
            this.name = name;
            this.properties = new HashMap<>(properties);
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public String getValue(String key) {
            return properties.get(key);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    @Test
    public void testGetOptionalValues() {
        // ---------- Scenario 1: indexed properties have higher ordinal than comma‑separated ----------
        Map<String, String> indexedProps = new HashMap<>();
        indexedProps.put("my.prop[0]", "a");
        indexedProps.put("my.prop[1]", "b");

        Map<String, String> commaPropsLow = new HashMap<>();
        commaPropsLow.put("my.prop", "c,d");

        SmallRyeConfig configIndexedWins = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("indexed-high", indexedProps, 200))
                .withSources(new MapConfigSource("comma-low", commaPropsLow, 100))
                .build();

        Optional<List<String>> optList1 = configIndexedWins.getOptionalValues(
                "my.prop",
                Converters.STRING_CONVERTER,
                (IntFunction<List<String>>) ArrayList::new);

        assertTrue("Indexed values should be present", optList1.isPresent());
        List<String> list1 = optList1.get();
        assertEquals("Expected two indexed values", 2, list1.size());
        assertEquals("a", list1.get(0));
        assertEquals("b", list1.get(1));

        // ---------- Scenario 2: comma‑separated property has higher ordinal than indexed ----------
        Map<String, String> commaPropsHigh = new HashMap<>();
        commaPropsHigh.put("my.prop", "x,y");

        SmallRyeConfig configCommaWins = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("indexed-low", indexedProps, 100))
                .withSources(new MapConfigSource("comma-high", commaPropsHigh, 300))
                .build();

        Optional<List<String>> optList2 = configCommaWins.getOptionalValues(
                "my.prop",
                Converters.STRING_CONVERTER,
                (IntFunction<List<String>>) ArrayList::new);

        assertTrue("Comma‑separated values should be present", optList2.isPresent());
        List<String> list2 = optList2.get();
        assertEquals("Expected two comma‑separated values", 2, list2.size());
        assertEquals("x", list2.get(0));
        assertEquals("y", list2.get(1));

        // ---------- Scenario 3: property not defined at all ----------
        SmallRyeConfig configEmpty = new SmallRyeConfigBuilder()
                .withSources(new MapConfigSource("empty", Collections.emptyMap(), 100))
                .build();

        Optional<List<String>> optEmpty = configEmpty.getOptionalValues(
                "non.existent",
                Converters.STRING_CONVERTER,
                (IntFunction<List<String>>) ArrayList::new);

        assertFalse("No values should be present for an undefined property", optEmpty.isPresent());
    }
}
