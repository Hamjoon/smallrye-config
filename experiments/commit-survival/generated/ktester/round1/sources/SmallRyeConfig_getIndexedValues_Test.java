package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.stream.IntStream;
import org.mockito.Mockito;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Collection;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getIndexedValues_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * Build a config that contains a variety of indexed properties used by
         * several test cases.  Individual tests may add more properties or use
         * a spy to override {@code getIndexedProperties}.
         */
        config = new SmallRyeConfigBuilder().withSources(// Used by the basic "my.prop" tests
        config("my.prop.1", "one", "my.prop.2", "two", "my.prop.3", "three", // Single indexed property
        "my.list.0", "42", // Multiple indexed properties
        "servers.0", "host1", "servers.1", "host2", "servers.2", "host3", // Non‑consecutive indexes
        "gap.list.0", "a", "gap.list.2", "c", // Converter‑exception test
        "bad.values.0", "good", "bad.values.1", "boom", // Null‑values test
        "null.values.0", "x", "null.values.1", "y", // Numbers test
        "numbers.0", "1", "numbers.1", "2", "numbers.2", "3", // Immutable list test
        "immutable.list.0", "i0", // Collection that disallows nulls
        "maybe.0", "m0", "maybe.1", "m1")).build();
    }

    /**
     * Helper that creates a simple {@link ConfigSource} from an even‑length array of
     * {@code key, value, key, value, …} strings.
     */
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
                return "test-config-source";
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
     * Verify that {@code getIndexedValues} returns a collection containing the
     * values of the indexed properties in the order they appear.
     */
    @Test
    void getIndexedValues_shouldReturnAllIndexedValues() {
        // given
        Converter<String> stringConverter = value -> value;
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        // when
        List<String> result = config.getIndexedValues("my.prop", stringConverter, factory);
        // then
        assertEquals(List.of("one", "two", "three"), result);
    }

    /**
     * The {@code collectionFactory} receives the number of indexed properties as
     * its argument. This test ensures that the size argument is honoured.
     */
    @Test
    void getIndexedValues_collectionFactoryReceivesCorrectSize() {
        // given
        Converter<String> stringConverter = value -> value;
        final int[] receivedSize = new int[1];
        IntFunction<ArrayList<String>> trackingFactory = size -> {
            receivedSize[0] = size;
            return new ArrayList<>(size);
        };
        // when
        List<String> result = config.getIndexedValues("my.prop", stringConverter, trackingFactory);
        // then
        assertEquals(3, receivedSize[0], "Factory should receive the number of indexed properties");
        assertEquals(List.of("one", "two", "three"), result);
    }

    /**
     * When the supplied name does not correspond to any indexed property,
     * {@code getIndexedValues} must throw {@link NoSuchElementException}.
     */
    @Test
    void getIndexedValues_missingProperty_throwsException() {
        // given
        Converter<String> stringConverter = value -> value;
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        // when / then
        assertThrows(NoSuchElementException.class, () -> config.getIndexedValues("non.existent", stringConverter, factory));
    }

    /**
     * Verify that the method works with a different collection implementation
     * (e.g., {@link java.util.Collections#unmodifiableList(List)} via a custom
     * factory).
     */
    @Test
    void getIndexedValues_withCustomCollectionFactory() {
        // given
        Converter<String> stringConverter = value -> value;
        IntFunction<List<String>> factory = size -> Collections.unmodifiableList(new ArrayList<>(size));
        // when
        List<String> result = config.getIndexedValues("my.prop", stringConverter, factory);
        // then
        assertEquals(List.of("one", "two", "three"), result);
        assertThrows(UnsupportedOperationException.class, () -> result.add("four"));
    }

    @Test
    void emptyIndexedProperties_throwsNoSuchElementException() {
        // Spy to force an empty list from getIndexedProperties
        SmallRyeConfig spy = Mockito.spy(config);
        Mockito.doReturn(List.of()).when(spy).getIndexedProperties("my.prop");
        Converter<String> converter = s -> s;
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> spy.getIndexedValues("my.prop", converter, factory));
        assertTrue(ex.getMessage().contains("my.prop"));
    }

    @Test
    void singleIndexedProperty_successfulConversion() {
        Converter<Integer> converter = Integer::valueOf;
        IntFunction<ArrayList<Integer>> factory = size -> new ArrayList<>(size);
        List<Integer> result = config.getIndexedValues("my.list", converter, factory);
        assertEquals(List.of(42), result);
    }

    @Test
    void multipleIndexedProperties_orderPreservation() {
        Converter<String> converter = s -> s;
        IntFunction<LinkedList<String>> factory = size -> new LinkedList<>();
        List<String> result = config.getIndexedValues("servers", converter, factory);
        assertEquals(List.of("host1", "host2", "host3"), result);
    }

    @Test
    void collectionFactoryReceivesCorrectSize_hashSet() {
        Converter<String> converter = s -> s;
        final int[] sizeSeen = new int[1];
        IntFunction<HashSet<String>> factory = size -> {
            sizeSeen[0] = size;
            return new HashSet<>();
        };
        Collection<String> result = config.getIndexedValues("my.prop", converter, factory);
        assertEquals(3, sizeSeen[0]);
        assertEquals(new HashSet<>(List.of("one", "two", "three")), new HashSet<>(result));
    }

    @Test
    void converterIsAppliedToEachIndexedValue() {
        Converter<Integer> converter = s -> Integer.parseInt(s) * 2;
        IntFunction<ArrayList<Integer>> factory = size -> new ArrayList<>(size);
        List<Integer> result = config.getIndexedValues("numbers", converter, factory);
        assertEquals(List.of(2, 4, 6), result);
    }

    @Test
    void nullConverter_propagatesNullPointerException() {
        Converter<String> nullConverter = null;
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        assertThrows(NullPointerException.class, () -> config.getIndexedValues("my.prop", nullConverter, factory));
    }

    @Test
    void nullNameArgument_throwsNullPointerException() {
        Converter<String> converter = s -> s;
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        assertThrows(NullPointerException.class, () -> config.getIndexedValues(null, converter, factory));
    }

    @Test
    void emptyStringName_throwsNoSuchElementException() {
        Converter<String> converter = s -> s;
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> config.getIndexedValues("", converter, factory));
        assertTrue(ex.getMessage().contains("\"\""));
    }

    @Test
    void nonConsecutiveIndexes_preserveOrderAndSize() {
        Converter<String> converter = s -> s;
        IntFunction<ArrayList<String>> factory = size -> new ArrayList<>(size);
        List<String> result = config.getIndexedValues("gap.list", converter, factory);
        assertEquals(List.of("a", "c"), result);
    }

    @Test
    void converterThrowsRuntimeException_propagates() {
        Converter<String> converter = s -> {
            if (s.equals("boom")) {
                throw new IllegalArgumentException("boom!");
            }
            return s;
        };
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getIndexedValues("bad.values", converter, factory));
        assertEquals("boom!", ex.getMessage());
    }

    @Test
    void collectionFactoryReturnsNull_throwsNullPointerExceptionOnAdd() {
        Converter<String> converter = s -> s;
        // returns null
        IntFunction<ArrayList<String>> factory = size -> null;
        NullPointerException ex = assertThrows(NullPointerException.class, () -> config.getIndexedValues("my.prop", converter, factory));
        // The NPE is thrown when the method tries to call collection.add(...)
        assertNotNull(ex);
    }

    @Test
    void immutableCollectionReturnedByFactory_throwsUnsupportedOperationException() {
        Converter<String> converter = s -> s;
        // immutable
        IntFunction<List<String>> factory = size -> Collections.emptyList();
        assertThrows(UnsupportedOperationException.class, () -> config.getIndexedValues("my.prop", converter, factory));
    }

    @Test
    void converterReturnsNullValues_collectionContainsNulls() {
        // always returns null
        Converter<String> converter = s -> null;
        IntFunction<ArrayList<String>> factory = size -> new ArrayList<>(size);
        List<String> result = config.getIndexedValues("null.values", converter, factory);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(v -> v == null));
    }

    @Test
    void largeNumberOfIndexedProperties_preservesOrderAndSize() {
        // Build a config with 1000 indexed entries
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder tmp = builder;
        for (int i = 0; i < 1000; i++) {
            tmp = tmp.withSources(config("big.list." + i, String.valueOf(i)));
        }
        SmallRyeConfig largeConfig = tmp.build();
        Converter<Integer> converter = Integer::valueOf;
        IntFunction<ArrayList<Integer>> factory = size -> new ArrayList<>(size);
        List<Integer> result = largeConfig.getIndexedValues("big.list", converter, factory);
        assertEquals(1000, result.size());
        for (int i = 0; i < 1000; i++) {
            assertEquals(i, result.get(i));
        }
    }

    @Test
    void collectionFactoryThrowsException_propagates() {
        Converter<String> converter = s -> s;
        IntFunction<ArrayList<String>> factory = size -> {
            throw new IllegalStateException("factory failure");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getIndexedValues("my.list", converter, factory));
        assertEquals("factory failure", ex.getMessage());
    }

    @Test
    void checkedCollectionTypeMismatch_throwsClassCastException() {
        Converter<String> converter = s -> s;
        // The factory returns a checked collection that only accepts Integer.
        IntFunction<ArrayList> factory = size -> (ArrayList) Collections.checkedCollection(new ArrayList<>(), Integer.class);
        assertThrows(ClassCastException.class, () -> config.getIndexedValues("numbers", converter, factory));
    }

    @Test
    void collectionDisallowsNullValues_throwsNullPointerException() {
        // returns null
        Converter<String> converter = s -> null;
        IntFunction<ArrayDeque<String>> factory = size -> new ArrayDeque<>(size);
        assertThrows(NullPointerException.class, () -> config.getIndexedValues("maybe", converter, factory));
    }

    @Test
    void indexedPropertiesListContainsNullElement_throwsNullPointerException() {
        SmallRyeConfig spy = Mockito.spy(config);
        // Simulate a list with a null entry
        Mockito.doReturn(List.of("some.prop.0", null, "some.prop.1")).when(spy).getIndexedProperties("null.entry");
        Converter<String> converter = s -> s;
        IntFunction<ArrayList<String>> factory = ArrayList::new;
        assertThrows(NullPointerException.class, () -> spy.getIndexedValues("null.entry", converter, factory));
    }
}
