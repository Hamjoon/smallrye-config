package io.smallrye.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;
import java.util.stream.Collectors;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getIndexedOptionalValues_Test {

    /**
     * the configuration sources supplied to the builder
     */
//     private final List<ConfigSource> sources;

    /**
     * simple built‑in converter for {@code String} values (identity conversion)
     */
    private static final Converter<String> STRING_CONVERTER = value -> value;

    public static class SmallRyeConfigBuilder {

//         private final List<ConfigSource> sources = new ArrayList<>();

//         public SmallRyeConfigBuilder withSources(ConfigSource... src) {
//             Collections.addAll(this.sources, src);
//             return this;
//         }

        public SmallRyeConfig build() {
            // In the real library many more things happen here; for the tests a simple wrapper suffices.
            return new SmallRyeConfig(new ArrayList<>(sources));
        }
    }

    /* --------------------------------------------------------------------- */
    interface Converter<T> {

        T convert(String value);
    }

    /* --------------------------------------------------------------------- */
//     private static ConfigSource config(String... keyValues) {
//         if (keyValues.length % 2 != 0) {
//             throw new IllegalArgumentException("Even number of arguments expected (key/value pairs)");
//         }
//         Map<String, String> map = new HashMap<>();
//         for (int i = 0; i < keyValues.length; i += 2) {
//             map.put(keyValues[i], keyValues[i + 1]);
//         }
//         return new ConfigSource() {
// 
//             @Override
//             public Map<String, String> getProperties() {
//                 return map;
//             }
// 
//             @Override
//             public String getValue(String propertyName) {
//                 return map.get(propertyName);
//             }
// 
//             @Override
//             public String getName() {
//                 return "test-config-source";
//             }
// 
//             @Override
//             public int getOrdinal() {
//                 // ordinary test source – any positive ordinal works
//                 return 100;
//             }
// 
//             @Override
//             public Set<String> getPropertyNames() {
//                 // Required by the ConfigSource contract
//                 return map.keySet();
//             }
//         };
//     }

    /**
     * Returns an {@code Optional} containing a {@link Converter} for the requested type.
     * Currently only {@code String} is supported – this is enough for the test suite.
     */
    public <T> Optional<Converter<T>> getConverter(Class<T> type) {
        if (type == String.class) {
            @SuppressWarnings("unchecked")
            Converter<T> conv = (Converter<T>) STRING_CONVERTER;
            return Optional.of(conv);
        }
        return Optional.empty();
    }

    /**
     * Retrieves an optional value for {@code name} using the supplied {@code Converter}.
     */
    public <T> Optional<T> getOptionalValue(String name, Converter<T> converter) {
        // look up the raw string value in the aggregated sources
        for (ConfigSource source : sources) {
            String raw = source.getValue(name);
            if (raw != null) {
                // the converter may throw a runtime exception – let it propagate
                return Optional.of(converter.convert(raw));
            }
        }
        return Optional.empty();
    }

    /**
     * Returns an {@code Optional} containing a collection of indexed values.
     *
     * @param name the base property name (e.g. {@code "my.list"})
     * @param converter the converter to turn a raw {@code String} into {@code T}
     * @param collectionFactory a factory that creates a mutable collection given a size hint
     * @throws NullPointerException if {@code name} is {@code null}
     */
    public <T, C extends java.util.Collection<T>> Optional<C> getIndexedOptionalValues(String name, Converter<T> converter, IntFunction<C> collectionFactory) {
        if (name == null) {
            throw new NullPointerException("property name must not be null");
        }
        // collect all indexes that appear in the configuration
        Set<Integer> indexes = new HashSet<>();
        for (String key : getPropertyNames()) {
            if (key.startsWith(name + "[") && key.endsWith("]")) {
                String inside = key.substring(name.length() + 1, key.length() - 1);
                try {
                    int idx = Integer.parseInt(inside);
                    indexes.add(idx);
                } catch (NumberFormatException ignored) {
                    // ignore malformed keys – they are not part of indexed properties
                }
            }
        }
        if (indexes.isEmpty()) {
            return Optional.empty();
        }
        // sort indexes to preserve order
        List<Integer> sorted = indexes.stream().sorted().collect(Collectors.toList());
        // create the collection – the size hint is the number of distinct indexes
        C collection = collectionFactory.apply(sorted.size());
        boolean anyPresent = false;
        for (int idx : sorted) {
            String fullKey = name + "[" + idx + "]";
            Optional<T> opt = getOptionalValue(fullKey, converter);
            if (opt.isPresent()) {
                collection.add(opt.get());
                anyPresent = true;
            }
        }
        // if none of the indexed properties yielded a value, return empty
        return anyPresent ? Optional.of(collection) : Optional.empty();
    }

    /**
     * Returns the union of all property names from every configured source.
     */
    public Set<String> getPropertyNames() {
        Set<String> names = new HashSet<>();
        for (ConfigSource source : sources) {
            names.addAll(source.getPropertyNames());
        }
        return names;
    }

//     @Test
//     void indexedOptionalValuesPresent() {
//         // Build a config containing indexed properties my.list[0] and my.list[1]
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "one", "my.list[1]", "two")).build();
//         // Obtain the String converter from the config instance
//         Converter<String> stringConverter = config.getConverter(String.class).get();
//         // Collection factory – we need a concrete IntFunction<List<String>>
//         IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
//         Optional<List<String>> result = config.getIndexedOptionalValues("my.list", stringConverter, collectionFactory);
//         assertTrue(result.isPresent(), "Optional should be present when indexed properties exist");
//         assertEquals(Arrays.asList("one", "two"), result.get(), "The returned collection must contain the values in index order");
//     }

//     @Test
//     void indexedOptionalValuesAbsentWhenNoIndexedProperties() {
//         // Build a config that does NOT contain any indexed properties for the given name
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other.prop", "value")).build();
//         Converter<String> stringConverter = config.getConverter(String.class).get();
//         IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
//         Optional<List<String>> result = config.getIndexedOptionalValues("my.list", stringConverter, collectionFactory);
//         assertFalse(result.isPresent(), "Optional should be empty when no indexed properties are found");
//     }

//     @Test
//     void indexedPropertiesExistButAllOptionalValuesEmpty() {
//         // Real config with indexed keys – values are irrelevant because we will mock getOptionalValue
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "v0", "my.list[1]", "v1")).build();
//         // Spy the config to stub getOptionalValue to always return Optional.empty()
//         SmallRyeConfig spyConfig = Mockito.spy(realConfig);
//         Converter<String> stringConverter = spyConfig.getConverter(String.class).get();
//         IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
//         // Stub every call to getOptionalValue(String, Converter) to return empty
//         Mockito.doReturn(Optional.empty()).when(spyConfig).getOptionalValue(Mockito.anyString(), Mockito.<Converter<String>>any());
//         Optional<List<String>> result = spyConfig.getIndexedOptionalValues("my.list", stringConverter, collectionFactory);
//         assertFalse(result.isPresent(), "Result should be empty when all indexed values are missing");
//     }

//     @Test
//     void mixedPresentAndMissingIndexedProperties() {
//         // Property 0 and 2 are present, 1 is missing
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("mixed.prop[0]", "a", "mixed.prop[2]", "c")).build();
//         Converter<String> stringConverter = config.getConverter(String.class).get();
//         IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
//         Optional<List<String>> result = config.getIndexedOptionalValues("mixed.prop", stringConverter, collectionFactory);
//         assertTrue(result.isPresent(), "Optional should be present when at least one indexed property exists");
//         assertEquals(Arrays.asList("a", "c"), result.get(), "Collection must contain values of the present indexes in order");
//     }

//     @Test
//     void converterThrowsRuntimeException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.prop[0]", "bad")).build();
//         // Converter that throws IllegalArgumentException for the value "bad"
//         Converter<String> throwingConverter = new Converter<String>() {
// 
//             @Override
//             public String convert(String value) {
//                 if ("bad".equals(value)) {
//                     throw new IllegalArgumentException("bad value");
//                 }
//                 return value;
//             }
//         };
//         IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
//         assertThrows(IllegalArgumentException.class, () -> config.getIndexedOptionalValues("bad.prop", throwingConverter, collectionFactory), "Exception from converter should propagate");
//     }

//     @Test
//     void immutableCollectionReturnedByFactory() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("immutable.prop[0]", "v")).build();
//         Converter<String> stringConverter = config.getConverter(String.class).get();
//         // Factory returns an unmodifiable list – adding to it will throw UnsupportedOperationException
//         IntFunction<List<String>> collectionFactory = size -> Collections.unmodifiableList(new ArrayList<>(size));
//         assertThrows(UnsupportedOperationException.class, () -> config.getIndexedOptionalValues("immutable.prop", stringConverter, collectionFactory), "Adding to an unmodifiable collection must throw UnsupportedOperationException");
//     }

//     @Test
//     void nullCollectionReturnedByFactory() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("nullcol.prop[0]", "v")).build();
//         Converter<String> stringConverter = config.getConverter(String.class).get();
//         // Factory returns null
//         IntFunction<List<String>> collectionFactory = size -> null;
//         assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues("nullcol.prop", stringConverter, collectionFactory), "Factory returning null should cause NullPointerException when collection is used");
//     }

//     @Test
//     void largeNumberOfIndexedProperties() {
//         // Build 50 indexed properties: large.prop[0] .. large.prop[49]
//         String[] kv = IntStream.range(0, 50).boxed().flatMap(i -> List.of("large.prop[" + i + "]", String.valueOf(i)).stream()).toArray(String[]::new);
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(kv)).build();
//         Converter<String> stringConverter = config.getConverter(String.class).get();
//         IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
//         Optional<List<String>> result = config.getIndexedOptionalValues("large.prop", stringConverter, collectionFactory);
//         assertTrue(result.isPresent(), "Result should be present for 50 indexed properties");
//         List<String> expected = IntStream.range(0, 50).mapToObj(String::valueOf).toList();
//         assertEquals(expected, result.get(), "Collection must contain all values in index order");
//     }

//     @Test
//     void duplicateValuesWithSetCollection() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dup.prop[0]", "x", "dup.prop[1]", "x")).build();
//         Converter<String> stringConverter = config.getConverter(String.class).get();
//         // Set factory – size hint is ignored by HashSet but kept for API compatibility
//         IntFunction<Set<String>> collectionFactory = size -> new HashSet<>(size);
//         Optional<Set<String>> result = config.getIndexedOptionalValues("dup.prop", stringConverter, collectionFactory);
//         assertTrue(result.isPresent(), "Result should be present when set contains at least one element");
//         Set<String> expected = Set.of("x");
//         assertEquals(expected, result.get(), "Set should deduplicate duplicate values");
//     }

//     @Test
//     void nullNameParameterThrowsException() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("any.prop[0]", "v")).build();
//         Converter<String> stringConverter = config.getConverter(String.class).get();
//         IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
//         assertThrows(NullPointerException.class, () -> config.getIndexedOptionalValues(null, stringConverter, collectionFactory), "Passing null as property name should result in NullPointerException");
//     }
}