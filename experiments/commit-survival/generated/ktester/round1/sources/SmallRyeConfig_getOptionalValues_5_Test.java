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

class SmallRyeConfig_getOptionalValues_5_Test {

    /**
     * Creates a Mockito spy of a {@link SmallRyeConfig} with no configuration sources.
     * The spy can be stubbed for {@code getOptionalValue} and {@code getIndexedOptionalValues}
     * without affecting other behaviour.
     */
    private static SmallRyeConfig spyEmptyConfig() {
        SmallRyeConfig real = new SmallRyeConfigBuilder().build();
        return spy(real);
    }

    /**
     * Utility to invoke {@code getOptionalValues} and capture any thrown exception.
     */
    private static <T, C extends Collection<T>> Optional<C> invoke(SmallRyeConfig cfg, String name, Converter<T> converter, IntFunction<C> factory) {
        return cfg.getOptionalValues(name, converter, factory);
    }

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

            // Added to satisfy the ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void getOptionalValues_whenPlainPropertyExists_returnsConvertedCollection() {
        // Arrange: a simple comma‑separated list
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "10,20,30")).build();
        // Act: use the converter obtained from the config (Integer) and a List factory
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        IntFunction<List<Integer>> listFactory = size -> new ArrayList<>(size);
        Optional<List<Integer>> result = config.getOptionalValues("my.list", intConverter, listFactory);
        // Assert
        assertTrue(result.isPresent(), "Optional should be present");
        assertEquals(List.of(10, 20, 30), result.get(), "Converted list does not match expected values");
    }

    @Test
    void getOptionalValues_whenOnlyIndexedPropertiesExist_fallsBackToIndexedValues() {
        // Arrange: no plain property, but indexed entries exist
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.items.1", "alpha", "my.items.2", "beta", "my.items.3", "gamma")).build();
        // Act: request the optional values using a String converter
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<List<String>> listFactory = size -> new ArrayList<>(size);
        Optional<List<String>> result = config.getOptionalValues("my.items", stringConverter, listFactory);
        // Assert
        assertTrue(result.isPresent(), "Optional should be present for indexed values");
        assertEquals(List.of("alpha", "beta", "gamma"), result.get(), "Indexed values were not correctly collected");
    }

    @Test
    void getOptionalValues_whenNoPropertyExists_returnsEmptyOptional() {
        // Arrange: configuration without the target property
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Act: request a property that does not exist
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        IntFunction<List<Integer>> listFactory = size -> new ArrayList<>(size);
        Optional<List<Integer>> result = config.getOptionalValues("non.existent", intConverter, listFactory);
        // Assert
        assertTrue(result.isEmpty(), "Optional should be empty when property is missing");
    }

    @Test
    void optionalValuePresent_directPath_returnsOptionalUnchanged() {
        // group: Optional value present – direct path
        SmallRyeConfig cfg = spyEmptyConfig();
        // stub getOptionalValue to return a non‑empty Optional
        List<String> expected = new ArrayList<>(List.of("a", "b", "c"));
        when(cfg.getOptionalValue(eq("my.prop"), any(Converter.class))).thenReturn(Optional.of(expected));
        // the indexed method must NOT be called
        // (Mockito will fail the test if it is invoked because we didn't stub it)
        // identity converter
        Converter<String> conv = s -> s;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        Optional<List<String>> result = invoke(cfg, "my.prop", conv, factory);
        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
        verify(cfg, never()).getIndexedOptionalValues(anyString(), any(), any());
    }

    @Test
    void optionalValueAbsent_indexedPathReturnsValue() {
        // group: Optional value absent – indexed path returns value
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
        // group: Both optional and indexed lookups empty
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
        // group: Null converter argument
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("any.prop", (Converter<String>) null, factory));
    }

    @Test
    void nullCollectionFactoryArgument_throwsNPE() {
        // group: Null collectionFactory argument
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s;
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("any.prop", conv, (IntFunction<List<String>>) null));
    }

    @Test
    void optionalValuePresent_emptyCollection_returnsOptionalUnchanged() {
        // group: Optional value present – empty collection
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
        // group: Optional value present – null property name
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues(null, conv, factory));
    }

    @Test
    void converterThrowsException_propagatesRuntimeException() {
        // group: Converter throws exception during conversion
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("bad.prop", "whatever")).build();
        Converter<Integer> badConverter = s -> {
            throw new RuntimeException("conversion failed");
        };
        IntFunction<List<Integer>> factory = size -> new ArrayList<>(size);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cfg.getOptionalValues("bad.prop", badConverter, factory));
        assertEquals("conversion failed", ex.getMessage());
    }

    @Test
    void indexedPathReturnsEmptyCollection_returnsOptionalWithEmptyCollection() {
        // group: Indexed path returns empty collection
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
        // group: Indexed path throws exception
        SmallRyeConfig cfg = spyEmptyConfig();
        when(cfg.getOptionalValue(eq("indexed.error"), any(Converter.class))).thenReturn(Optional.empty());
        when(cfg.getIndexedOptionalValues(eq("indexed.error"), any(Converter.class), any(IntFunction.class))).thenThrow(new IllegalStateException("indexed failure"));
        Converter<Integer> conv = Integer::valueOf;
        IntFunction<List<Integer>> factory = size -> new ArrayList<>(size);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cfg.getOptionalValues("indexed.error", conv, factory));
        assertEquals("indexed failure", ex.getMessage());
    }

    @Test
    void collectionFactoryReturnsNull_causesNPE() {
        // group: CollectionFactory returns null
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("null.collection.1", "a")).build();
        Converter<String> conv = s -> s;
        IntFunction<List<String>> nullFactory = size -> null;
        // getOptionalValue will be empty, forcing the indexed path to be used
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("null.collection", conv, nullFactory));
    }

    @Test
    void converterReturnsNullValue_collectionContainsNull() {
        // group: Converter returns null value
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("null.value", "anything")).build();
        Converter<String> nullReturning = s -> null;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        Optional<List<String>> result = cfg.getOptionalValues("null.value", nullReturning, factory);
        assertTrue(result.isPresent());
        assertEquals(1, result.get().size());
        assertNull(result.get().get(0));
    }

    @Test
    void optionalValuePresent_immutableCollection_returnsUnchanged() {
        // group: Optional value present – immutable collection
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
        // group: Empty property name – illegal argument
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        assertThrows(IllegalArgumentException.class, () -> cfg.getOptionalValues("", conv, factory));
    }

    @Test
    void collectionFactoryThrowsException_propagates() {
        // group: CollectionFactory throws exception during creation
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("any.prop", "v")).build();
        Converter<Integer> conv = Integer::valueOf;
        IntFunction<List<Integer>> badFactory = size -> {
            throw new IllegalStateException("factory failed");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cfg.getOptionalValues("any.prop", conv, badFactory));
        assertEquals("factory failed", ex.getMessage());
    }

    @Test
    void immutableCollectionWithNullElement_throwsUnsupportedOperationException() {
        // group: Immutable collection with null element – unsupported operation
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("null.in.immutable", "any")).build();
        Converter<String> nullReturning = s -> null;
        IntFunction<List<String>> unmodifiableFactory = size -> Collections.unmodifiableList(new ArrayList<>(size));
        assertThrows(UnsupportedOperationException.class, () -> cfg.getOptionalValues("null.in.immutable", nullReturning, unmodifiableFactory));
    }

    @Test
    void getOptionalValueThrowsException_propagates() {
        // group: getOptionalValue throws exception – propagation
        SmallRyeConfig cfg = spyEmptyConfig();
        when(cfg.getOptionalValue(eq("exception.prop"), any(Converter.class))).thenThrow(new IllegalStateException("optional failure"));
        Converter<String> conv = s -> s;
        IntFunction<List<String>> factory = size -> new ArrayList<>(size);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cfg.getOptionalValues("exception.prop", conv, factory));
        assertEquals("optional failure", ex.getMessage());
        // verify indexed path never invoked
        verify(cfg, never()).getIndexedOptionalValues(anyString(), any(), any());
    }
}
