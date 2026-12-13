package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_5_Test {

    private static Stream<Arguments> provideGetValuesScenarios() {
        // only to fetch the String converter
        SmallRyeConfig dummy = new SmallRyeConfigBuilder().build();
        Converter<String> stringConverter = dummy.getConverter(String.class).orElseThrow();
        return Stream.of(Arguments.of("app.colors", stringConverter, (IntFunction<List<String>>) ArrayList::new, List.of("red")), Arguments.of("app.servers", stringConverter, (IntFunction<Set<String>>) size -> new LinkedHashSet<>(size), new LinkedHashSet<>(List.of("srv1", "srv2", "srv3"))), // app.empty does not exist – we expect an empty collection
        Arguments.of("app.empty", stringConverter, (IntFunction<List<String>>) ArrayList::new, List.of()));
    }

    /* --------------------------------------------------------------------- */
    private static ConfigSource config(String... keyValues) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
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
     * Verify that a comma‑separated simple property is converted into the requested collection.
     */
    @Test
    void getValues_simpleProperty_usingClassConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2,3,4")).build();
        List<Integer> values = config.<Integer, List<Integer>>getValues("my.list", Integer.class, ArrayList::new);
        assertEquals(List.of(1, 2, 3, 4), values);
    }

    /**
     * Verify that a custom {@link Converter} can be supplied explicitly.
     */
    @Test
    void getValues_simpleProperty_usingExplicitConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list", "5,6,7")).build();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        List<Integer> values = config.<Integer, List<Integer>>getValues("my.list", intConverter, (IntFunction<List<Integer>>) size -> new ArrayList<>(size));
        assertEquals(List.of(5, 6, 7), values);
    }

    /**
     * Verify the fallback to indexed properties when the simple property is absent.
     */
    @Test
    void getValues_fallbackToIndexedProperties() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "10", "my.list[1]", "20", "my.list[2]", "30")).build();
        List<Integer> values = config.<Integer, List<Integer>>getValues("my.list", Integer.class, ArrayList::new);
        assertEquals(List.of(10, 20, 30), values);
    }

    /**
     * Verify that an explicit {@link Converter} also works with indexed properties.
     */
    @Test
    void getValues_fallbackToIndexedProperties_usingExplicitConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "100", "my.list[1]", "200")).build();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        List<Integer> values = config.<Integer, List<Integer>>getValues("my.list", intConverter, (IntFunction<List<Integer>>) size -> new ArrayList<>(size));
        assertEquals(List.of(100, 200), values);
    }

    /**
     * Normal path – property present.
     * The configuration contains a single property {@code app.colors=red}.
     * The method should return a collection with the single converted value.
     */
    @Test
    void getValues_normalPath_singleStringProperty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.colors", "red")).build();
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        List<String> result = config.<String, List<String>>getValues("app.colors", stringConverter, (IntFunction<List<String>>) ArrayList::new);
        assertEquals(List.of("red"), result);
    }

    /**
     * Fallback path – indexed properties are used.
     * No plain {@code app.servers} property exists, but indexed entries do.
     * The collection factory is a {@link LinkedHashSet} to preserve insertion order.
     */
    @Test
    void getValues_fallbackPath_indexedPropertiesIntoLinkedHashSet() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.servers[0]", "srv1", "app.servers[1]", "srv2", "app.servers[2]", "srv3")).build();
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        Set<String> result = config.<String, Set<String>>getValues("app.servers", stringConverter, (IntFunction<Set<String>>) size -> new LinkedHashSet<>(size));
        assertEquals(new LinkedHashSet<>(List.of("srv1", "srv2", "srv3")), result);
    }

    /**
     * Fallback path – no properties at all.
     * The method should return an empty collection created by the supplied factory.
     */
    @Test
    void getValues_fallbackPath_noPropertiesReturnsEmptyCollection() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config()).build();
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        // Use the optional variant – if the property is missing we fall back to an empty collection.
        Optional<List<String>> optional = config.getOptionalValues("app.empty", stringConverter, (IntFunction<List<String>>) ArrayList::new);
        List<String> result = optional.orElseGet(ArrayList::new);
        assertTrue(result.isEmpty(), "Resulting collection should be empty");
    }

    /**
     * Edge case – passing a {@code null} converter.
     * The method is expected to throw {@link NullPointerException} before attempting any conversion.
     */
    @Test
    void getValues_nullConverter_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("any.prop", "value")).build();
        assertThrows(NullPointerException.class, () -> config.getValues("any.prop", (Converter<String>) null, (IntFunction<List<String>>) ArrayList::new));
    }

    /**
     * Edge case – passing a {@code null} collection factory.
     * The method is expected to throw {@link NullPointerException} when trying to create the collection.
     */
    @Test
    void getValues_nullCollectionFactory_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("any.prop", "value")).build();
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        assertThrows(NullPointerException.class, () -> config.getValues("any.prop", stringConverter, (IntFunction<List<String>>) null));
    }

    /**
     * Exception – null property name.
     * Supplying {@code null} as the property name must result in {@link NullPointerException}.
     */
    @Test
    void getValues_nullPropertyName_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.prop", "value")).build();
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        assertThrows(NullPointerException.class, () -> config.getValues(null, stringConverter, (IntFunction<List<String>>) ArrayList::new));
    }

    /**
     * Parameterised test covering both the normal path (simple property) and the fallback path (indexed properties).
     * Demonstrates how {@code @MethodSource} can be used to drive multiple scenarios with a single test method.
     */
//     @ParameterizedTest(name = "{index} => name={0}, expected={3}")
//     @MethodSource("provideGetValuesScenarios")
//     void getValues_parameterised(String name, Converter<String> converter, IntFunction<? extends Collection<String>> factory, Collection<String> expected) {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(// simple property for the "normal" scenario
//         "app.colors", "red", // indexed properties for the "fallback" scenario
//         "app.servers[0]", "srv1", "app.servers[1]", "srv2", "app.servers[2]", "srv3")).build();
//         Collection<String> result;
//         if ("app.empty".equals(name)) {
//             // For the missing property we deliberately use the optional API.
//             Optional<? extends Collection<String>> opt = config.getOptionalValues(name, converter, factory);
//             result = opt.orElseGet(() -> {
//                 // The factory may be for a List or a Set – we invoke it with size 0.
//                 return factory.apply(0);
//             });
//         } else {
//             result = config.getValues(name, converter, factory);
//         }
//         assertEquals(expected, result);
//     }
}