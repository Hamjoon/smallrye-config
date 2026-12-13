package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.*;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_5_Test {

    /* -----------------------------------------------------------------
     * Helper to create a simple {@link ConfigSource} from key/value pairs.
     * ----------------------------------------------------------------- */
    private static ConfigSource config(Object... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments expected (key/value pairs)");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(String.valueOf(keyValues[i]), String.valueOf(keyValues[i + 1]));
        }
        // Minimal ConfigSource implementation backed by the map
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
                // Default ordinal for test sources
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    /**
     * Verify that an un‑indexed comma‑separated property is converted correctly
     * using a supplied {@link Converter} and {@link IntFunction} collection factory.
     */
    @Test
    void getValues_unindexedProperty_withConverterAndFactory() {
        // given – a config containing a simple CSV property
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "10,20,30")).build();
        // when – we request the values using a Converter<Integer> and a List factory
        Converter<Integer> intConverter = config.getConverter(Integer.class).get();
        IntFunction<List<Integer>> listFactory = size -> new ArrayList<>(size);
        List<Integer> result = config.getValues("my.list", intConverter, listFactory);
        // then – the list should contain the converted integers in order
        assertEquals(List.of(10, 20, 30), result);
    }

    /**
     * Verify that when an un‑indexed property is missing, the method falls back to
     * indexed properties and returns the collected values.
     */
    @Test
    void getValues_indexedFallback_withConverterAndFactory() {
        // given – a config that only defines indexed entries
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop.1", "alpha", "my.prop.2", "beta", "my.prop.3", "gamma")).build();
        // when – we request the values using a String converter and a List factory
        Converter<String> stringConverter = config.getConverter(String.class).get();
        IntFunction<List<String>> listFactory = size -> new ArrayList<>(size);
        List<String> result = config.getValues("my.prop", stringConverter, listFactory);
        // then – the list should contain the indexed values in index order
        assertEquals(List.of("alpha", "beta", "gamma"), result);
    }

    /**
     * Verify that a {@link NoSuchElementException} is thrown when neither an
     * un‑indexed nor indexed representation of the property exists.
     */
    @Test
    void getValues_missingProperty_throwsNoSuchElementException() {
        // given – an empty configuration
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // when / then – requesting values for a non‑existent property fails
        Converter<String> stringConverter = config.getConverter(String.class).get();
        IntFunction<List<String>> listFactory = size -> new ArrayList<>(size);
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent", stringConverter, listFactory));
    }

    /* -------------------------------------------------------------
     *  1. Normal retrieval (no exception)
     * ------------------------------------------------------------- */
    @Test
    void getValues_normalRetrieval_noException() {
        // given – a spy that returns a pre‑converted collection from getValue()
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        List<String> raw = List.of("SERVER1", "SERVER2");
        doReturn(raw).when(config).getValue(eq("app.servers"), any(Converter.class));
        // when – we request the values using an upper‑casing converter
        Converter<String> toUpper = String::toUpperCase;
        IntFunction<List<String>> factory = ArrayList::new;
        List<String> result = config.getValues("app.servers", toUpper, factory);
        // then – the result is the collection returned by the stub
        assertEquals(List.of("SERVER1", "SERVER2"), result);
    }

    /* -------------------------------------------------------------
     *  2. Indexed fallback (NoSuchElementException)
     * ------------------------------------------------------------- */
    @Test
    void getValues_indexedFallback_noException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        // getValue throws NoSuchElementException to trigger the fallback
        doThrow(new NoSuchElementException()).when(config).getValue(eq("app.ports"), any(Converter.class));
        // indexed fallback returns a HashSet with the expected values
        Set<Integer> indexed = new HashSet<>(Set.of(8080, 8443));
        doReturn(indexed).when(config).getIndexedValues(eq("app.ports"), any(Converter.class), any());
        Converter<Integer> intConv = Integer::valueOf;
        IntFunction<Set<Integer>> factory = HashSet::new;
        Set<Integer> result = config.getValues("app.ports", intConv, factory);
        assertEquals(indexed, result);
    }

    /* -------------------------------------------------------------
     *  3. Converter edge – null conversion
     * ------------------------------------------------------------- */
    @Test
    void getValues_converterReturnsNull_entriesPreserved() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        // getValue returns a list with a single raw value
        List<String> raw = List.of("anything");
        doReturn(raw).when(config).getValue(eq("app.empty"), any(Converter.class));
        // converter that always returns null
        Converter<String> nullConv = s -> null;
        IntFunction<List<String>> factory = ArrayList::new;
        List<String> result = config.getValues("app.empty", nullConv, factory);
        assertEquals(1, result.size());
        assertNull(result.get(0));
    }

    /* -------------------------------------------------------------
     *  4. Collection factory variation – concrete type check
     * ------------------------------------------------------------- */
    @Test
    void getValues_collectionFactoryVariation_returnsLinkedList() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.flags", "true,false,true")).build();
        Converter<Boolean> boolConv = Boolean::valueOf;
        IntFunction<LinkedList<Boolean>> factory = size -> new LinkedList<>();
        LinkedList<Boolean> result = config.getValues("app.flags", boolConv, factory);
        assertTrue(result instanceof LinkedList);
        assertEquals(List.of(true, false, true), result);
    }

    /* -------------------------------------------------------------
     *  5. Null argument validation – name
     * ------------------------------------------------------------- */
    @Test
    void getValues_nullName_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> conv = String::trim;
        IntFunction<List<String>> factory = ArrayList::new;
        assertThrows(NullPointerException.class, () -> config.getValues(null, conv, factory));
    }

    /* -------------------------------------------------------------
     *  6. Null argument validation – converter
     * ------------------------------------------------------------- */
    @Test
    void getValues_nullConverter_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        IntFunction<List<String>> factory = ArrayList::new;
        assertThrows(NullPointerException.class, () -> config.getValues("app.prop", (Converter<String>) null, factory));
    }

    /* -------------------------------------------------------------
     *  7. Null argument validation – collectionFactory
     * ------------------------------------------------------------- */
    @Test
    void getValues_nullFactory_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> conv = String::valueOf;
        assertThrows(NullPointerException.class, () -> config.getValues("app.prop", conv, (IntFunction<List<String>>) null));
    }

    /* -------------------------------------------------------------
     *  8. Indexed fallback returns empty collection
     * ------------------------------------------------------------- */
    @Test
    void getValues_indexedFallbackReturnsEmptyCollection() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        doThrow(new NoSuchElementException()).when(config).getValue(eq("app.missing"), any(Converter.class));
        doReturn(Collections.emptySet()).when(config).getIndexedValues(eq("app.missing"), any(Converter.class), any());
        Converter<Integer> intConv = Integer::valueOf;
        IntFunction<Set<Integer>> factory = HashSet::new;
        Set<Integer> result = config.getValues("app.missing", intConv, factory);
        assertTrue(result.isEmpty());
    }

    /* -------------------------------------------------------------
     *  9. Factory size argument verification
     * ------------------------------------------------------------- */
    @Test
    void getValues_factoryReceivesExactSize() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.numbers", "1,2,3,4")).build();
        AtomicInteger receivedSize = new AtomicInteger(-1);
        IntFunction<List<Integer>> factory = size -> {
            receivedSize.set(size);
            return new ArrayList<>(size);
        };
        List<Integer> result = config.getValues("app.numbers", Integer::valueOf, factory);
        assertEquals(4, receivedSize.get(), "Factory should receive the exact number of elements");
        assertEquals(List.of(1, 2, 3, 4), result);
    }

    /* -------------------------------------------------------------
     * 10. Non‑NoSuchElementException propagation
     * ------------------------------------------------------------- */
    @Test
    void getValues_nonNoSuchElementException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        doThrow(new IllegalStateException("boom")).when(config).getValue(eq("app.broken"), any(Converter.class));
        Converter<String> conv = String::toUpperCase;
        IntFunction<List<String>> factory = ArrayList::new;
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getValues("app.broken", conv, factory));
        assertEquals("boom", ex.getMessage());
    }

    /* -------------------------------------------------------------
     * 11. Converter throws exception for a raw value
     * ------------------------------------------------------------- */
    @Test
    void getValues_converterThrowsException_bubblesUp() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.mixed", "10,bad,30")).build();
        Converter<Integer> conv = s -> {
            if ("bad".equals(s)) {
                throw new NumberFormatException("bad value");
            }
            return Integer.valueOf(s);
        };
        IntFunction<List<Integer>> factory = ArrayList::new;
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> config.getValues("app.mixed", conv, factory));
        assertEquals("bad value", ex.getMessage());
    }

    /* -------------------------------------------------------------
     * 12. Order preservation with List factory
     * ------------------------------------------------------------- */
    @Test
    void getValues_orderPreservedWithListFactory() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.ordered", "first,second,third")).build();
        Converter<String> conv = String::toUpperCase;
        IntFunction<List<String>> factory = ArrayList::new;
        List<String> result = config.getValues("app.ordered", conv, factory);
        assertEquals(List.of("FIRST", "SECOND", "THIRD"), result);
    }

    /* -------------------------------------------------------------
     * 13. Factory throws exception during collection creation
     * ------------------------------------------------------------- */
    @Test
    void getValues_factoryThrowsException_propagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.errorFactory", "a,b")).build();
        Converter<String> conv = String::toUpperCase;
        IntFunction<List<String>> badFactory = size -> {
            throw new IllegalStateException("factory failure");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getValues("app.errorFactory", conv, badFactory));
        assertEquals("factory failure", ex.getMessage());
    }

    /* -------------------------------------------------------------
     * 14. Indexed fallback throws exception
     * ------------------------------------------------------------- */
    @Test
    void getValues_indexedFallbackThrowsException_propagates() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        doThrow(new NoSuchElementException()).when(config).getValue(eq("app.fallbackError"), any(Converter.class));
        doThrow(new IllegalArgumentException("bad indexed")).when(config).getIndexedValues(eq("app.fallbackError"), any(Converter.class), any());
        Converter<Integer> conv = Integer::valueOf;
        IntFunction<Set<Integer>> factory = HashSet::new;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getValues("app.fallbackError", conv, factory));
        assertEquals("bad indexed", ex.getMessage());
    }

    /* -------------------------------------------------------------
     * 15. Indexed fallback returns null collection
     * ------------------------------------------------------------- */
    @Test
    void getValues_indexedFallbackReturnsNull_throwsNullPointerException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        doThrow(new NoSuchElementException()).when(config).getValue(eq("app.nullIndexed"), any(Converter.class));
        doReturn(null).when(config).getIndexedValues(eq("app.nullIndexed"), any(Converter.class), any());
        Converter<String> conv = String::trim;
        IntFunction<List<String>> factory = ArrayList::new;
        assertThrows(NullPointerException.class, () -> config.getValues("app.nullIndexed", conv, factory));
    }

    /* -------------------------------------------------------------
     * 16. Collection factory returns null
     * ------------------------------------------------------------- */
    @Test
    void getValues_factoryReturnsNull_throwsNullPointerException() {
        SmallRyeConfig config = spy(new SmallRyeConfigBuilder().build());
        // let getValue return raw strings so that the collection converter is exercised
        List<String> raw = List.of("x", "y");
        doReturn(raw).when(config).getValue(eq("app.nullFactoryResult"), any(Converter.class));
        Converter<String> conv = String::valueOf;
        IntFunction<List<String>> nullFactory = size -> null;
        assertThrows(NullPointerException.class, () -> config.getValues("app.nullFactoryResult", conv, nullFactory));
    }
}
