package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.LinkedHashMap;
import org.eclipse.microprofile.config.spi.ConfigSource;
// <-- added import
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_6_Test {

    /* -------------------------------------------------------------
     *  Helper classes used for custom converter tests
     * ------------------------------------------------------------- */
    static class CustomKey {

        private final String value;

        CustomKey(String value) {
            this.value = value;
        }
    }

    static class CustomValue {

        private final String value;

        CustomValue(String value) {
            this.value = value;
        }
    }

    static class CustomKeyNull {
        // empty placeholder – converter will return null
    }

    static class CustomValueNull {
        // empty placeholder – converter will return null
    }

    /**
     * Creates a {@link ConfigSource} from an even number of {@code String}
     * arguments interpreted as {@code key, value, key, value, …}.
     *
     * <p>The method is deliberately simple – it stores the supplied entries in a
     * {@link LinkedHashMap} to preserve insertion order (useful for tests that
     * rely on deterministic ordering) and returns a minimal {@code ConfigSource}
     * implementation that delegates to that map.</p>
     *
     * @param keyValues alternating keys and values
     * @return a {@code ConfigSource} exposing the supplied properties
     */
    private static ConfigSource config(String... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
        }
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(map);
            }

            @Override
            public String getValue(String key) {
                return map.get(key);
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                // default ordinal for test sources
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void getOptionalValuesMapOfCollections_present() {
        // GIVEN a configuration where each key maps to a comma‑separated list of values
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.1", "a,b,c", "my.map.2", "x", "my.map.3", "y,z")).build();
        // WHEN we ask for an optional map of collections
        Optional<Map<String, List<String>>> opt = config.getOptionalValues("my.map", String.class, String.class, ArrayList::new);
        // THEN the optional is present and contains the expected data
        assertTrue(opt.isPresent(), "Optional should be present when properties exist");
        Map<String, List<String>> map = opt.get();
        assertEquals(3, map.size(), "Map should contain three keys");
        List<String> values1 = map.get("1");
        assertNotNull(values1);
        assertEquals(List.of("a", "b", "c"), values1);
        List<String> values2 = map.get("2");
        assertNotNull(values2);
        assertEquals(List.of("x"), values2);
        List<String> values3 = map.get("3");
        assertNotNull(values3);
        assertEquals(List.of("y", "z"), values3);
    }

    @Test
    void getOptionalValuesMapOfCollections_absent() {
        // GIVEN an empty configuration (no matching prefix)
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // WHEN we request the optional map of collections for a non‑existent prefix
        Optional<Map<String, List<String>>> opt = config.getOptionalValues("non.existent", String.class, String.class, ArrayList::new);
        // THEN the optional should be empty
        assertFalse(opt.isPresent(), "Optional should be empty when no matching properties are found");
    }

    @Test
    void validScenario_propertyPresent_IntegerValues() {
        // GIVEN a map with integer values
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.a[0]", "1", "my.map.a[1]", "2", "my.map.b[0]", "3")).build();
        // WHEN requesting the map
        Optional<Map<String, List<Integer>>> opt = config.getOptionalValues("my.map", String.class, Integer.class, ArrayList::new);
        // THEN the map contains the expected entries
        assertTrue(opt.isPresent());
        Map<String, List<Integer>> map = opt.get();
        assertEquals(2, map.size());
        assertEquals(List.of(1, 2), map.get("a"));
        assertEquals(List.of(3), map.get("b"));
    }

    @Test
    void invalidParameters_nullName() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, String.class, String.class, ArrayList::new));
    }

    @Test
    void invalidParameters_nullKeyClass() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("my.map", null, Integer.class, ArrayList::new));
    }

    @Test
    void invalidParameters_nullValueClass() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("my.map", String.class, null, ArrayList::new));
    }

    @Test
    void invalidParameters_nullCollectionFactory() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("my.map", String.class, Integer.class, null));
    }

    @Test
    void missingConverterForKeyType() {
        // No converter registered for CustomKey
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.custom[0]", "value")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("my.map", CustomKey.class, String.class, ArrayList::new));
    }

    @Test
    void missingConverterForValueType() {
        // No converter registered for CustomValue
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.key[0]", "value")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("my.map", String.class, CustomValue.class, ArrayList::new));
    }

    @Test
    void collectionFactoryReturnsNull() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.x[0]", "1")).build();
        IntFunction<List<Integer>> nullFactory = i -> null;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("my.map", String.class, Integer.class, nullFactory));
    }

    @Test
    void validScenario_emptyMap() {
        // Property exists but no indexed entries
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.map", "someValue")).build();
        Optional<Map<String, List<Integer>>> opt = config.getOptionalValues("empty.map", String.class, Integer.class, ArrayList::new);
        assertFalse(opt.isPresent(), "Empty indexed map should result in Optional.empty()");
    }

    @Test
    void validScenario_gapsInIndexes() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("gap.map.a[0]", "1", "gap.map.a[2]", "3")).build();
        Optional<Map<String, List<Integer>>> opt = config.getOptionalValues("gap.map", String.class, Integer.class, ArrayList::new);
        assertTrue(opt.isPresent());
        Map<String, List<Integer>> map = opt.get();
        assertEquals(1, map.size());
        assertEquals(List.of(1, 3), map.get("a"));
    }

    @Test
    void validScenario_duplicateIndexValues() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dup.map.a[0]", "1", "dup.map.a[0]", "2")).build();
        Optional<Map<String, List<Integer>>> opt = config.getOptionalValues("dup.map", String.class, Integer.class, ArrayList::new);
        assertTrue(opt.isPresent());
        Map<String, List<Integer>> map = opt.get();
        assertEquals(1, map.size());
        assertEquals(List.of(2), map.get("a"));
    }

    @Test
    void invalidConversion_valueCannotBeConverted() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.value.map.x[0]", "notANumber")).build();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("bad.value.map", String.class, Integer.class, ArrayList::new));
    }

    @Test
    void invalidConversion_keyCannotBeConverted() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.key.map.alpha[0]", "value")).build();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("bad.key.map", Integer.class, String.class, ArrayList::new));
    }

    @Test
    void collectionFactoryThrowsRuntimeException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("exception.map.x[0]", "1")).build();
        IntFunction<List<Integer>> explodingFactory = i -> {
            throw new RuntimeException("factory failure");
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> config.getOptionalValues("exception.map", String.class, Integer.class, explodingFactory));
        assertEquals("factory failure", ex.getMessage());
    }

    @Test
    void collectionFactoryReturnsImmutableCollection() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("immutable.map.x[0]", "1")).build();
        IntFunction<List<Integer>> immutableFactory = i -> Collections.emptyList();
        assertThrows(UnsupportedOperationException.class, () -> config.getOptionalValues("immutable.map", String.class, Integer.class, immutableFactory));
    }

    @Test
    void validScenario_customCollectionImplementation_LinkedHashSet() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("set.map.colors[0]", "red", "set.map.colors[1]", "green", "set.map.colors[2]", "red")).build();
        Optional<Map<String, Set<String>>> opt = config.getOptionalValues("set.map", String.class, String.class, LinkedHashSet::new);
        assertTrue(opt.isPresent());
        Map<String, Set<String>> map = opt.get();
        assertEquals(1, map.size());
        Set<String> colors = map.get("colors");
        assertNotNull(colors);
        // LinkedHashSet preserves insertion order and removes duplicates
        assertEquals(List.of("red", "green"), new ArrayList<>(colors));
    }

    @Test
    void validScenario_numericKeyTypes_Long() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("numeric.key.map.10[0]", "ten", "numeric.key.map.20[0]", "twenty")).build();
        Optional<Map<Long, List<String>>> opt = config.getOptionalValues("numeric.key.map", Long.class, String.class, ArrayList::new);
        assertTrue(opt.isPresent());
        Map<Long, List<String>> map = opt.get();
        assertEquals(2, map.size());
        assertEquals(List.of("ten"), map.get(10L));
        assertEquals(List.of("twenty"), map.get(20L));
    }

    @Test
    void invalidParameters_emptyNameString() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("", String.class, Integer.class, ArrayList::new));
    }

    @Test
    void invalidConversion_keyConverterReturnsNull() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("null.key.map.x[0]", "1")).withConverter(CustomKeyNull.class, 100, s -> null).build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("null.key.map", CustomKeyNull.class, Integer.class, ArrayList::new));
    }

    @Test
    void invalidConversion_valueConverterReturnsNull() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("null.value.map.x[0]", "1")).withConverter(CustomValueNull.class, 100, s -> null).build();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("null.value.map", String.class, CustomValueNull.class, ArrayList::new));
    }

    @Test
    void invalidParameters_collectionFactoryThrowsIllegalArgumentExceptionForSpecificIndex() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.index.map.a[0]", "1", "bad.index.map.a[1]", "2")).build();
        IntFunction<List<Integer>> factory = i -> {
            if (i == 0) {
                throw new IllegalArgumentException("index 0 not allowed");
            }
            return new ArrayList<>();
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("bad.index.map", String.class, Integer.class, factory));
        assertEquals("index 0 not allowed", ex.getMessage());
    }
}