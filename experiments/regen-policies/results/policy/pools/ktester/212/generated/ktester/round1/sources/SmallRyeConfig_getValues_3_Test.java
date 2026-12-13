package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collection;
import java.util.LinkedList;
import java.util.TreeSet;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_3_Test {

    /* --------------------------------------------------------------------- */
    private static SmallRyeConfig buildConfigWithAllProperties() {
        return new SmallRyeConfigBuilder().withSources(// successful scenarios
        config("app.servers", "server1,server2,server3"), config("app.ports", "8080,8443"), // edge cases
        config("app.empty", ""), config("app.single", "42"), config("app.spaces", "  alpha ,  beta ,gamma  "), config("app.duplicates", "one, two, one, two"), config("app.enums", "VALUE_A,VALUE_B"), config("app.sortedNumbers", "4,2,3,1"), // error handling
        config("app.invalidInt", "10,abc,20")).build();
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> successfulScenarios() {
        return Stream.of(Arguments.of("app.servers", String.class, (IntFunction<Collection<String>>) ArrayList::new, List.of("server1", "server2", "server3")), Arguments.of("app.ports", Integer.class, (IntFunction<Collection<Integer>>) LinkedHashSet::new, new LinkedHashSet<>(List.of(8080, 8443))));
    }

    /* --------------------------------------------------------------------- */
//     private static Stream<Arguments> edgeCaseScenarios() {
//         return Stream.of(// empty string → empty collection
//         Arguments.of("app.empty", String.class, (IntFunction<Collection<String>>) ArrayList::new, List.of()), // single element without commas
//         Arguments.of("app.single", Integer.class, (IntFunction<Collection<Integer>>) size -> new LinkedList<>(), List.of(42)), // values with surrounding spaces – they must be trimmed
//         Arguments.of("app.spaces", String.class, (IntFunction<Collection<String>>) ArrayList::new, List.of("alpha", "beta", "gamma")), // duplicate values with a LinkedHashSet → deduplicated, order preserved
//         Arguments.of("app.duplicates", String.class, (IntFunction<Collection<String>>) LinkedHashSet::new, new LinkedHashSet<>(List.of("one", "two"))), // enum conversion
//         Arguments.of("app.enums", MyEnum.class, (IntFunction<Collection<MyEnum>>) ArrayList::new, List.of(MyEnum.VALUE_A, MyEnum.VALUE_B)), // TreeSet automatically sorts the values
//         Arguments.of("app.sortedNumbers", Integer.class, (IntFunction<Collection<Integer>>) size -> new TreeSet<>(), new TreeSet<>(List.of(1, 2, 3, 4))));
//     }

    /**
     * Simple {@link ConfigSource} that contains a single property.
     */
    private static ConfigSource config(String name, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(name, value);
            }

            @Override
            public String getValue(String propertyName) {
                return name.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(name);
            }
        };
    }

    @Test
    void getValuesReturnsListWithDefaultFactory() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2,3,4")).build();
        List<Integer> values = config.getValues("my.list", Integer.class, ArrayList::new);
        assertEquals(List.of(1, 2, 3, 4), values);
    }

    @Test
    void getValuesReturnsCustomCollection() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.strings", "a,b,c")).build();
        // Use a LinkedHashSet to preserve insertion order while testing a different collection type
        IntFunction<LinkedHashSet<String>> factory = LinkedHashSet::new;
        Set<String> values = config.getValues("my.strings", String.class, factory);
        assertTrue(values instanceof LinkedHashSet);
        assertEquals(Set.of("a", "b", "c"), values);
    }

    @Test
    void getValuesUsesProvidedConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bool.list", "true,false,TRUE")).build();
        // Retrieve the built‑in Boolean converter
        Converter<Boolean> booleanConverter = config.getConverter(Boolean.class).orElseThrow();
        // Explicit cast removes overload ambiguity
        List<Boolean> values = config.getValues("bool.list", booleanConverter, (IntFunction<ArrayList<Boolean>>) ArrayList::new);
        assertEquals(List.of(true, false, true), values);
    }

    @Test
    void getValuesMissingPropertyThrowsNoSuchElementException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> {
            config.getValues("non.existent", String.class, ArrayList::new);
        });
    }

    @Test
    void getValuesWithHashSetFactoryProducesSet() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("numbers", "5,6,7")).build();
        IntFunction<HashSet<Integer>> factory = HashSet::new;
        Set<Integer> values = config.getValues("numbers", Integer.class, factory);
        // Order is not guaranteed in a HashSet, but size and content are
        assertEquals(3, values.size());
        assertTrue(values.containsAll(List.of(5, 6, 7)));
    }

    @ParameterizedTest(name = "[{index}] successful: {0}")
    @MethodSource("successfulScenarios")
    <T, C extends Collection<T>> void testSuccessfulScenarios(String name, Class<T> itemClass, IntFunction<C> collectionFactory, C expected) {
        SmallRyeConfig config = buildConfigWithAllProperties();
        C result = config.getValues(name, itemClass, collectionFactory);
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] edge case: {0}")
    @MethodSource("edgeCaseScenarios")
    <T, C extends Collection<T>> void testEdgeCases(String name, Class<T> itemClass, IntFunction<C> collectionFactory, C expected) {
        SmallRyeConfig config = buildConfigWithAllProperties();
        C result = config.getValues(name, itemClass, collectionFactory);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getValuesNonExistentPropertyThrowsNoSuchElementException() {
        SmallRyeConfig config = buildConfigWithAllProperties();
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent.property", String.class, ArrayList::new));
    }

    @Test
    void getValuesNullNameThrowsNullPointerException() {
        SmallRyeConfig config = buildConfigWithAllProperties();
        assertThrows(NullPointerException.class, () -> config.getValues(null, String.class, ArrayList::new));
    }

    @Test
    void getValuesNullFactoryThrowsNullPointerException() {
        SmallRyeConfig config = buildConfigWithAllProperties();
        // Explicit cast to the expected generic type removes the overload ambiguity
        assertThrows(NullPointerException.class, () -> config.getValues("app.servers", String.class, (IntFunction<ArrayList<String>>) null));
    }

    @Test
    void getValuesPrimitiveTypeThrowsIllegalArgumentException() {
        SmallRyeConfig config = buildConfigWithAllProperties();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.servers", int.class, ArrayList::new));
    }

    @Test
    void getValuesInvalidIntegerConversionThrowsIllegalArgumentException() {
        SmallRyeConfig config = buildConfigWithAllProperties();
        // The underlying converter throws IllegalArgumentException for the token "abc"
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.invalidInt", Integer.class, ArrayList::new));
    }
}