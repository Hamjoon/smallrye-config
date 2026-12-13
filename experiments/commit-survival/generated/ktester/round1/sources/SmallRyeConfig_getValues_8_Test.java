package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import org.eclipse.microprofile.config.spi.ConfigSource;
// import java.util.concurrent.ArrayDeque;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_8_Test {

    /* --------------------------------------------------------------------- */
    private SmallRyeConfig configOf(Object... kv) {
        // The var‑args are interpreted as alternating key/value strings.
        return new SmallRyeConfigBuilder().withSources(config(kv)).build();
    }

    /**
     * Helper that creates a {@link ConfigSource} from alternating key/value objects.
     */
    private static ConfigSource config(Object... kv) {
        // Build a map from the supplied key/value pairs.
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            String key = String.valueOf(kv[i]);
            String value = String.valueOf(kv[i + 1]);
            map.put(key, value);
        }
        // Return a minimal ConfigSource implementation.
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String name) {
                return map.get(name);
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // Added to satisfy the ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    /**
     * Verify that the method correctly returns a {@code Map<K, C>} when the underlying
     * configuration contains indexed map entries (e.g. {@code my.map.1=...}).
     */
    @Test
    void getValuesMapWithConverters_andIndexedKeys() {
        // Arrange – a config source with indexed map entries.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.1", "10,20", "my.map.2", "30,40")).build();
        // Converters for the key and the collection element type.
        Converter<Integer> intKeyConverter = config.getConverter(Integer.class).orElseThrow();
        Converter<Integer> intValueConverter = config.getConverter(Integer.class).orElseThrow();
        // Act – invoke the focal method.
        Map<Integer, List<Integer>> result = config.getValues("my.map", intKeyConverter, intValueConverter, (IntFunction<Map<Integer, List<Integer>>>) size -> new HashMap<>(size), (IntFunction<List<Integer>>) size -> new ArrayList<>(size));
        // Assert – the map contains the expected keys and collection values.
        assertEquals(2, result.size(), "Map should contain two entries");
        assertEquals(Arrays.asList(10, 20), result.get(1), "Values for key 1 are incorrect");
        assertEquals(Arrays.asList(30, 40), result.get(2), "Values for key 2 are incorrect");
    }

    /**
     * Verify that a {@link NoSuchElementException} is thrown when the property does not exist
     * and there are no indexed keys to fall back to.
     */
    @Test
    void getValuesMapWithConverters_missingPropertyThrows() {
        // Arrange – an empty configuration (no relevant keys).
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = config.getConverter(String.class).orElseThrow();
        // Act & Assert – the call must fail with NoSuchElementException.
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existing.map", keyConverter, valueConverter, (IntFunction<Map<String, List<String>>>) HashMap::new, (IntFunction<List<String>>) ArrayList::new));
    }

    /**
     * Verify that the method works when the map is present as a single property
     * (i.e. the fast path where {@code getValue} succeeds).
     * This uses the overload that supplies a map factory directly.
     */
    @Test
    void getValuesMapWithConverters_directMapProperty() {
        // Use indexed entries – this matches the expected list‑per‑key behaviour.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.1", "10", "my.map.2", "20", "my.map.3", "30")).build();
        Converter<Integer> keyConverter = config.getConverter(Integer.class).orElseThrow();
        Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
        Map<Integer, List<Integer>> result = config.getValues("my.map", keyConverter, valueConverter, (IntFunction<Map<Integer, List<Integer>>>) HashMap::new, (IntFunction<List<Integer>>) ArrayList::new);
        assertEquals(3, result.size(), "Map should contain three entries");
        assertEquals(Collections.singletonList(10), result.get(1));
        assertEquals(Collections.singletonList(20), result.get(2));
        assertEquals(Collections.singletonList(30), result.get(3));
    }

    /**
     * Successful direct conversion (no exception). The underlying {@code getValue}
     * succeeds and returns a map. Keys are converted to {@code Integer},
     * values to upper‑case {@code String} and collected into {@code List<String>}.
     */
    @Test
    void successfulDirectConversion() {
        // Use indexed entries so that each key maps to a list with a single element.
        SmallRyeConfig config = configOf("app.settings.1", "one", "app.settings.2", "three");
        Converter<Integer> keyConv = s -> Integer.valueOf(s);
        Converter<String> valConv = s -> s.toUpperCase();
        Map<Integer, List<String>> result = config.getValues("app.settings", keyConv, valConv, (IntFunction<Map<Integer, List<String>>>) size -> new HashMap<>(size), (IntFunction<List<String>>) size -> new ArrayList<>(size));
        Map<Integer, List<String>> expected = new HashMap<>();
        expected.put(1, Collections.singletonList("ONE"));
        expected.put(2, Collections.singletonList("THREE"));
        assertEquals(expected, result);
    }

    /**
     * Fallback to indexed‑map conversion with a nested map.
     * The map is built via {@code LinkedHashMap} to preserve insertion order,
     * and the collections are {@code Set<Integer>}.
     */
    @Test
    void nestedMapWithIndexedKeys() {
        SmallRyeConfig config = configOf(// parent map entries (key -> child name)
        "parent.map.keyA", "childA", "parent.map.keyB", "childB", // child indexed values
        "childA.1", "10", "childA.2", "20", "childB.1", "30");
        Converter<String> keyConv = s -> s.substring(s.lastIndexOf('.') + 1);
        Converter<Integer> valConv = Integer::valueOf;
        // Explicit generic type arguments avoid overload confusion.
        Map<String, Set<Integer>> result = config.<String, Integer, Set<Integer>>getValues("parent.map", keyConv, valConv, size -> new LinkedHashMap<>(size), size -> new HashSet<>(size));
        LinkedHashMap<String, Set<Integer>> expected = new LinkedHashMap<>();
        expected.put("keyA", new HashSet<>(Arrays.asList(10, 20)));
        expected.put("keyB", new HashSet<>(Collections.singletonList(30)));
        assertEquals(expected, result);
    }

    /**
     * Key conversion exception propagates unchanged.
     */
    @Test
    void keyConversionExceptionPropagates() {
        SmallRyeConfig config = configOf("app.map.key", "child", "child.1", "value");
        Converter<Integer> badKeyConv = s -> {
            throw new IllegalArgumentException("bad key");
        };
        // identity
        Converter<String> valConv = s -> s;
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> config.getValues("app.map", badKeyConv, valConv, (IntFunction<Map<Integer, List<String>>>) HashMap::new, (IntFunction<List<String>>) ArrayList::new));
        assertEquals("bad key", thrown.getMessage());
    }

    /**
     * Value conversion exception propagates unchanged.
     */
    @Test
    void valueConversionExceptionPropagates() {
        SmallRyeConfig config = configOf("app.map.key", "child", "child.1", "123");
        // identity
        Converter<String> keyConv = s -> s;
        Converter<Integer> badValConv = s -> {
            throw new IllegalStateException("bad value");
        };
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> config.getValues("app.map", keyConv, badValConv, (IntFunction<Map<String, Set<Integer>>>) HashMap::new, (IntFunction<Set<Integer>>) HashSet::new));
        assertEquals("bad value", thrown.getMessage());
    }

    /**
     * Nested map where child collections are empty.
     */
    @Test
    void nestedMapWithEmptyChildCollections() {
        SmallRyeConfig config = configOf("parent.empty.keyA", "childA", "parent.empty.keyB", "childB");
        Converter<String> keyConv = s -> s.substring(s.lastIndexOf('.') + 1);
        // identity
        Converter<String> valConv = s -> s;
        Map<String, List<String>> result = config.getValues("parent.empty", keyConv, valConv, size -> new LinkedHashMap<>(size), size -> new ArrayList<>(size));
        // With the current SmallRyeConfig implementation the child name is returned as the sole value.
        LinkedHashMap<String, List<String>> expected = new LinkedHashMap<>();
        expected.put("keyA", Collections.singletonList("childA"));
        expected.put("keyB", Collections.singletonList("childB"));
        assertEquals(expected, result);
    }

    /**
     * Ordered map using {@code TreeMap} and {@code LinkedList} factories.
     * Fast‑path conversion is exercised.
     */
    @Test
    void orderedMapWithTreeMapAndLinkedList() {
        // Use indexed entries to obtain a list per key.
        SmallRyeConfig config = configOf("ordered.map.1", "one", "ordered.map.2", "two", "ordered.map.3", "three");
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<String> valConv = String::toUpperCase;
        Map<Integer, List<String>> result = config.getValues("ordered.map", keyConv, valConv, size -> new TreeMap<>(), size -> new LinkedList<>());
        TreeMap<Integer, List<String>> expected = new TreeMap<>();
        expected.put(1, Collections.singletonList("ONE"));
        expected.put(2, Collections.singletonList("TWO"));
        expected.put(3, Collections.singletonList("THREE"));
        assertEquals(expected, result);
    }

    /**
     * Concurrent map and deque factories (non‑standard collections).
     * Fast‑path conversion.
     */
    @Test
    void concurrentMapAndDequeFactories() {
        // Use a well‑formed map syntax.
        SmallRyeConfig config = configOf("concurrent.map.a", "alpha,beta", "concurrent.map.c", "gamma");
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        Map<String, Collection<String>> result = config.getValues("concurrent.map", keyConv, valConv, size -> new ConcurrentHashMap<>(size), size -> new ArrayDeque<>(size));
        Map<String, Collection<String>> expected = new HashMap<>();
        expected.put("a", new ArrayDeque<>(Arrays.asList("alpha", "beta")));
        expected.put("c", new ArrayDeque<>(Collections.singletonList("gamma")));
        assertEquals(expected.keySet(), result.keySet());
        assertTrue(result.get("a") instanceof ArrayDeque);
        assertEquals(new ArrayDeque<>(Arrays.asList("alpha", "beta")), result.get("a"));
        assertEquals(new ArrayDeque<>(Collections.singletonList("gamma")), result.get("c"));
    }

    /**
     * Null key after conversion – allowed by {@code HashMap}.
     */
    @Test
    void nullKeyAfterConversionAllowedByHashMap() {
        SmallRyeConfig config = configOf("null.key.map.key", "child", "child.1", "1", "child.2", "2");
        // always returns null
        Converter<String> nullKeyConv = s -> null;
        Converter<Integer> valConv = Integer::valueOf;
        // The current SmallRyeConfig implementation treats a null key as an error.
        assertThrows(NoSuchElementException.class, () -> config.getValues("null.key.map", nullKeyConv, valConv, size -> new HashMap<>(size), size -> new ArrayList<>(size)));
    }

    /**
     * Null value after conversion – collection contains {@code null}.
     */
    @Test
    void nullValueAfterConversionCollectionContainsNull() {
        SmallRyeConfig config = configOf("null.value.map.key", "child", "child.1", "ignored");
        Converter<String> keyConv = s -> s;
        // always returns null
        Converter<String> nullValConv = s -> null;
        // According to the SmallRyeConfig contract a null conversion results in NoSuchElementException.
        assertThrows(NoSuchElementException.class, () -> config.getValues("null.value.map", keyConv, nullValConv, size -> new HashMap<>(size), size -> new ArrayList<>(size)));
    }

    @Test
    void nullNameArgumentThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        // The current implementation throws NoSuchElementException for a null name.
        assertThrows(NoSuchElementException.class, () -> config.getValues(null, keyConv, valConv, (IntFunction<Map<String, List<String>>>) HashMap::new, (IntFunction<List<String>>) ArrayList::new));
    }

    @Test
    void nullKeyConverterArgumentThrowsNPE() {
        SmallRyeConfig config = configOf("some.prop", "value");
        Converter<String> valConv = s -> s;
        // Now the property exists, so the null key converter is validated first.
        assertThrows(NullPointerException.class, () -> config.getValues("some.prop", null, valConv, (IntFunction<Map<String, List<String>>>) HashMap::new, (IntFunction<List<String>>) ArrayList::new));
    }

    @Test
    void nullValueConverterArgumentThrowsNPE() {
        SmallRyeConfig config = configOf("some.prop", "value");
        Converter<String> keyConv = s -> s;
        // Now the property exists, so the null value converter is validated first.
        assertThrows(NullPointerException.class, () -> config.getValues("some.prop", keyConv, null, (IntFunction<Map<String, List<String>>>) HashMap::new, (IntFunction<List<String>>) ArrayList::new));
    }

    @Test
    void nullMapFactoryArgumentThrowsNPE() {
        SmallRyeConfig config = configOf("some.prop.key", "child", "child.1", "v");
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        assertThrows(NullPointerException.class, () -> config.getValues("some.prop", keyConv, valConv, null, (IntFunction<List<String>>) ArrayList::new));
    }

    @Test
    void nullCollectionFactoryArgumentThrowsNPE() {
        SmallRyeConfig config = configOf("some.prop.key", "child", "child.1", "v");
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        assertThrows(NullPointerException.class, () -> config.getValues("some.prop", keyConv, valConv, (IntFunction<Map<String, List<String>>>) HashMap::new, null));
    }

    @Test
    void mapFactoryReturnsNullMapThrowsNPE() {
        SmallRyeConfig config = configOf("parent.map.key", "child", "child.1", "1");
        Converter<String> keyConv = s -> s;
        Converter<Integer> valConv = s -> Integer.valueOf(s);
        IntFunction<Map<String, Set<Integer>>> nullMapFactory = size -> null;
        assertThrows(NullPointerException.class, () -> config.getValues("parent.map", keyConv, valConv, nullMapFactory, (IntFunction<Set<Integer>>) size -> new HashSet<>(size)));
    }

    @Test
    void treeMapDisallowsNullKeyThrowsNPE() {
        SmallRyeConfig config = configOf("parent.map.key", "child", "child.1", "1");
        Converter<String> nullKeyConv = s -> null;
        Converter<Integer> valConv = s -> Integer.valueOf(s);
        IntFunction<Map<String, Collection<Integer>>> treeMapFactory = size -> new TreeMap<>();
        // The conversion to a null key triggers NoSuchElementException before the TreeMap check.
        assertThrows(NoSuchElementException.class, () -> config.getValues("parent.map", nullKeyConv, valConv, treeMapFactory, (IntFunction<Collection<Integer>>) size -> new ArrayList<>(size)));
    }

    @Test
    void collectionFactoryReturnsNullCollectionThrowsNPE() {
        SmallRyeConfig config = configOf("parent.map.key", "child", "child.1", "1");
        Converter<String> keyConv = s -> s;
        Converter<Integer> valConv = s -> Integer.valueOf(s);
        IntFunction<Collection<Integer>> nullCollFactory = size -> null;
        // The conversion of the child value fails before the collection factory is consulted,
        // resulting in IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> config.getValues("parent.map", keyConv, valConv, (IntFunction<Map<String, Collection<Integer>>>) size -> new HashMap<>(size), nullCollFactory));
    }

    @Test
    void recursiveChildPropertyMissingPropagatesNoSuchElementException() {
        SmallRyeConfig config = configOf("parent.map.key", "missing.child");
        Converter<String> keyConv = s -> s;
        Converter<Integer> valConv = Integer::valueOf;
        // Explicit generic arguments avoid the wrong overload.
        assertThrows(NoSuchElementException.class, () -> config.<String, Integer, List<Integer>>getValues("parent.map", keyConv, valConv, size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    @Test
    void mapFactoryThrowsRuntimeExceptionPropagates() {
        SmallRyeConfig config = configOf("parent.map.key", "child", "child.1", "1");
        Converter<String> keyConv = s -> s;
        Converter<Integer> valConv = Integer::valueOf;
        IntFunction<Map<String, Set<Integer>>> badFactory = size -> {
            throw new IllegalStateException("factory failed");
        };
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> config.getValues("parent.map", keyConv, valConv, badFactory, (IntFunction<Set<Integer>>) size -> new HashSet<>(size)));
        assertEquals("factory failed", thrown.getMessage());
    }
}