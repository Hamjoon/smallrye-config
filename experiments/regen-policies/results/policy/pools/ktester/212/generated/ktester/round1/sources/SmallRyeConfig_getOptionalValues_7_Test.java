package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_7_Test {

    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(key, value);
            }

            @Override
            public String getValue(String propertyName) {
                return key.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                // The test config source only knows about a single property.
                return Collections.singleton(key);
            }
        };
    }

    @Test
    void getOptionalValues_whenMapKeysPresent_returnsConvertedMap() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.key1", "value1"), config("my.map.key2", "value2")).build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> result = config.getOptionalValues("my.map", stringConverter, stringConverter, mapFactory);
        assertTrue(result.isPresent(), "Optional should be present when keys exist");
        Map<String, String> map = result.get();
        assertEquals(2, map.size(), "Map should contain two entries");
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));
    }

    @Test
    void getOptionalValues_whenNoMapKeys_fallbackToLegacyConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map", "key1=value1,key2=value2")).build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> result = config.getOptionalValues("my.map", stringConverter, stringConverter, mapFactory);
        assertTrue(result.isPresent(), "Optional should be present for legacy map format");
        Map<String, String> map = result.get();
        assertEquals(2, map.size(), "Legacy map should contain two entries");
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));
    }

    @Test
    void emptyKeys_legacyConverterReturnsValue() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapKeys("my.map")).thenReturn(Collections.emptyMap());
        Map<Integer, String> expected = Map.of(1, "A", 2, "B");
        @SuppressWarnings("unchecked")
        Optional<Map<Integer, String>> legacyResult = Optional.of(expected);
        // Stub the legacy conversion that would be used when no indexed keys are present
        when(config.getOptionalValue(eq("my.map"), any(Converter.class))).thenReturn(legacyResult);
        Converter<Integer> keyConv = s -> Integer.valueOf(s);
        Converter<String> valConv = s -> s.toUpperCase();
        Optional<Map<Integer, String>> result = config.getOptionalValues("my.map", keyConv, valConv, size -> new HashMap<>());
        assertTrue(result.isPresent(), "Result must be present");
        assertEquals(expected, result.get(), "Returned map must match the legacy conversion");
    }

    @Test
    void emptyKeys_legacyConverterReturnsEmpty() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapKeys("missing.map")).thenReturn(Collections.emptyMap());
        // Stub the legacy conversion to return an empty Optional
        when(config.getOptionalValue(eq("missing.map"), any(Converter.class))).thenReturn(Optional.empty());
        Converter<String> identity = s -> s;
        Optional<Map<String, String>> result = config.getOptionalValues("missing.map", identity, identity, size -> new HashMap<>());
        assertTrue(result.isEmpty(), "Result should be empty when legacy conversion yields empty");
    }

    @Test
    void nonEmptyKeys_buildsMapFromIndexedEntries() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> rawKeys = Map.of("app.settings.timeout", "30", "app.settings.retries", "5");
        when(config.getMapKeys("app.settings")).thenReturn(rawKeys);
        Converter<String> keyConv = s -> s;
        Converter<Integer> valConv = Integer::valueOf;
        IntFunction<Map<String, Integer>> mapFactory = size -> new TreeMap<>();
        Optional<Map<String, Integer>> result = config.getOptionalValues("app.settings", keyConv, valConv, mapFactory);
        assertTrue(result.isPresent(), "Optional should contain a map");
        Map<String, Integer> expected = new TreeMap<>();
        expected.put("timeout", 30);
        expected.put("retries", 5);
        assertEquals(expected, result.get(), "Map values must be correctly converted and ordered");
        assertTrue(result.get() instanceof TreeMap, "Factory must produce a TreeMap");
    }

    @Test
    void nullName_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, conv, conv, HashMap::new));
    }

    @Test
    void nullKeyConverter_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> valConv = s -> s;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("some.map", null, valConv, HashMap::new));
    }

    @Test
    void nullValueConverter_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> keyConv = s -> s;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("some.map", keyConv, null, HashMap::new));
    }

    @Test
    void nullMapFactory_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("some.map", keyConv, valConv, null));
    }

    @Test
    void keyConversionFailure_propagatesNumberFormatException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("app.settings.timeout", "30");
        when(config.getMapKeys("app.settings")).thenReturn(raw);
        Converter<Integer> badKeyConv = s -> Integer.valueOf(s);
        Converter<String> valConv = s -> s;
        assertThrows(NumberFormatException.class, () -> config.getOptionalValues("app.settings", badKeyConv, valConv, HashMap::new));
    }

    @Test
    void valueConversionFailure_propagatesNumberFormatException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("app.settings.high", "high");
        when(config.getMapKeys("app.settings")).thenReturn(raw);
        Converter<String> keyConv = s -> s;
        Converter<Integer> badValConv = s -> Integer.valueOf(s);
        assertThrows(NumberFormatException.class, () -> config.getOptionalValues("app.settings", keyConv, badValConv, HashMap::new));
    }

    @Test
    void mapFactoryReceivesCorrectSizeArgument() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("app.settings.timeout", "30", "app.settings.retries", "5");
        when(config.getMapKeys("app.settings")).thenReturn(raw);
        AtomicInteger observedSize = new AtomicInteger(-1);
        IntFunction<Map<String, String>> mapFactory = size -> {
            observedSize.set(size);
            return new HashMap<>();
        };
        Optional<Map<String, String>> result = config.getOptionalValues("app.settings", s -> s, s -> s, mapFactory);
        assertTrue(result.isPresent(), "Result must be present");
        assertEquals(2, observedSize.get(), "Factory size argument must equal number of entries");
    }

    @Test
    void customMapImplementationReturned() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("app.settings.timeout", "30", "app.settings.retries", "5");
        when(config.getMapKeys("app.settings")).thenReturn(raw);
        IntFunction<Map<String, String>> mapFactory = size -> new ConcurrentHashMap<>();
        Optional<Map<String, String>> result = config.getOptionalValues("app.settings", s -> s, s -> s, mapFactory);
        assertTrue(result.isPresent(), "Result must be present");
        assertTrue(result.get() instanceof ConcurrentHashMap, "Returned map must be a ConcurrentHashMap");
        assertEquals("30", result.get().get("timeout"));
        assertEquals("5", result.get().get("retries"));
    }

    @Test
    void duplicateKeys_lastWins() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("duplicate.keys.key1", "value1", "duplicate.keys.key2", "value2");
        when(config.getMapKeys("duplicate.keys")).thenReturn(raw);
        Converter<String> dupKeyConv = s -> "dup";
        Converter<String> valConv = s -> s;
        Optional<Map<String, String>> result = config.getOptionalValues("duplicate.keys", dupKeyConv, valConv, HashMap::new);
        assertTrue(result.isPresent(), "Result must be present");
        Map<String, String> expected = Map.of("dup", "value2");
        assertEquals(expected, result.get(), "Duplicate keys must be resolved with the last value");
    }

    @Test
    void emptyRawValue_isHandledCorrectly() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("empty.value.map.empty", "");
        when(config.getMapKeys("empty.value.map")).thenReturn(raw);
        Converter<String> keyConv = s -> s;
        Converter<String> valConv = s -> s == null ? "<null>" : s;
        Optional<Map<String, String>> result = config.getOptionalValues("empty.value.map", keyConv, valConv, HashMap::new);
        assertTrue(result.isPresent(), "Result must be present");
        assertEquals("", result.get().get("empty"));
    }

    @Test
    void emptyNameString_throwsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s;
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("", conv, conv, HashMap::new));
    }

    @Test
    void mapFactoryReturnsNull_throwsNullPointerException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("app.settings.timeout", "30");
        when(config.getMapKeys("app.settings")).thenReturn(raw);
        IntFunction<Map<String, String>> nullFactory = size -> null;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.settings", s -> s, s -> s, nullFactory));
    }

    @Test
    void mapFactoryThrowsRuntimeException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("app.settings.timeout", "30");
        when(config.getMapKeys("app.settings")).thenReturn(raw);
        IntFunction<Map<String, String>> badFactory = size -> {
            throw new IllegalStateException("factory failure");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getOptionalValues("app.settings", s -> s, s -> s, badFactory));
        assertEquals("factory failure", ex.getMessage());
    }

    @Test
    void immutableMapFromFactory_throwsUnsupportedOperationException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("app.settings.timeout", "30");
        when(config.getMapKeys("app.settings")).thenReturn(raw);
        IntFunction<Map<String, String>> immutableFactory = size -> Collections.unmodifiableMap(new HashMap<>());
        assertThrows(UnsupportedOperationException.class, () -> config.getOptionalValues("app.settings", s -> s, s -> s, immutableFactory));
    }

    @Test
    void concurrentHashMapNullKey_throwsNullPointerException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("app.settings.some", "value");
        when(config.getMapKeys("app.settings")).thenReturn(raw);
        Converter<String> nullKeyConv = s -> null;
        Converter<String> valConv = s -> s;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.settings", nullKeyConv, valConv, ConcurrentHashMap::new));
    }

    @Test
    void concurrentHashMapNullValue_throwsNullPointerException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("app.settings.some", "value");
        when(config.getMapKeys("app.settings")).thenReturn(raw);
        Converter<String> keyConv = s -> s;
        Converter<String> nullValConv = s -> null;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.settings", keyConv, nullValConv, ConcurrentHashMap::new));
    }

    @Test
    void keyConverterThrowsCustomException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("app.settings.some", "value");
        when(config.getMapKeys("app.settings")).thenReturn(raw);
        Converter<String> badKeyConv = s -> {
            throw new IllegalStateException("key error");
        };
        Converter<String> valConv = s -> s;
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getOptionalValues("app.settings", badKeyConv, valConv, HashMap::new));
        assertEquals("key error", ex.getMessage());
    }

    @Test
    void valueConverterThrowsCustomException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        Map<String, String> raw = Map.of("app.settings.some", "value");
        when(config.getMapKeys("app.settings")).thenReturn(raw);
        Converter<String> keyConv = s -> s;
        Converter<String> badValConv = s -> {
            throw new IllegalArgumentException("value error");
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("app.settings", keyConv, badValConv, HashMap::new));
        assertEquals("value error", ex.getMessage());
    }

    @Test
    void nullMapFactoryWhenKeysEmpty_throwsNullPointerException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        when(config.getMapKeys("missing.map")).thenReturn(Collections.emptyMap());
        // Force the legacy conversion to return a non‑empty map so that the null factory is used
        when(config.getOptionalValue(eq("missing.map"), any(Converter.class))).thenReturn(Optional.of(Map.of("k", "v")));
        Converter<String> conv = s -> s;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("missing.map", conv, conv, null));
    }
}
