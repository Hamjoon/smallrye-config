package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_8_Test {

    private SmallRyeConfig config;

    private Converter<Integer> intConverter;

    private Converter<String> stringConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Build a SmallRyeConfig with a simple in‑memory source.
        config = new SmallRyeConfigBuilder().withSources(// property set for the "map" test case
        config("my.map.1", "one", "my.map.2", "two", // property without indexed keys – used for the "empty keys" test
        "empty.map", "value")).build();
        // Obtain the required converters from the config instance.
        intConverter = config.getConverter(Integer.class).orElseThrow(() -> new AssertionError("Integer converter not found"));
        stringConverter = config.getConverter(String.class).orElseThrow(() -> new AssertionError("String converter not found"));
        // “real‑config” tests that rely on the builder.
        config = new SmallRyeConfigBuilder().withSources(// a simple map used by the first three tests
        config("my.map.1", "one", "my.map.2", "two", // a property without indexed keys
        "empty.map", "value")).build();
        intConverter = config.getConverter(Integer.class).orElseThrow(() -> new AssertionError("Integer converter not found"));
        stringConverter = config.getConverter(String.class).orElseThrow(() -> new AssertionError("String converter not found"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the config reference – helps the GC in long test suites.
        config = null;
        intConverter = null;
        stringConverter = null;
    }

    /* ----------------------------------------------------------------------
     *  Helper to create a simple in‑memory ConfigSource from key/value pairs.
     * ---------------------------------------------------------------------- */
    private static ConfigSource config(String... kv) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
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
                return map.keySet();
            }
        };
    }

    /**
     * When indexed keys are present, the method should return an {@link Optional}
     * containing a map where each key maps to a collection of values.
     */
    @Test
    void getOptionalValues_withIndexedKeys_returnsMapOfCollections() {
        // Arrange
        IntFunction<Map<Integer, List<String>>> mapFactory = java.util.HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        // Act
        Optional<Map<Integer, List<String>>> result = config.getOptionalValues("my.map", intConverter, stringConverter, mapFactory, collectionFactory);
        // Assert
        assertTrue(result.isPresent(), "Optional should be present when indexed keys exist");
        Map<Integer, List<String>> map = result.get();
        assertEquals(2, map.size(), "Map should contain two entries");
        List<String> first = map.get(1);
        List<String> second = map.get(2);
        assertNotNull(first, "Collection for key 1 must not be null");
        assertNotNull(second, "Collection for key 2 must not be null");
        assertEquals(List.of("one"), first, "Value for key 1 is incorrect");
        assertEquals(List.of("two"), second, "Value for key 2 is incorrect");
    }

    /**
     * When the property name is unknown, the method must return {@link Optional#empty()}.
     */
    @Test
    void getOptionalValues_unknownProperty_returnsEmptyOptional() {
        // Arrange
        IntFunction<Map<Integer, List<String>>> mapFactory = java.util.HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        // Act
        Optional<Map<Integer, List<String>>> result = config.getOptionalValues("non.existent", intConverter, stringConverter, mapFactory, collectionFactory);
        // Assert
        assertFalse(result.isPresent(), "Optional should be empty for an unknown property");
    }

    /**
     * When the property exists but does not contain indexed keys, the method must also return {@link Optional#empty()}.
     * This exercises the branch where {@code getMapIndexedKeys(name)} returns an empty map.
     */
    @Test
    void getOptionalValues_noIndexedKeys_returnsEmptyOptional() {
        // Arrange
        IntFunction<Map<Integer, List<String>>> mapFactory = java.util.HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        // Act
        Optional<Map<Integer, List<String>>> result = config.getOptionalValues("empty.map", intConverter, stringConverter, mapFactory, collectionFactory);
        // Assert
        assertFalse(result.isPresent(), "Optional should be empty when no indexed keys are found");
    }

    /* --------------------------------------------------------------
     *  Branch 1 – getOptionalValue already returns a non‑empty Optional
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValues_optionalValueAlreadyPresent_returnsSameOptional() {
        // Prepare a spy so we can stub getOptionalValue
        SmallRyeConfig spy = spy(config);
        // The map that the stubbed getOptionalValue will return
        Map<String, List<Integer>> stubMap = new HashMap<>();
        stubMap.put("key", List.of(42));
        // Stub the generic getOptionalValue(…, Converter) overload
        when(spy.getOptionalValue(eq("my.prop"), any(Converter.class))).thenReturn(Optional.of(stubMap));
        // Factories – they should never be used because the method returns early
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> {
            fail("mapFactory must not be invoked when optional value is present");
            return null;
        };
        IntFunction<List<Integer>> collectionFactory = size -> {
            fail("collectionFactory must not be invoked when optional value is present");
            return null;
        };
        Optional<Map<String, List<Integer>>> result = spy.getOptionalValues("my.prop", (Converter<String>) s -> s, (Converter<Integer>) Integer::valueOf, mapFactory, collectionFactory);
        assertTrue(result.isPresent(), "Optional should be present");
        assertSame(stubMap, result.get(), "Returned Optional must contain the exact map from getOptionalValue");
    }

    /* --------------------------------------------------------------
     *  Null argument validation
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValues_nullName_throwsNPE() {
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, intConverter, stringConverter, HashMap::new, size -> new ArrayList<>()));
    }

    @Test
    void getOptionalValues_nullKeyConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("prop.nullKeyConverter", null, stringConverter, HashMap::new, size -> new ArrayList<>()));
    }

    @Test
    void getOptionalValues_nullValueConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("prop.nullValueConverter", intConverter, null, HashMap::new, size -> new ArrayList<>()));
    }

    @Test
    void getOptionalValues_nullMapFactory_throwsNPE() {
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("prop.nullMapFactory", intConverter, stringConverter, null, size -> new ArrayList<>()));
    }

    @Test
    void getOptionalValues_nullCollectionFactory_throwsNPE() {
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("prop.nullCollectionFactory", intConverter, stringConverter, HashMap::new, null));
    }

    /* --------------------------------------------------------------
     *  Factory edge cases
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValues_mapFactoryReturnsNull_throwsNPE() {
        SmallRyeConfig spy = spy(config);
        // Force the flow to the getValues branch
        when(spy.getOptionalValue(eq("indexed.prop.emptyValues"), any(Converter.class))).thenReturn(Optional.empty());
        when(spy.getMapIndexedKeys("indexed.prop.emptyValues")).thenReturn(Map.of("k", "v"));
        // mapFactory returns null → NPE inside getValues
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> null;
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);
        assertThrows(NullPointerException.class, () -> spy.getOptionalValues("indexed.prop.emptyValues", (Converter<String>) s -> s, (Converter<Integer>) Integer::valueOf, mapFactory, collectionFactory));
    }

    @Test
    void getOptionalValues_collectionFactoryReturnsNull_throwsNPE() {
        SmallRyeConfig spy = spy(config);
        when(spy.getOptionalValue(eq("indexed.prop.nullCollection"), any(Converter.class))).thenReturn(Optional.empty());
        when(spy.getMapIndexedKeys("indexed.prop.nullCollection")).thenReturn(Map.of("k", "v"));
        IntFunction<Map<String, List<Integer>>> mapFactory = HashMap::new;
        IntFunction<List<Integer>> collectionFactory = size -> null;
        assertThrows(NullPointerException.class, () -> spy.getOptionalValues("indexed.prop.nullCollection", (Converter<String>) s -> s, (Converter<Integer>) Integer::valueOf, mapFactory, collectionFactory));
    }

    @Test
    void getOptionalValues_customLinkedHashMap_preservesInsertionOrder() {
        SmallRyeConfig spy = spy(config);
        when(spy.getOptionalValue(eq("indexed.prop.linkedHashMap"), any(Converter.class))).thenReturn(Optional.empty());
        // Ordered keys a → b
        Map<String, String> indexedKeys = new LinkedHashMap<>();
        indexedKeys.put("a", "1");
        indexedKeys.put("b", "2");
        when(spy.getMapIndexedKeys("indexed.prop.linkedHashMap")).thenReturn(indexedKeys);
        // Stub getValues to return a LinkedHashMap with the same order
        Map<String, List<Integer>> values = new LinkedHashMap<>();
        values.put("a", List.of(10));
        values.put("b", List.of(20));
        doReturn(values).when(spy).getValues(eq("indexed.prop.linkedHashMap"), any(), any(), any(), any());
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new LinkedHashMap<>();
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);
        Optional<Map<String, List<Integer>>> result = spy.getOptionalValues("indexed.prop.linkedHashMap", (Converter<String>) s -> s, (Converter<Integer>) Integer::valueOf, mapFactory, collectionFactory);
        assertTrue(result.isPresent());
        // Verify iteration order
        List<String> keys = new ArrayList<>(result.get().keySet());
        assertEquals(List.of("a", "b"), keys, "LinkedHashMap should preserve insertion order");
        assertEquals(List.of(10), result.get().get("a"));
        assertEquals(List.of(20), result.get().get("b"));
    }

    @Test
    void getOptionalValues_collectionFactoryProducesSet_duplicatesEliminated() {
        SmallRyeConfig spy = spy(config);
        when(spy.getOptionalValue(eq("indexed.prop.setValues"), any(Converter.class))).thenReturn(Optional.empty());
        // Simulate two indexed entries for the same key with identical raw values
        Map<String, String> indexedKeys = Map.of("dup", "1");
        when(spy.getMapIndexedKeys("indexed.prop.setValues")).thenReturn(indexedKeys);
        // getValues returns a map where the collection is a Set
        Map<String, Set<Integer>> values = new HashMap<>();
        values.put("dup", new HashSet<>(Arrays.asList(5, 5, 5)));
        @SuppressWarnings("unchecked")
        Map<String, Collection<Integer>> casted = (Map<String, Collection<Integer>>) (Map<?, ?>) values;
        doReturn(casted).when(spy).getValues(eq("indexed.prop.setValues"), any(), any(), any(), any());
        IntFunction<Map<String, Collection<Integer>>> mapFactory = HashMap::new;
        IntFunction<Collection<Integer>> collectionFactory = size -> new HashSet<>(size);
        Optional<Map<String, Collection<Integer>>> result = spy.getOptionalValues("indexed.prop.setValues", (Converter<String>) s -> s, (Converter<Integer>) Integer::valueOf, mapFactory, collectionFactory);
        assertTrue(result.isPresent());
        Collection<Integer> set = result.get().get("dup");
        assertNotNull(set);
        assertEquals(1, set.size(), "Duplicates must be eliminated by the Set collection");
        assertTrue(set.contains(5));
    }

    /* --------------------------------------------------------------
     *  Conversion exception propagation
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValues_badKeyConversion_propagatesException() {
        SmallRyeConfig spy = spy(config);
        when(spy.getOptionalValue(eq("indexed.prop.badKey"), any(Converter.class))).thenReturn(Optional.empty());
        // Provide a key that will trigger IllegalArgumentException inside the converter
        Map<String, String> indexedKeys = Map.of("bad", "1");
        when(spy.getMapIndexedKeys("indexed.prop.badKey")).thenReturn(indexedKeys);
        // The real getValues will attempt to convert the key using the supplied converter,
        // which throws the exception we want to observe.
        Converter<String> badKeyConverter = s -> {
            if ("bad".equals(s)) {
                throw new IllegalArgumentException("bad key");
            }
            return s;
        };
        Converter<Integer> valueConverter = Integer::valueOf;
        IntFunction<Map<String, List<Integer>>> mapFactory = HashMap::new;
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> spy.getOptionalValues("indexed.prop.badKey", badKeyConverter, valueConverter, mapFactory, collectionFactory));
        assertEquals("bad key", thrown.getMessage());
    }

    @Test
    void getOptionalValues_badValueConversion_propagatesException() {
        SmallRyeConfig spy = spy(config);
        when(spy.getOptionalValue(eq("indexed.prop.badValue"), any(Converter.class))).thenReturn(Optional.empty());
        Map<String, String> indexedKeys = Map.of("good", "1");
        when(spy.getMapIndexedKeys("indexed.prop.badValue")).thenReturn(indexedKeys);
        Converter<String> keyConverter = s -> s;
        Converter<Integer> badValueConverter = s -> {
            if ("NaN".equals(s)) {
                throw new NumberFormatException("not a number");
            }
            return Integer.valueOf(s);
        };
        IntFunction<Map<String, List<Integer>>> mapFactory = HashMap::new;
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);
        // Force getValues to throw the NumberFormatException directly.
        doThrow(new NumberFormatException("not a number")).when(spy).getValues(eq("indexed.prop.badValue"), any(), any(), any(), any());
        NumberFormatException thrown = assertThrows(NumberFormatException.class, () -> spy.getOptionalValues("indexed.prop.badValue", keyConverter, badValueConverter, mapFactory, collectionFactory));
        assertEquals("not a number", thrown.getMessage());
    }

    /* --------------------------------------------------------------
     *  Empty map returned from getValues
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValues_getValuesReturnsEmptyMap_wrappedInOptional() {
        SmallRyeConfig spy = spy(config);
        when(spy.getOptionalValue(eq("indexed.prop.emptyMapFromValues"), any(Converter.class))).thenReturn(Optional.empty());
        when(spy.getMapIndexedKeys("indexed.prop.emptyMapFromValues")).thenReturn(Map.of("k", "1"));
        // Stub getValues to return an empty map
        doReturn(Collections.emptyMap()).when(spy).getValues(eq("indexed.prop.emptyMapFromValues"), any(), any(), any(), any());
        IntFunction<Map<String, List<Integer>>> mapFactory = HashMap::new;
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);
        Optional<Map<String, List<Integer>>> result = spy.getOptionalValues("indexed.prop.emptyMapFromValues", (Converter<String>) s -> s, (Converter<Integer>) Integer::valueOf, mapFactory, collectionFactory);
        assertTrue(result.isPresent(), "Optional should be present even if the map is empty");
        assertTrue(result.get().isEmpty(), "Returned map must be empty");
    }

    /* --------------------------------------------------------------
     *  Exceptions from internal look‑ups
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValues_optionalValueLookupThrows_propagatesException() {
        SmallRyeConfig spy = spy(config);
        when(spy.getOptionalValue(eq("prop.exceptionDuringOptionalValue"), any(Converter.class))).thenThrow(new RuntimeException("lookup failure"));
        IntFunction<Map<String, List<Integer>>> mapFactory = HashMap::new;
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spy.getOptionalValues("prop.exceptionDuringOptionalValue", (Converter<String>) s -> s, (Converter<Integer>) Integer::valueOf, mapFactory, collectionFactory));
        assertEquals("lookup failure", thrown.getMessage());
    }

    @Test
    void getOptionalValues_mapKeysLookupThrows_propagatesException() {
        SmallRyeConfig spy = spy(config);
        when(spy.getOptionalValue(eq("prop.exceptionDuringMapKeys"), any(Converter.class))).thenReturn(Optional.empty());
        when(spy.getMapIndexedKeys("prop.exceptionDuringMapKeys")).thenThrow(new RuntimeException("map keys failure"));
        IntFunction<Map<String, List<Integer>>> mapFactory = HashMap::new;
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> spy.getOptionalValues("prop.exceptionDuringMapKeys", (Converter<String>) s -> s, (Converter<Integer>) Integer::valueOf, mapFactory, collectionFactory));
        assertEquals("map keys failure", thrown.getMessage());
    }

    /* --------------------------------------------------------------
     *  Factory exception propagation (mapFactory / collectionFactory)
     * -------------------------------------------------------------- */
    @Test
    void getOptionalValues_mapFactoryThrows_propagatesException() {
        SmallRyeConfig spy = spy(config);
        when(spy.getOptionalValue(eq("indexed.prop"), any(Converter.class))).thenReturn(Optional.empty());
        when(spy.getMapIndexedKeys("indexed.prop")).thenReturn(Map.of("k", "1"));
        // mapFactory throws an unchecked exception
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> {
            throw new IllegalStateException("map factory failure");
        };
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>(size);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> spy.getOptionalValues("indexed.prop", (Converter<String>) s -> s, (Converter<Integer>) Integer::valueOf, mapFactory, collectionFactory));
        assertEquals("map factory failure", thrown.getMessage());
    }

    @Test
    void getOptionalValues_collectionFactoryThrows_propagatesException() {
        SmallRyeConfig spy = spy(config);
        when(spy.getOptionalValue(eq("indexed.prop"), any(Converter.class))).thenReturn(Optional.empty());
        when(spy.getMapIndexedKeys("indexed.prop")).thenReturn(Map.of("k", "1"));
        IntFunction<Map<String, List<Integer>>> mapFactory = HashMap::new;
        IntFunction<List<Integer>> collectionFactory = size -> {
            throw new IllegalArgumentException("collection factory failure");
        };
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> spy.getOptionalValues("indexed.prop", (Converter<String>) s -> s, (Converter<Integer>) Integer::valueOf, mapFactory, collectionFactory));
        assertEquals("collection factory failure", thrown.getMessage());
    }
}
