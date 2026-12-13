package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.IntStream;
import org.mockito.Mockito;
import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getIndexedOptionalValues_Test {

    /* --------------------------------------------------------------------- */
    private static ConfigSource config(String... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments expected (key/value pairs)");
        }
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
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                // ordinary test source – any positive ordinal works
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                // Required by the ConfigSource contract
                return map.keySet();
            }
        };
    }

    @Test
    void indexedOptionalValuesPresent() {
        // Build a config containing indexed properties my.list[0] and my.list[1]
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "one", "my.list[1]", "two")).build();
        // Obtain the String converter from the config instance
        Converter<String> stringConverter = config.getConverter(String.class).get();
        // Collection factory – we need a concrete IntFunction<List<String>>
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        Optional<List<String>> result = config.getIndexedOptionalValues("my.list", stringConverter, collectionFactory);
        assertTrue(result.isPresent(), "Optional should be present when indexed properties exist");
        assertEquals(Arrays.asList("one", "two"), result.get(), "The returned collection must contain the values in index order");
    }

    @Test
    void indexedOptionalValuesAbsentWhenNoIndexedProperties() {
        // Build a config that does NOT contain any indexed properties for the given name
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other.prop", "value")).build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        Optional<List<String>> result = config.getIndexedOptionalValues("my.list", stringConverter, collectionFactory);
        assertFalse(result.isPresent(), "Optional should be empty when no indexed properties are found");
    }

    @Test
    void indexedPropertiesExistButAllOptionalValuesEmpty() {
        // Real config with indexed keys – values are irrelevant because we will mock getOptionalValue
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "v0", "my.list[1]", "v1")).build();
        // Spy the config to stub getOptionalValue to always return Optional.empty()
        SmallRyeConfig spyConfig = Mockito.spy(realConfig);
        Converter<String> stringConverter = spyConfig.getConverter(String.class).get();
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        // Stub every call to getOptionalValue(String, Converter) to return empty
        Mockito.doReturn(Optional.empty()).when(spyConfig).getOptionalValue(Mockito.anyString(), Mockito.<Converter<String>>any());
        Optional<List<String>> result = spyConfig.getIndexedOptionalValues("my.list", stringConverter, collectionFactory);
        assertFalse(result.isPresent(), "Result should be empty when all indexed values are missing");
    }

    @Test
    void mixedPresentAndMissingIndexedProperties() {
        // Property 0 and 2 are present, 1 is missing
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("mixed.prop[0]", "a", "mixed.prop[2]", "c")).build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        Optional<List<String>> result = config.getIndexedOptionalValues("mixed.prop", stringConverter, collectionFactory);
        assertTrue(result.isPresent(), "Optional should be present when at least one indexed property exists");
        assertEquals(Arrays.asList("a", "c"), result.get(), "Collection must contain values of the present indexes in order");
    }

    @Test
    void converterThrowsRuntimeException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.prop[0]", "bad")).build();
        // Converter that throws IllegalArgumentException for the value "bad"
        Converter<String> throwingConverter = new Converter<String>() {

            @Override
            public String convert(String value) {
                if ("bad".equals(value)) {
                    throw new IllegalArgumentException("bad value");
                }
                return value;
            }
        };
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        assertThrows(IllegalArgumentException.class, () -> config.getIndexedOptionalValues("bad.prop", throwingConverter, collectionFactory), "Exception from converter should propagate");
    }

    @Test
    void immutableCollectionReturnedByFactory() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("immutable.prop[0]", "v")).build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        // Factory returns an unmodifiable list – adding to it will throw UnsupportedOperationException
        IntFunction<List<String>> collectionFactory = size -> Collections.unmodifiableList(new ArrayList<>(size));
        assertThrows(UnsupportedOperationException.class, () -> config.getIndexedOptionalValues("immutable.prop", stringConverter, collectionFactory), "Adding to an unmodifiable collection must throw UnsupportedOperationException");
    }

    @Test
    void nullCollectionReturnedByFactory() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("nullcol.prop[0]", "v")).build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        // Factory returns null
        IntFunction<List<String>> collectionFactory = size -> null;
        assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues("nullcol.prop", stringConverter, collectionFactory), "Factory returning null should cause NullPointerException when collection is used");
    }

    @Test
    void largeNumberOfIndexedProperties() {
        // Build 50 indexed properties: large.prop[0] .. large.prop[49]
        String[] kv = IntStream.range(0, 50).boxed().flatMap(i -> List.of("large.prop[" + i + "]", String.valueOf(i)).stream()).toArray(String[]::new);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(kv)).build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        Optional<List<String>> result = config.getIndexedOptionalValues("large.prop", stringConverter, collectionFactory);
        assertTrue(result.isPresent(), "Result should be present for 50 indexed properties");
        List<String> expected = IntStream.range(0, 50).mapToObj(String::valueOf).toList();
        assertEquals(expected, result.get(), "Collection must contain all values in index order");
    }

    @Test
    void duplicateValuesWithSetCollection() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dup.prop[0]", "x", "dup.prop[1]", "x")).build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        // Set factory – size hint is ignored by HashSet but kept for API compatibility
        IntFunction<Set<String>> collectionFactory = size -> new HashSet<>(size);
        Optional<Set<String>> result = config.getIndexedOptionalValues("dup.prop", stringConverter, collectionFactory);
        assertTrue(result.isPresent(), "Result should be present when set contains at least one element");
        Set<String> expected = Set.of("x");
        assertEquals(expected, result.get(), "Set should deduplicate duplicate values");
    }

    @Test
    void nullNameParameterThrowsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("any.prop[0]", "v")).build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues(null, stringConverter, collectionFactory), "Passing null as property name should result in NullPointerException");
    }
}
