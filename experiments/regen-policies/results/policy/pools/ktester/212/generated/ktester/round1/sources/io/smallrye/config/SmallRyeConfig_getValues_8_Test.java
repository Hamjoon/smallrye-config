import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_8_Test {

    private final String name;

    private final Map<String, String> props;

//     private static final class IdentityConverter<T> implements Converter<T> {

        @SuppressWarnings("unchecked")
        @Override
        public T convert(String value) {
            return (T) value;
        }
    }

//     private static final class StringToIntegerConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

//     private static final class ThrowingConverter<T> implements Converter<T> {

        private final RuntimeException exception;

        ThrowingConverter(RuntimeException exception) {
            this.exception = exception;
        }

        @Override
        public T convert(String value) {
            throw exception;
        }
    }

//     private static final class DayOfWeekConverter implements Converter<DayOfWeek> {

        @Override
        public DayOfWeek convert(String value) {
            return DayOfWeek.valueOf(value);
        }
    }

//     static ConfigSource config(String key, String value) {
//         return new KeyValuesConfigSource("test", Map.of(key, value));
//     }

    /**
     * Verify the legacy‑converter branch (no indexed keys).
     * The source contains a comma‑separated map string: {@code "a=1,b=2"}.
     * The expected result is a {@code Map<String, List<Integer>>} with a single element in each list.
     */
    @Test
    void getValues_legacyMapConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.map", "a=1,b=2")).build();
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>();
        Map<String, List<Integer>> result = config.getValues("my.map", keyConverter, valueConverter, mapFactory, collectionFactory);
        assertEquals(2, result.size(), "Result map should contain two entries");
        assertTrue(result.containsKey("a"));
        assertTrue(result.containsKey("b"));
        assertEquals(List.of(1), result.get("a"));
        assertEquals(List.of(2), result.get("b"));
    }

    /**
     * Verify the indexed‑keys branch.
     * The source defines explicit indexed entries:
     * <pre>
     * my.map[0].key = a
     * my.map[0].value = 1
     * my.map[1].key = b
     * my.map[1].value = 2
     * </pre>
     * The expected result is the same map as in the legacy test.
     */
    @Test
    void getValues_indexedMap() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.map[0].key", "a"), KeyValuesConfigSource.config("my.map[0].value", "1"), KeyValuesConfigSource.config("my.map[1].key", "b"), KeyValuesConfigSource.config("my.map[1].value", "2")).build();
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>();
        Map<String, List<Integer>> result = config.getValues("my.map", keyConverter, valueConverter, mapFactory, collectionFactory);
        assertEquals(2, result.size(), "Result map should contain two entries");
        assertEquals(List.of(1), result.get("a"));
        assertEquals(List.of(2), result.get("b"));
    }

    @Test
    void legacyPath_emptyKeys_returnsMapFromGetValue() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("empty.map")).thenReturn(Map.of());
        Map<String, List<String>> expected = new HashMap<>();
        expected.put("keyA", new ArrayList<>(List.of("val1", "val2")));
        when(config.getValue(eq("empty.map"), any())).thenReturn(expected);
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<String> valConv = new IdentityConverter<>();
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        Map<String, List<String>> result = config.getValues("empty.map", keyConv, valConv, mapFactory, collFactory);
        assertSame(expected, result, "Legacy path must return exactly the map produced by getValue");
    }

    @Test
    void legacyPath_nullResultFromGetValue_returnsNull() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("empty.map.nullResult")).thenReturn(Map.of());
        when(config.getValue(eq("empty.map.nullResult"), any())).thenReturn(null);
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<String> valConv = new IdentityConverter<>();
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        assertNull(config.getValues("empty.map.nullResult", keyConv, valConv, mapFactory, collFactory), "When the delegated getValue returns null, getValues must also return null");
    }

    @Test
    void legacyPath_nullKeyOrValueConverter_propagatesException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("empty.map.nullConverters")).thenReturn(Map.of());
        assertThrows(NullPointerException.class, () -> config.getValues("empty.map.nullConverters", null, null, size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    @Test
    void legacyPath_mapFactoryThrowsException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("empty.map")).thenReturn(Map.of());
        IntFunction<Map<String, List<String>>> badMapFactory = size -> {
            throw new IllegalStateException("mapFactory failure");
        };
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<String> valConv = new IdentityConverter<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        assertThrows(IllegalStateException.class, () -> config.getValues("empty.map", keyConv, valConv, badMapFactory, collFactory));
    }

    @Test
    void legacyPath_collectionFactoryThrowsException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("empty.map")).thenReturn(Map.of());
        IntFunction<List<String>> badCollFactory = size -> {
            throw new IllegalArgumentException("collectionFactory failure");
        };
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<String> valConv = new IdentityConverter<>();
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("empty.map", keyConv, valConv, mapFactory, badCollFactory));
    }

    @Test
    void legacyPath_keyConverterThrowsException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("empty.map.badKey")).thenReturn(Map.of());
        Converter<String> badKeyConv = new ThrowingConverter<>(new IllegalArgumentException("bad key"));
        Converter<String> valConv = new IdentityConverter<>();
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("empty.map.badKey", badKeyConv, valConv, mapFactory, collFactory));
    }

    @Test
    void legacyPath_valueConverterThrowsException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("empty.map.badValue")).thenReturn(Map.of());
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<String> badValConv = new ThrowingConverter<>(new NumberFormatException("NaN"));
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        assertThrows(NumberFormatException.class, () -> config.getValues("empty.map.badValue", keyConv, badValConv, mapFactory, collFactory));
    }

    @Test
    void legacyPath_getValueThrowsException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("empty.map.exception")).thenReturn(Map.of());
        when(config.getValue(eq("empty.map.exception"), any())).thenThrow(new ConfigException("boom"));
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<String> valConv = new IdentityConverter<>();
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        assertThrows(ConfigException.class, () -> config.getValues("empty.map.exception", keyConv, valConv, mapFactory, collFactory));
    }

    @Test
    void legacyPath_mapFactoryReturnsNull_causesNPE() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("empty.map")).thenReturn(Map.of());
        IntFunction<Map<String, List<String>>> nullMapFactory = size -> null;
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<String> valConv = new IdentityConverter<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        assertThrows(NullPointerException.class, () -> config.getValues("empty.map", keyConv, valConv, nullMapFactory, collFactory));
    }

    @Test
    void legacyPath_collectionFactoryReturnsNull_causesNPE() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("empty.map")).thenReturn(Map.of());
        IntFunction<List<String>> nullCollFactory = size -> null;
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<String> valConv = new IdentityConverter<>();
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>();
        assertThrows(NullPointerException.class, () -> config.getValues("empty.map", keyConv, valConv, mapFactory, nullCollFactory));
    }

    @Test
    void indexedPath_nonEmptyKeys_delegatesToGetMapIndexedValues() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> indexedKeys = Map.of("0.key", "a", "0.value", "1", "1.key", "b", "1.value", "2");
        when(config.getMapIndexedKeys("indexed.map")).thenReturn(indexedKeys);
        Map<Integer, Set<String>> expected = new TreeMap<>();
        expected.put(1, new LinkedHashSet<>(List.of("one", "uno")));
        expected.put(2, new LinkedHashSet<>(List.of("two")));
        when(config.getMapIndexedValues(eq(indexedKeys), any(), any(), any(), any())).thenReturn(expected);
        Converter<Integer> keyConv = new StringToIntegerConverter();
        Converter<String> valConv = new IdentityConverter<>();
        IntFunction<Map<Integer, Set<String>>> mapFactory = size -> new TreeMap<>();
        IntFunction<Set<String>> collFactory = size -> new LinkedHashSet<>();
        Map<Integer, Set<String>> result = config.getValues("indexed.map", keyConv, valConv, mapFactory, collFactory);
        assertEquals(expected, result, "Indexed path must return the map supplied by getMapIndexedValues");
    }

    @Test
    void indexedPath_collectionFactoryReceivesCorrectSize() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        // three distinct indices, each index will have two values
        Map<String, String> indexedKeys = Map.of("0.key", "a", "0.value", "v1", "1.key", "b", "1.value", "v2", "2.key", "c", "2.value", "v3");
        when(config.getMapIndexedKeys("indexed.map.collectionSize")).thenReturn(indexedKeys);
        when(config.getMapIndexedValues(eq(indexedKeys), any(), any(), any(), any())).thenAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            IntFunction<Collection<String>> collFactory = (IntFunction<Collection<String>>) invocation.getArgument(4);
            // each key should receive a collection sized for 2 values
            assertEquals(2, collFactory.apply(2).size(), "CollectionFactory must be called with size 2");
            Map<String, Collection<String>> map = new HashMap<>();
            map.put("a", collFactory.apply(2));
            map.put("b", collFactory.apply(2));
            map.put("c", collFactory.apply(2));
            return map;
        });
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<String> valConv = new IdentityConverter<>();
        IntFunction<Map<String, Collection<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<Collection<String>> collFactory = size -> {
            assertEquals(2, size, "Expected collectionFactory size argument to be 2");
            return new LinkedHashSet<>();
        };
        Map<String, Collection<String>> result = config.getValues("indexed.map.collectionSize", keyConv, valConv, mapFactory, collFactory);
        assertEquals(3, result.size(), "Result map must contain three keys");
    }

    @Test
    void indexedPath_mapFactoryReceivesCorrectSize() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> indexedKeys = Map.of("0.key", "a", "0.value", "v1", "1.key", "b", "1.value", "v2", "2.key", "c", "2.value", "v3");
        when(config.getMapIndexedKeys("indexed.map.sizeTest")).thenReturn(indexedKeys);
        when(config.getMapIndexedValues(eq(indexedKeys), any(), any(), any(), any())).thenAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            IntFunction<Map<String, List<String>>> mapFactory = (IntFunction<Map<String, List<String>>>) invocation.getArgument(3);
            Map<String, List<String>> map = mapFactory.apply(3);
            map.put("a", new ArrayList<>());
            map.put("b", new ArrayList<>());
            map.put("c", new ArrayList<>());
            return map;
        });
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<String> valConv = new IdentityConverter<>();
        IntFunction<Map<String, List<String>>> mapFactory = size -> {
            assertEquals(3, size, "MapFactory must receive size 3");
            return new LinkedHashMap<>();
        };
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        Map<String, List<String>> result = config.getValues("indexed.map.sizeTest", keyConv, valConv, mapFactory, collFactory);
        assertEquals(3, result.size(), "Result map must contain three entries");
    }

    @Test
    void indexedPath_nullKeyConverter_propagatesNPE() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("indexed.map")).thenReturn(Map.of("0.key", "a", "0.value", "1"));
        assertThrows(NullPointerException.class, () -> config.getValues("indexed.map", null, new IdentityConverter<>(), size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    @Test
    void indexedPath_nullValueConverter_propagatesNPE() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("indexed.map")).thenReturn(Map.of("0.key", "a", "0.value", "1"));
        assertThrows(NullPointerException.class, () -> config.getValues("indexed.map", new IdentityConverter<>(), null, size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    @Test
    void indexedPath_nullMapFactory_propagatesNPE() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("indexed.map")).thenReturn(Map.of("0.key", "a", "0.value", "1"));
        assertThrows(NullPointerException.class, () -> config.getValues("indexed.map", new IdentityConverter<>(), new IdentityConverter<>(), null, size -> new ArrayList<>()));
    }

    @Test
    void indexedPath_nullCollectionFactory_propagatesNPE() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("indexed.map")).thenReturn(Map.of("0.key", "a", "0.value", "1"));
        assertThrows(NullPointerException.class, () -> config.getValues("indexed.map", new IdentityConverter<>(), new IdentityConverter<>(), size -> new HashMap<>(), null));
    }

    @Test
    void indexedPath_keyConverterThrowsException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("indexed.map.badKey")).thenReturn(Map.of("0.key", "bad", "0.value", "1"));
        Converter<String> badKeyConv = new ThrowingConverter<>(new IllegalArgumentException("bad key"));
        Converter<String> valConv = new IdentityConverter<>();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("indexed.map.badKey", badKeyConv, valConv, size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    @Test
    void indexedPath_valueConverterThrowsException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("indexed.map.badValue")).thenReturn(Map.of("0.key", "a", "0.value", "NaN"));
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<Integer> badValConv = new ThrowingConverter<>(new NumberFormatException("NaN"));
        assertThrows(NumberFormatException.class, () -> config.getValues("indexed.map.badValue", keyConv, badValConv, size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    @Test
    void indexedPath_getMapIndexedValuesThrowsException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> indexedKeys = Map.of("0.key", "a", "0.value", "1");
        when(config.getMapIndexedKeys("indexed.map.exception")).thenReturn(indexedKeys);
        when(config.getMapIndexedValues(eq(indexedKeys), any(), any(), any(), any())).thenThrow(new IllegalStateException("boom"));
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<String> valConv = new IdentityConverter<>();
        assertThrows(IllegalStateException.class, () -> config.getValues("indexed.map.exception", keyConv, valConv, size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    @Test
    void indexedPath_getMapIndexedValuesReturnsEmptyCollections() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> indexedKeys = Map.of("0.key", "a", "0.value", "", "1.key", "b", "1.value", "");
        when(config.getMapIndexedKeys("indexed.map.emptyCollections")).thenReturn(indexedKeys);
        when(config.getMapIndexedValues(eq(indexedKeys), any(), any(), any(), any())).thenReturn(new HashMap<String, List<String>>() {

            {
                put("a", new ArrayList<>());
                put("b", new ArrayList<>());
            }
        });
        Converter<String> keyConv = new IdentityConverter<>();
        Converter<String> valConv = new IdentityConverter<>();
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        Map<String, List<String>> result = config.getValues("indexed.map.emptyCollections", keyConv, valConv, mapFactory, collFactory);
        assertTrue(result.get("a").isEmpty(), "Key 'a' should map to an empty collection");
        assertTrue(result.get("b").isEmpty(), "Key 'b' should map to an empty collection");
    }

    @Test
    void indexedPath_mixedConverters_nonStringTypes() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> indexedKeys = Map.of("0.key", "MON", "0.value", "1", "1.key", "TUE", "1.value", "3");
        when(config.getMapIndexedKeys("indexed.map.enumKey")).thenReturn(indexedKeys);
        EnumMap<DayOfWeek, List<Integer>> expected = new EnumMap<>(DayOfWeek.class);
        expected.put(DayOfWeek.MONDAY, List.of(1));
        expected.put(DayOfWeek.TUESDAY, List.of(3));
        when(config.getMapIndexedValues(eq(indexedKeys), any(), any(), any(), any())).thenReturn(expected);
        Converter<DayOfWeek> keyConv = new DayOfWeekConverter();
        Converter<Integer> valConv = new StringToIntegerConverter();
        IntFunction<EnumMap<DayOfWeek, List<Integer>>> mapFactory = size -> new EnumMap<>(DayOfWeek.class);
        IntFunction<List<Integer>> collFactory = size -> new ArrayList<>();
        Map<DayOfWeek, List<Integer>> result = config.getValues("indexed.map.enumKey", keyConv, valConv, mapFactory, collFactory);
        assertEquals(expected, result, "Result should match the expected EnumMap with converted values");
    }

    @Test
    void nullNameParameter_throwsNPE() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        assertThrows(NullPointerException.class, () -> config.getValues(null, new IdentityConverter<>(), new IdentityConverter<>(), size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    @Test
    void nullMapFactory_throwsNPE() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("some.map")).thenReturn(Map.of());
        assertThrows(NullPointerException.class, () -> config.getValues("some.map", new IdentityConverter<>(), new IdentityConverter<>(), null, size -> new ArrayList<>()));
    }

    @Test
    void nullCollectionFactory_throwsNPE() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("some.map")).thenReturn(Map.of());
        assertThrows(NullPointerException.class, () -> config.getValues("some.map", new IdentityConverter<>(), new IdentityConverter<>(), size -> new HashMap<>(), null));
    }

    @Test
    void getMapIndexedKeysThrowsException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapIndexedKeys("invalid..name")).thenThrow(new IllegalArgumentException("malformed name"));
        assertThrows(IllegalArgumentException.class, () -> config.getValues("invalid..name", new IdentityConverter<>(), new IdentityConverter<>(), size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    @Test
    void getMapIndexedValuesThrowsNoSuchElementException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> indexedKeys = Map.of("0.key", "a");
        when(config.getMapIndexedKeys("indexed.map.missingValue")).thenReturn(indexedKeys);
        when(config.getMapIndexedValues(eq(indexedKeys), any(), any(), any(), any())).thenThrow(new NoSuchElementException("missing value"));
        assertThrows(NoSuchElementException.class, () -> config.getValues("indexed.map.missingValue", new IdentityConverter<>(), new IdentityConverter<>(), size -> new HashMap<>(), size -> new ArrayList<>()));
    }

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
        return name;
    }

    @Override
    public int getOrdinal() {
        return 0;
    }
}