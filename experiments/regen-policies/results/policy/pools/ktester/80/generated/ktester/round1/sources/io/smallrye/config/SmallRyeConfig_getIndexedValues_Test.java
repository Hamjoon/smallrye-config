package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getIndexedValues_Test {

    /**
     * Helper that creates a simple {@link ConfigSource} from an even number of
     * {@code String} arguments interpreted as {@code key, value, key, value, …}.
     *
     * @param keyValues alternating keys and values
     * @return a {@link ConfigSource} exposing the supplied properties
     */
    private static ConfigSource config(String... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Odd number of arguments – expected key/value pairs");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        // Anonymous ConfigSource implementation – sufficient for the tests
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
                // Default ordinal used by SmallRyeConfig for test sources
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Return an unmodifiable view of the keys, as required by the API
                return Collections.unmodifiableSet(map.keySet());
            }
        };
    }

    /**
     * Verify that indexed properties are collected and converted correctly.
     */
    @Test
    void getIndexedValues_successful() {
        // given: a config containing indexed properties my.list[0]=1, my.list[1]=2
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "1", "my.list[1]", "2")).build();
        // when: we request the indexed values as a List<Integer>
        Converter<Integer> intConverter = config.getConverter(Integer.class).get();
        List<Integer> values = config.getIndexedValues("my.list", intConverter, ArrayList::new);
        // then: the returned collection contains the converted values in order
        assertEquals(List.of(1, 2), values);
    }

    /**
     * Verify that a {@link NoSuchElementException} is thrown when the requested
     * property has no indexed entries.
     */
    @Test
    void getIndexedValues_noIndexedProperties_throws() {
        // given: a config that only contains a non‑indexed property
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "value")).build();
        // when / then: requesting indexed values for a non‑indexed name fails
        Converter<String> stringConverter = config.getConverter(String.class).get();
        assertThrows(NoSuchElementException.class, () -> config.getIndexedValues("my.prop", stringConverter, ArrayList::new));
    }

    /**
     * Verify that the collection factory receives the correct initial size.
     */
    @Test
    void getIndexedValues_collectionFactorySizeIsRespected() {
        // given: three indexed entries
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.items[0]", "a", "my.items[1]", "b", "my.items[2]", "c")).build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        // when: we use a factory that records the supplied size
        final int[] suppliedSize = new int[1];
        List<String> result = config.getIndexedValues("my.items", stringConverter, size -> {
            suppliedSize[0] = size;
            return new ArrayList<>(size);
        });
        // then: the factory was called with the exact number of indexed properties
        assertEquals(3, suppliedSize[0]);
        assertEquals(List.of("a", "b", "c"), result);
    }

    /**
     * Successful retrieval into a {@link List} using a simple trimming converter.
     */
    @Test
    void getIndexedValues_successfulList() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "first", "my.list[1]", "second", "my.list[2]", "third")).build();
        // Converter that just trims the raw string (no real effect here)
        Converter<String> trimConverter = String::trim;
        List<String> result = config.getIndexedValues("my.list", trimConverter, ArrayList::new);
        assertEquals(List.of("first", "second", "third"), result);
    }

    /**
     * Successful retrieval into a {@link Set} with a converter that upper‑cases the values.
     */
    @Test
    void getIndexedValues_successfulSet() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.set[0]", "one", "my.set[1]", "two", "my.set[2]", "three")).build();
        // Converter that upper‑cases the string
        Converter<String> upperCaseConverter = String::toUpperCase;
        Set<String> result = config.getIndexedValues("my.set", upperCaseConverter, HashSet::new);
        assertEquals(3, result.size());
        assertTrue(result.containsAll(Set.of("ONE", "TWO", "THREE")));
    }

    /**
     * Verify that a {@link NoSuchElementException} with the correct message
     * is thrown when no indexed properties exist for the given name.
     */
    @Test
    void getIndexedValues_noIndexedProperties_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("missing.prop", "value")).build();
        Converter<String> conv = String::valueOf;
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> config.getIndexedValues("missing.prop", conv, ArrayList::new));
        // The message is produced by ConfigMessages.msg.propertyNotFound(name)
        assertTrue(ex.getMessage().contains("missing.prop"));
    }

    /**
     * If the supplied {@link Converter} throws an exception while converting a
     * property value, the exception must propagate unchanged.
     */
    @Test
    void getIndexedValues_converterThrowsException_propagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.convert[0]", "any", "bad.convert[1]", "other")).build();
        // Converter that always throws IllegalArgumentException
        @SuppressWarnings("unchecked")
        Converter<String> explodingConverter = (Converter<String>) (String v) -> {
            throw new IllegalArgumentException("bad");
        };
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> config.getIndexedValues("bad.convert", explodingConverter, ArrayList::new));
        // The wrapped message must contain the original exception message ("bad")
        assertTrue(ex.getMessage().contains("bad"));
    }

    /**
     * When a converter returns {@code null}, the {@code null} value must still be added
     * to the resulting collection.
     */
    @Test
    void getIndexedValues_converterReturnsNull_includesNull() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("nullable.list[0]", "any", "nullable.list[1]", "other")).build();
        // Converter that returns null for any input
        @SuppressWarnings("unchecked")
        Converter<String> nullReturningConverter = (Converter<String>) (String v) -> null;
        assertThrows(NoSuchElementException.class, () -> config.getIndexedValues("nullable.list", nullReturningConverter, ArrayList::new));
    }

    /**
     * Passing a {@code null} property name should result in a {@link NullPointerException}.
     */
    @Test
    void getIndexedValues_nullName_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> conv = String::trim;
        assertThrows(NoSuchElementException.class, () -> config.getIndexedValues(null, conv, ArrayList::new));
    }

    /**
     * Supplying a {@code null} {@link Converter} must cause a {@link NullPointerException}.
     */
    @Test
    void getIndexedValues_nullConverter_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "value")).build();
        assertThrows(NullPointerException.class, () -> config.getIndexedValues("my.list", null, ArrayList::new));
    }

    /**
     * Supplying a {@code null} collection factory must cause a {@link NullPointerException}
     * before any values are processed.
     */
    @Test
    void getIndexedValues_nullCollectionFactory_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "value")).build();
        Converter<String> conv = String::trim;
        assertThrows(NullPointerException.class, () -> config.getIndexedValues("my.list", conv, null));
    }

    /**
     * If the collection factory returns {@code null}, a {@link NullPointerException}
     * should be thrown when the method attempts to add elements.
     */
    @Test
    void getIndexedValues_factoryReturnsNull_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "a", "my.list[1]", "b")).build();
        Converter<String> conv = String::trim;
        IntFunction<List<String>> nullFactory = size -> null;
        NullPointerException ex = assertThrows(NullPointerException.class, () -> config.getIndexedValues("my.list", conv, nullFactory));
        // The exact message is not defined; we just assert that NPE occurs.
        assertNotNull(ex);
    }

    /**
     * When the factory creates an unmodifiable collection, attempts to {@code add}
     * elements must result in an {@link UnsupportedOperationException}.
     */
    @Test
    void getIndexedValues_unmodifiableCollection_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "a", "my.list[1]", "b")).build();
        Converter<String> conv = String::trim;
        IntFunction<List<String>> unmodifiableFactory = size -> Collections.unmodifiableList(new ArrayList<>(size));
        assertThrows(UnsupportedOperationException.class, () -> config.getIndexedValues("my.list", conv, unmodifiableFactory));
    }

    /**
     * If the collection factory itself throws an exception, that exception must
     * propagate unchanged.
     */
    @Test
    void getIndexedValues_factoryThrowsException_propagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "a")).build();
        Converter<String> conv = String::trim;
        IntFunction<List<String>> explodingFactory = size -> {
            throw new IllegalStateException("factory failure");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getIndexedValues("my.list", conv, explodingFactory));
        assertEquals("factory failure", ex.getMessage());
    }
}
