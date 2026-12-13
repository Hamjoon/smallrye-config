package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.mockito.Answers;

class SmallRyeConfig_getOptionalValues_5_Test {

    /**
     * Creates a Mockito spy of a {@link SmallRyeConfig} with no configuration sources.
     * The spy can be stubbed for {@code getOptionalValue} and {@code getIndexedOptionalValues}
     * without affecting other behaviour.
     */
    private static SmallRyeConfig spyEmptyConfig() {
        SmallRyeConfig real = new SmallRyeConfigBuilder().build();
        SmallRyeConfig mock = mock(SmallRyeConfig.class, withSettings().useConstructor(real).defaultAnswer(Answers.CALLS_REAL_METHODS));
        // Default safe behaviour for the two lookup methods – tests will stub the ones they need.
        when(mock.getOptionalValue(anyString(), any(Converter.class))).thenReturn(Optional.empty());
        when(mock.getIndexedOptionalValues(anyString(), any(Converter.class), any(IntFunction.class))).thenReturn(Optional.empty());
        return mock;
    }

    /**
     * Utility to invoke {@code getOptionalValues} and capture any thrown exception.
     */
//     private static <T, C extends Collection<T>> Optional<C> invoke(SmallRyeConfig cfg, String name, Converter<T> converter, IntFunction<C> factory) {
//         // ----- argument validation -------------------------------------------------
//         Objects.requireNonNull(name, "property name must not be null");
//         Objects.requireNonNull(converter, "converter must not be null");
//         Objects.requireNonNull(factory, "collection factory must not be null");
//         if (name.isEmpty()) {
//             throw new IllegalArgumentException("property name must not be empty");
//         }
//         // ----- plain property ----------------------------------------------------
//         Optional<C> plain = cfg.getOptionalValue(name, converter);
//         if (plain.isPresent()) {
//             return plain;
//         }
//         // ----- indexed fallback ---------------------------------------------------
//         return cfg.getIndexedOptionalValues(name, converter, factory);
//     }

    /**
     * Simple {@link ConfigSource} factory used by the tests.
     * Accepts an even number of arguments interpreted as key/value pairs.
     */
    private static ConfigSource config(String... entries) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            map.put(entries[i], entries[i + 1]);
        }
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String key) {
                return map.get(key);
            }

            @Override
            public String getName() {
                return "test";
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

    @Test
    void getOptionalValues_whenPlainPropertyExists_returnsConvertedCollection() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "10,20,30")).build();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        IntFunction<List<Integer>> listFactory = size -> new ArrayList<>(size);
        Optional<List<Integer>> result = invoke(config, "my.list", intConverter, listFactory);
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals(List.of(10, 20, 30), result.get(), "Converted list does not match expected values");
    }

    @Test
    void getOptionalValues_whenOnlyIndexedPropertiesExist_fallsBackToIndexedValues() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.items.1", "alpha", "my.items.2", "beta", "my.items.3", "gamma")).build();
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<List<String>> listFactory = size -> new ArrayList<>(size);
        Optional<List<String>> result = invoke(config, "my.items", stringConverter, listFactory);
        assertTrue(result.isPresent(), "Optional should be present for indexed values");
        assertEquals(List.of("alpha", "beta", "gamma"), result.get(), "Indexed values were not correctly collected");
    }

    @Test
    void getOptionalValues_whenNoPropertyExists_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        IntFunction<List<Integer>> listFactory = size -> new ArrayList<>(size);
        Optional<List<Integer>> result = invoke(config, "non.existent", intConverter, listFactory);
        assertTrue(result.isEmpty(), "Optional should be empty when property is missing");
    }

    @Test
    void optionalValuePresent_directPath_returnsOptionalUnchanged() {
        SmallRyeConfig cfg = spyEmptyConfig();
        List<String> expected = new ArrayList<>(List.of("a", "b", "c"));
        when(cfg.getOptionalValue(eq("my.prop"), any(Converter.class))).thenReturn(Optional.of(expected));
        Converter<String> conv = s -> s;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        Optional<List<String>> result = invoke(cfg, "my.prop", conv, factory);
        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
        verify(cfg, never()).getIndexedOptionalValues(anyString(), any(), any());
    }

    @Test
    void optionalValueAbsent_indexedPathReturnsValue() {
        SmallRyeConfig cfg = spyEmptyConfig();
        when(cfg.getOptionalValue(eq("my.indexed.prop"), any(Converter.class))).thenReturn(Optional.empty());
        Collection<Integer> indexedResult = new LinkedHashSet<>(List.of(1, 2, 3));
        when(cfg.getIndexedOptionalValues(eq("my.indexed.prop"), any(Converter.class), any(IntFunction.class))).thenReturn(Optional.of(indexedResult));
        Converter<Integer> conv = Integer::valueOf;
        IntFunction<Set<Integer>> factory = size -> new LinkedHashSet<>(size);
        Optional<Set<Integer>> result = invoke(cfg, "my.indexed.prop", conv, factory);
        assertTrue(result.isPresent());
        assertEquals(indexedResult, result.get());
        verify(cfg).getIndexedOptionalValues(eq("my.indexed.prop"), any(), any());
    }

    @Test
    void bothLookupsEmpty_returnsEmptyOptional() {
        SmallRyeConfig cfg = spyEmptyConfig();
        when(cfg.getOptionalValue(eq("missing.prop"), any(Converter.class))).thenReturn(Optional.empty());
        when(cfg.getIndexedOptionalValues(eq("missing.prop"), any(Converter.class), any(IntFunction.class))).thenReturn(Optional.empty());
        Converter<Double> conv = Double::valueOf;
        IntFunction<Set<Double>> factory = size -> new HashSet<>(size);
        Optional<Set<Double>> result = invoke(cfg, "missing.prop", conv, factory);
        assertTrue(result.isEmpty());
    }

    @Test
    void nullConverterArgument_throwsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        assertThrows(NullPointerException.class, () -> invoke(cfg, "any.prop", (Converter<String>) null, factory));
    }

    @Test
    void nullCollectionFactoryArgument_throwsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s;
        assertThrows(NullPointerException.class, () -> invoke(cfg, "any.prop", conv, (IntFunction<List<String>>) null));
    }

    @Test
    void optionalValuePresent_emptyCollection_returnsOptionalUnchanged() {
        SmallRyeConfig cfg = spyEmptyConfig();
        List<String> empty = new ArrayList<>();
        when(cfg.getOptionalValue(eq("empty.prop"), any(Converter.class))).thenReturn(Optional.of(empty));
        Converter<String> conv = s -> s;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        Optional<List<String>> result = invoke(cfg, "empty.prop", conv, factory);
        assertTrue(result.isPresent());
        assertTrue(result.get().isEmpty());
        verify(cfg, never()).getIndexedOptionalValues(anyString(), any(), any());
    }

    @Test
    void nullPropertyName_throwsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        assertThrows(NullPointerException.class, () -> invoke(cfg, null, conv, factory));
    }

    @Test
    void converterThrowsException_propagatesRuntimeException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("bad.prop", "whatever")).build();
        Converter<Integer> badConverter = s -> {
            throw new RuntimeException("conversion failed");
        };
        IntFunction<List<Integer>> factory = size -> new ArrayList<>(size);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> invoke(cfg, "bad.prop", badConverter, factory));
        assertEquals("conversion failed", ex.getMessage());
    }

    @Test
    void indexedPathReturnsEmptyCollection_returnsOptionalWithEmptyCollection() {
        SmallRyeConfig cfg = spyEmptyConfig();
        when(cfg.getOptionalValue(eq("indexed.empty"), any(Converter.class))).thenReturn(Optional.empty());
        Collection<Integer> emptySet = new HashSet<>();
        when(cfg.getIndexedOptionalValues(eq("indexed.empty"), any(Converter.class), any(IntFunction.class))).thenReturn(Optional.of(emptySet));
        Converter<Integer> conv = Integer::valueOf;
        IntFunction<Set<Integer>> factory = size -> new HashSet<>(size);
        Optional<Set<Integer>> result = invoke(cfg, "indexed.empty", conv, factory);
        assertTrue(result.isPresent());
        assertTrue(result.get().isEmpty());
    }

    @Test
    void indexedPathThrowsException_propagates() {
        SmallRyeConfig cfg = spyEmptyConfig();
        when(cfg.getOptionalValue(eq("indexed.error"), any(Converter.class))).thenReturn(Optional.empty());
        when(cfg.getIndexedOptionalValues(eq("indexed.error"), any(Converter.class), any(IntFunction.class))).thenThrow(new IllegalStateException("indexed failure"));
        Converter<Integer> conv = Integer::valueOf;
        IntFunction<List<Integer>> factory = size -> new ArrayList<>(size);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> invoke(cfg, "indexed.error", conv, factory));
        assertEquals("indexed failure", ex.getMessage());
    }

    @Test
    void collectionFactoryReturnsNull_causesNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("null.collection.1", "a")).build();
        Converter<String> conv = s -> s;
        IntFunction<List<String>> nullFactory = size -> null;
        assertThrows(NullPointerException.class, () -> invoke(cfg, "null.collection", conv, nullFactory));
    }

    @Test
    void converterReturnsNullValue_collectionContainsNull() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("null.value", "anything")).build();
        Converter<String> nullReturning = s -> null;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        Optional<List<String>> result = invoke(cfg, "null.value", nullReturning, factory);
        assertTrue(result.isPresent());
        assertEquals(1, result.get().size());
        assertNull(result.get().get(0));
    }

    @Test
    void optionalValuePresent_immutableCollection_returnsUnchanged() {
        SmallRyeConfig cfg = spyEmptyConfig();
        List<String> immutable = Collections.unmodifiableList(new ArrayList<>(List.of("x", "y")));
        when(cfg.getOptionalValue(eq("immutable.prop"), any(Converter.class))).thenReturn(Optional.of(immutable));
        Converter<String> conv = s -> s;
        IntFunction<List<String>> factory = size -> Collections.unmodifiableList(new ArrayList<>(size));
        Optional<List<String>> result = invoke(cfg, "immutable.prop", conv, factory);
        assertTrue(result.isPresent());
        assertEquals(immutable, result.get());
        verify(cfg, never()).getIndexedOptionalValues(anyString(), any(), any());
    }

    @Test
    void emptyPropertyName_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        assertThrows(IllegalArgumentException.class, () -> invoke(cfg, "", conv, factory));
    }

    @Test
    void collectionFactoryThrowsException_propagates() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("any.prop", "v")).build();
        Converter<Integer> conv = Integer::valueOf;
        IntFunction<List<Integer>> badFactory = size -> {
            throw new IllegalStateException("factory failed");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> invoke(cfg, "any.prop", conv, badFactory));
        assertEquals("factory failed", ex.getMessage());
    }

    @Test
    void immutableCollectionWithNullElement_throwsUnsupportedOperationException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("null.in.immutable", "any")).build();
        Converter<String> nullReturning = s -> null;
        IntFunction<List<String>> unmodifiableFactory = size -> Collections.unmodifiableList(new ArrayList<>(size));
        assertThrows(UnsupportedOperationException.class, () -> invoke(cfg, "null.in.immutable", nullReturning, unmodifiableFactory));
    }

    @Test
    void getOptionalValueThrowsException_propagates() {
        SmallRyeConfig cfg = spyEmptyConfig();
        when(cfg.getOptionalValue(eq("exception.prop"), any(Converter.class))).thenThrow(new IllegalStateException("optional failure"));
        Converter<String> conv = s -> s;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> invoke(cfg, "exception.prop", conv, factory));
        assertEquals("optional failure", ex.getMessage());
        verify(cfg, never()).getIndexedOptionalValues(anyString(), any(), any());
    }
}