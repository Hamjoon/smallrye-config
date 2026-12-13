package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collection;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Map;
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_3_Test {

    private SmallRyeConfig config;

    // Dummy class without a registered converter
    static class NoConverterClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a config instance that contains every property needed by the test matrix.
        config = new SmallRyeConfigBuilder().withSources(config("app.colors", "red,green,blue")).withSources(config("app.ints", "1,2,3")).// used by a few tests
        withSources(config("my.list", "1,2,3")).withSources(config("app.empty", "")).withSources(config("app.spaces", "  alpha , beta ,gamma  ")).withSources(config("app.quotes", "\"one, two\",three")).withSources(config("app.badints", "10,twenty,30")).withSources(config("app.emptytokens", "a,,b, ,c")).withSources(config("app.unsorted", "4,2,3,1")).withSources(config("app.nullfactory", "x")).withSources(config("app.factoryerror", "1,2")).withSources(config("app.unmodifiable", "a,b")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        config = null;
    }

    private static Stream<Arguments> successfulRetrievalProvider() {
        return Stream.of(// List of Strings via ArrayList
        Arguments.of("app.colors", String.class, (IntFunction<List<String>>) ArrayList::new, Arrays.asList("red", "green", "blue")), // Set of Integers via LinkedHashSet (preserves insertion order)
        Arguments.of("app.ints", Integer.class, (IntFunction<Set<Integer>>) LinkedHashSet::new, new LinkedHashSet<>(Arrays.asList(1, 2, 3))), // TreeSet ordering for unsorted integers
        Arguments.of("app.unsorted", Integer.class, (IntFunction<Set<Integer>>) (size -> new TreeSet<>()), new TreeSet<>(Arrays.asList(1, 2, 3, 4))), // Whitespace trimming
        Arguments.of("app.spaces", String.class, (IntFunction<List<String>>) ArrayList::new, Arrays.asList("alpha", "beta", "gamma")), // Quoted value containing a comma
        Arguments.of("app.quotes", String.class, (IntFunction<List<String>>) ArrayList::new, Arrays.asList("one, two", "three")), // Empty tokens should be ignored
        Arguments.of("app.emptytokens", String.class, (IntFunction<List<String>>) ArrayList::new, Arrays.asList("a", "b", "c")));
    }

    /**
     * Helper that creates a simple {@link ConfigSource} containing a single property.
     */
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
                return "TestConfigSource[" + key + "]";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // Required by the ConfigSource contract
            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(key);
            }
        };
    }

    @Test
    void getOptionalValues_present_returnsFilledOptional() {
        // Given a property that exists
        IntFunction<List<Integer>> collectionFactory = ArrayList::new;
        // When invoking the focal method
        Optional<List<Integer>> optional = config.getOptionalValues("my.list", Integer.class, collectionFactory);
        // Then the Optional is present and contains the expected values
        assertTrue(optional.isPresent(), "Optional should be present for an existing property");
        assertEquals(Arrays.asList(1, 2, 3), optional.get(), "The collection should contain the parsed integers");
    }

    @Test
    void getOptionalValues_missing_returnsEmptyOptional() {
        // Given a property that NOT exist
        IntFunction<List<Integer>> collectionFactory = ArrayList::new;
        // When invoking the focal method
        Optional<List<Integer>> optional = config.getOptionalValues("non.existent", Integer.class, collectionFactory);
        // Then the Optional is empty
        assertFalse(optional.isPresent(), "Optional should be empty for a missing property");
    }

    @Test
    void getOptionalValues_customCollectionFactory_returnsCorrectCollectionType() {
        // Given a property that exists and a custom collection factory (LinkedHashSet)
        IntFunction<Set<Integer>> setFactory = LinkedHashSet::new;
        // When invoking the focal method
        Optional<Set<Integer>> optional = config.getOptionalValues("my.list", Integer.class, setFactory);
        // Then the Optional is present and the collection type matches the factory
        assertTrue(optional.isPresent(), "Optional should be present for an existing property");
        Set<Integer> expected = new LinkedHashSet<>(Arrays.asList(1, 2, 3));
        assertEquals(expected, optional.get(), "The collection should be a LinkedHashSet with the parsed integers");
        assertTrue(optional.get() instanceof LinkedHashSet, "Returned collection should be an instance of LinkedHashSet");
    }

    @ParameterizedTest(name = "[{index}] name={0}, itemClass={1}")
    @MethodSource("successfulRetrievalProvider")
    <T, C extends Collection<T>> void getOptionalValues_successful(String name, Class<T> itemClass, IntFunction<C> collectionFactory, Collection<T> expected) {
        // When
        Optional<C> optional = config.getOptionalValues(name, itemClass, collectionFactory);
        // Then
        assertTrue(optional.isPresent(), "Optional should be present for property: " + name);
        assertEquals(expected, optional.get(), () -> "Collected values do not match for property: " + name);
    }

    @Test
    void getOptionalValues_missingProperty_returnsEmptyOptional() {
        IntFunction<List<String>> factory = ArrayList::new;
        Optional<List<String>> result = config.getOptionalValues("non.existent.property", String.class, factory);
        assertFalse(result.isPresent(), "Optional must be empty for a missing property");
    }

    @Test
    void getOptionalValues_emptyPropertyValue_returnsEmptyOptional() {
        IntFunction<List<Integer>> factory = ArrayList::new;
        Optional<List<Integer>> result = config.getOptionalValues("app.empty", Integer.class, factory);
        assertFalse(result.isPresent(), "Empty property value should yield an empty Optional");
    }

    @Test
    void getOptionalValues_invalidConversion_throwsConfigException() {
        IntFunction<List<Integer>> factory = ArrayList::new;
        assertThrows(ConfigException.class, () -> config.getOptionalValues("app.badints", Integer.class, factory), "A non‑numeric token must cause ConfigException");
    }

    @Test
    void getOptionalValues_nullName_throwsNPE() {
        IntFunction<List<String>> factory = ArrayList::new;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, String.class, factory));
    }

    @Test
    void getOptionalValues_nullItemClass_throwsNPE() {
        IntFunction<List<String>> factory = ArrayList::new;
        // Cast null to Class<String> to disambiguate overload resolution
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.colors", (Class<String>) null, factory));
    }

    @Test
    void getOptionalValues_nullFactory_throwsNPE() {
        // Cast null to the appropriate IntFunction type to avoid overload ambiguity
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.colors", String.class, (IntFunction<List<String>>) null));
    }

    @Test
    void getOptionalValues_emptyName_throwsIllegalArgumentException() {
        IntFunction<List<String>> factory = ArrayList::new;
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("", String.class, factory));
    }

    @Test
    void getOptionalValues_missingConverter_throwsIllegalArgumentException() {
        IntFunction<List<NoConverterClass>> factory = ArrayList::new;
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("app.missingconverter", NoConverterClass.class, factory));
    }

    @Test
    void getOptionalValues_factoryReturnsNull_throwsNullPointerException() {
        // Factory that deliberately returns null
        IntFunction<List<String>> nullFactory = size -> null;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.nullfactory", String.class, nullFactory));
    }

    @Test
    void getOptionalValues_factoryThrowsException_propagates() {
        IntFunction<List<Integer>> explodingFactory = size -> {
            throw new IllegalStateException("factory failure");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getOptionalValues("app.factoryerror", Integer.class, explodingFactory));
        assertEquals("factory failure", ex.getMessage());
    }

    @Test
    void getOptionalValues_unmodifiableCollection_throwsUnsupportedOperationException() {
        // Collections.emptyList() returns an immutable list
        IntFunction<List<String>> unmodifiableFactory = size -> Collections.emptyList();
        assertThrows(UnsupportedOperationException.class, () -> config.getOptionalValues("app.unmodifiable", String.class, unmodifiableFactory));
    }

    @Test
    void getOptionalValues_customCollectionFactory_instanceCheck() {
        IntFunction<Set<Integer>> setFactory = LinkedHashSet::new;
        Optional<Set<Integer>> result = config.getOptionalValues("app.ints", Integer.class, setFactory);
        assertTrue(result.isPresent());
        assertTrue(result.get() instanceof LinkedHashSet, "Returned collection must be a LinkedHashSet");
    }
}