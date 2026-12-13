package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_7_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * The configuration used in the tests contains:
         *   my.map.key1 = value1
         *   my.map.key2 = value2
         *
         * These entries allow {@code getMapKeys("my.map")} to return a non‑empty map,
         * which triggers the first branch of {@code getOptionalValues}.
         */
        config = new SmallRyeConfigBuilder().withSources(config("my.map.key1", "value1"), config("my.map.key2", "value2")).build();
    }

    /**
     * Helper that creates a simple {@link ConfigSource} containing a single
     * property.  This replaces the missing static {@code config(String,String)}
     * method that existed in the original test suite.
     */
//     private static ConfigSource config(String key, String value) {
//         // MapConfigSource is a concrete implementation of ConfigSource provided by SmallRye Config.
//         // It simply wraps a map of properties.
//         return new MapConfigSource(Collections.singletonMap(key, value), 100, "test-source");
//     }

    /**
     * Verify that when map keys are present the method returns an {@link Optional}
     * containing a map built with the supplied {@code mapFactory}.
     */
    @Test
    void getOptionalValues_withMapKeys_returnsPopulatedOptional() {
        // Use the default String‑to‑String converters provided by the config instance
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = config.getConverter(String.class).orElseThrow();
        // Map factory – we want a HashMap instance
        IntFunction<Map<String, String>> mapFactory = size -> new HashMap<>(size);
        Optional<Map<String, String>> result = config.getOptionalValues("my.map", keyConverter, valueConverter, mapFactory);
        assertTrue(result.isPresent(), "Optional should be present when map keys exist");
        Map<String, String> map = result.get();
        assertEquals(2, map.size(), "Map should contain two entries");
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));
    }

    /**
     * Verify that when no map keys are found the method falls back to the
     * {@code getOptionalValue} path and returns {@link Optional#empty()} if the
     * property itself is not defined.
     */
    @Test
    void getOptionalValues_withoutMapKeys_returnsEmptyOptional() {
        // Build a config that does **not** contain any keys prefixed with "empty.map"
        SmallRyeConfig emptyConfig = new SmallRyeConfigBuilder().withSources(config("some.other.prop", "irrelevant")).build();
        Converter<String> keyConverter = emptyConfig.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = emptyConfig.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> result = emptyConfig.getOptionalValues("empty.map", keyConverter, valueConverter, mapFactory);
        assertFalse(result.isPresent(), "Optional should be empty when no map keys and no property value exist");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_nonEmptyMapKeys_returnsConvertedMap() {
        // Arrange
        String name = "config.map.nonempty";
        Map<String, String> mapKeys = Map.of("1", "10", "2", "20");
        // Spy the real config so we can stub specific methods while keeping the rest functional
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(mapKeys).when(spy).getMapKeys(name);
        // getValues should be called with the supplied converters and mapFactory
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<Integer> valConv = Integer::valueOf;
        IntFunction<Map<Integer, Integer>> mapFactory = size -> new LinkedHashMap<>(size);
        Map<Integer, Integer> expected = Map.of(1, 10, 2, 20);
        Mockito.doReturn(expected).when(spy).getValues(name, keyConv, valConv, mapFactory);
        // Act
        Optional<Map<Integer, Integer>> result = spy.getOptionalValues(name, keyConv, valConv, mapFactory);
        // Assert
        assertTrue(result.isPresent(), "Optional must be present");
        assertEquals(expected, result.get(), "Converted map does not match expected");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_emptyMapKeys_presentOptionalIsReturned() {
        String name = "config.map.empty.present";
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(Collections.emptyMap()).when(spy).getMapKeys(name);
        Map<String, String> presentMap = Map.of("a", "alpha", "b", "beta");
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        // Stub the overload that takes a Converter
        Mockito.doReturn(Optional.of(presentMap)).when(spy).getOptionalValue(Mockito.eq(name), Mockito.<Converter<Map<String, String>>>any());
        Optional<Map<String, String>> result = spy.getOptionalValues(name, keyConv, valConv, mapFactory);
        assertTrue(result.isPresent(), "Optional must be present");
        assertEquals(presentMap, result.get(), "Returned map should be the one supplied by getOptionalValue");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_emptyMapKeys_absentOptionalReturnsEmpty() {
        String name = "config.map.empty.absent";
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(Collections.emptyMap()).when(spy).getMapKeys(name);
        // Stub the overload that takes a Converter – return empty
        Mockito.doReturn(Optional.empty()).when(spy).getOptionalValue(Mockito.eq(name), Mockito.<Converter<Map<String, String>>>any());
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> result = spy.getOptionalValues(name, keyConv, valConv, mapFactory);
        assertFalse(result.isPresent(), "Optional must be empty when no map keys and no optional value");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_customTreeMapFactory_isUsed() {
        String name = "config.map.nonempty.customFactory";
        Map<String, String> mapKeys = Map.of("x", "xval", "y", "yval");
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(mapKeys).when(spy).getMapKeys(name);
        Converter<String> keyConv = s -> s.toUpperCase();
        Converter<String> valConv = s -> s.toUpperCase();
        IntFunction<Map<String, String>> mapFactory = size -> new TreeMap<>();
        Map<String, String> expected = Map.of("X", "XVAL", "Y", "YVAL");
        Mockito.doReturn(expected).when(spy).getValues(name, keyConv, valConv, mapFactory);
        Optional<Map<String, String>> result = spy.getOptionalValues(name, keyConv, valConv, mapFactory);
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals(expected, result.get(), "Map content mismatch");
        assertTrue(result.get() instanceof TreeMap, "Returned map must be a TreeMap");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_nullName_throwsNPE() {
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, keyConv, valConv, mapFactory));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_nullKeyConverter_throwsNPE() {
        Converter<String> valConv = s -> s;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("some.name", null, valConv, mapFactory));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_nullValueConverter_throwsNPE() {
        Converter<String> keyConv = s -> s;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("some.name", keyConv, null, mapFactory));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_nullMapFactory_throwsNPE() {
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("some.name", keyConv, valConv, null));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_mapFactoryReceivesCorrectSize() {
        String name = "config.map.sizeCheck";
        // three entries -> size 3
        Map<String, String> mapKeys = Map.of("k1", "v1", "k2", "v2", "k3", "v3");
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(mapKeys).when(spy).getMapKeys(name);
        int[] capturedSize = new int[1];
        IntFunction<Map<String, String>> mapFactory = size -> {
            capturedSize[0] = size;
            return new HashMap<>(size);
        };
        // Stub getValues to return an empty map (content not relevant for this test)
        Mockito.doReturn(Collections.emptyMap()).when(spy).getValues(Mockito.eq(name), Mockito.any(), Mockito.any(), Mockito.eq(mapFactory));
        spy.getOptionalValues(name, s -> s, s -> s, mapFactory);
        assertEquals(3, capturedSize[0], "MapFactory must be invoked with the number of map entries");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_emptyMapKeys_optionalEmptyMapIsReturned() {
        String name = "config.map.empty.optionalEmptyMap";
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(Collections.emptyMap()).when(spy).getMapKeys(name);
        Mockito.doReturn(Optional.of(Collections.emptyMap())).when(spy).getOptionalValue(Mockito.eq(name), Mockito.<Converter<Map<String, String>>>any());
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> result = spy.getOptionalValues(name, keyConv, valConv, mapFactory);
        assertTrue(result.isPresent(), "Optional should be present even if the map is empty");
        assertTrue(result.get().isEmpty(), "Returned map must be empty");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_concurrentFactory_isRespected() {
        String name = "config.map.nonempty.concurrentFactory";
        Map<String, String> mapKeys = Map.of("1", "10", "2", "20");
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(mapKeys).when(spy).getMapKeys(name);
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<Integer> valConv = Integer::valueOf;
        IntFunction<Map<Integer, Integer>> mapFactory = size -> new ConcurrentHashMap<>(size);
        Map<Integer, Integer> expected = Map.of(1, 10, 2, 20);
        Mockito.doReturn(expected).when(spy).getValues(name, keyConv, valConv, mapFactory);
        Optional<Map<Integer, Integer>> result = spy.getOptionalValues(name, keyConv, valConv, mapFactory);
        assertTrue(result.isPresent(), "Optional must be present");
        assertEquals(expected, result.get(), "Map content mismatch");
        assertTrue(result.get() instanceof ConcurrentHashMap, "Returned map must be a ConcurrentHashMap");
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_keyConverterThrows_propagatesException() {
        String name = "config.map.badkey";
        Map<String, String> mapKeys = Map.of("bad", "1");
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(mapKeys).when(spy).getMapKeys(name);
        Converter<Integer> badKeyConv = s -> {
            throw new NumberFormatException("invalid key");
        };
        Converter<Integer> valConv = Integer::valueOf;
        IntFunction<Map<Integer, Integer>> mapFactory = HashMap::new;
        // No need to stub getValues – the exception will be thrown before it is called
        assertThrows(NumberFormatException.class, () -> spy.getOptionalValues(name, badKeyConv, valConv, mapFactory));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_valueConverterThrows_propagatesException() {
        String name = "config.map.badvalue";
        Map<String, String> mapKeys = Map.of("k", "bad");
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(mapKeys).when(spy).getMapKeys(name);
        Converter<String> keyConv = s -> s;
        Converter<Integer> badValConv = s -> {
            throw new IllegalArgumentException("invalid value");
        };
        IntFunction<Map<String, Integer>> mapFactory = HashMap::new;
        assertThrows(IllegalArgumentException.class, () -> spy.getOptionalValues(name, keyConv, badValConv, mapFactory));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_mapFactoryThrows_propagatesException() {
        String name = "config.map.factoryError";
        Map<String, String> mapKeys = Map.of("k1", "v1");
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(mapKeys).when(spy).getMapKeys(name);
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        IntFunction<Map<String, String>> badFactory = size -> {
            throw new RuntimeException("factory failure");
        };
        assertThrows(RuntimeException.class, () -> spy.getOptionalValues(name, keyConv, valConv, badFactory));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_mapFactoryReturnsNull_throwsNPE() {
        String name = "config.map.factoryNull";
        Map<String, String> mapKeys = Map.of("k1", "v1");
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(mapKeys).when(spy).getMapKeys(name);
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        IntFunction<Map<String, String>> nullFactory = size -> null;
        assertThrows(NullPointerException.class, () -> spy.getOptionalValues(name, keyConv, valConv, nullFactory));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_unmodifiableMapFactory_throwsUnsupportedOperationException() {
        String name = "config.map.unmodifiable";
        Map<String, String> mapKeys = Map.of("k1", "v1");
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(mapKeys).when(spy).getMapKeys(name);
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        IntFunction<Map<String, String>> unmodFactory = size -> Collections.unmodifiableMap(new HashMap<>());
        // The internal getValues will try to put entries into the map and fail
        assertThrows(UnsupportedOperationException.class, () -> spy.getOptionalValues(name, keyConv, valConv, unmodFactory));
    }

    /* ---------------------------------------------------------------------- */
    @Test
    void getOptionalValues_emptyName_throwsIllegalArgumentException() {
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("", keyConv, valConv, mapFactory));
    }
}