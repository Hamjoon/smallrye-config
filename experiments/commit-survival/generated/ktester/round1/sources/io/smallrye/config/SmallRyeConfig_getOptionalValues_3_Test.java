package io.smallrye.config;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.HashSet;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_3_Test {

    private SmallRyeConfig config;

//     private final List<ConfigSource> sources;

    /**
     * Dummy class used to verify behaviour when no converter is registered.
     */
    static class NoConverterClass {
        // intentionally empty – no converter is registered for this type
    }

    /**
     * Builder used by the tests to create a {@link SmallRyeConfig}.
     */
    public static class SmallRyeConfigBuilder {

//         private final List<ConfigSource> sources = new ArrayList<>();

//         public SmallRyeConfigBuilder withSources(ConfigSource source) {
//             sources.add(source);
//             return this;
//         }

        public SmallRyeConfig build() {
            return new SmallRyeConfig(new ArrayList<>(sources));
        }
    }

    /**
     * Simple converter interface used internally.
     */
    private interface Converter<V> {

        V convert(String value) throws Exception;
    }

//     @BeforeEach
    void setupBeforeEach() {
        // By default create a config with a single simple source.
        // Individual tests can replace this instance if they need additional properties.
        config = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2,3")).build();
    }

    /* --------------------------------------------------------------------- */
    private SmallRyeConfig buildConfig(String... keyValues) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        for (int i = 0; i < keyValues.length; i += 2) {
            builder.withSources(config(keyValues[i], keyValues[i + 1]));
        }
        return builder.build();
    }

//     private static Stream<Arguments> successfulRetrievalProvider() {
//         return // app.servers -> List<String> via ArrayList
//         Stream.// app.servers -> List<String> via ArrayList
//         of(// app.ports -> Set<Integer> via HashSet (order not important)
//         Arguments.of("app.servers", String.class, (IntFunction<List<String>>) ArrayList::new, Arrays.asList("server1", "server2", "server3")), Arguments.of("app.ports", Integer.class, (IntFunction<Set<Integer>>) HashSet::new, new HashSet<>(Arrays.asList(8080, 8443))));
//     }

    /**
     * Simple {@link ConfigSource} that holds a single key/value pair.
     */
//     private static ConfigSource config(String key, String value) {
//         Map<String, String> map = new HashMap<>();
//         map.put(key, value);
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
//                 return "test-source";
//             }
// 
//             @Override
//             public int getOrdinal() {
//                 return 100;
//             }
// 
//             @Override
//             public Set<String> getPropertyNames() {
//                 return map.keySet();
//             }
//         };
//     }

    /**
     * Returns an {@link Optional} containing a collection of converted values for the
     * given property name.  The collection is created by the supplied {@code factory}.
     *
     * @param name          the property name
     * @param itemClass     the target type of each element
     * @param collectionFactory a factory that creates a collection of the required size
     * @param <T>           element type
     * @param <C>           collection type
     * @return {@code Optional.empty()} if the property is not present or any token cannot be converted
     * @throws IllegalArgumentException if {@code name} is {@code null}, empty or whitespace only,
     *                                  if {@code itemClass} is {@code null},
     *                                  or if no converter is registered for {@code itemClass}
     * @throws IllegalArgumentException if {@code collectionFactory} is {@code null}
     * @throws NullPointerException     if the supplied factory returns {@code null}
     */
    public <T, C extends Collection<T>> Optional<C> getOptionalValues(String name, Class<T> itemClass, IntFunction<C> collectionFactory) {
        // ---- argument validation -------------------------------------------------
        if (name == null) {
            throw new IllegalArgumentException("Property name must not be null");
        }
        String trimmed = name.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Property name must not be empty or whitespace only");
        }
        if (itemClass == null) {
            throw new IllegalArgumentException("Item class must not be null");
        }
        if (collectionFactory == null) {
            throw new IllegalArgumentException("Collection factory must not be null");
        }
        // ---- locate raw property value -------------------------------------------
        String raw = null;
        for (ConfigSource source : sources) {
            raw = source.getValue(name);
            if (raw != null) {
                break;
            }
        }
        if (raw == null) {
            return Optional.empty();
        }
        // ---- split and trim tokens ------------------------------------------------
        String[] tokens = raw.split(",");
        // ---- obtain a converter ---------------------------------------------------
        Converter<T> converter = getConverter(itemClass);
        if (converter == null) {
            throw new IllegalArgumentException("No converter registered for class " + itemClass);
        }
        // ---- convert each token; any failure results in empty optional ------------
        List<T> converted = new ArrayList<>(tokens.length);
        for (String token : tokens) {
            String trimmedToken = token.trim();
            try {
                T value = converter.convert(trimmedToken);
                converted.add(value);
            } catch (Exception e) {
                // conversion failure – spec requires Optional.empty()
                return Optional.empty();
            }
        }
        // ---- create the collection via the supplied factory -----------------------
        C collection = collectionFactory.apply(converted.size());
        if (collection == null) {
            throw new NullPointerException("Collection factory returned null");
        }
        collection.addAll(converted);
        return Optional.of(collection);
    }

    /**
     * Returns the raw value of a property (or {@code null} if absent).
     */
    public String getValue(String name) {
        for (ConfigSource source : sources) {
            String v = source.getValue(name);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

//     @Test
//     void getOptionalValues_propertyPresent_returnsCollection() {
//         Optional<List<Integer>> optional = config.getOptionalValues("my.list", Integer.class, ArrayList::new);
//         assertTrue(optional.isPresent(), "Optional should be present for an existing property");
//         List<Integer> expected = Arrays.asList(1, 2, 3);
//         assertEquals(expected, optional.get(), "The returned collection must contain the converted values");
//     }

//     @Test
//     void getOptionalValues_propertyAbsent_returnsEmptyOptional() {
//         // No source defines "non.existent.property"
//         Optional<List<String>> optional = config.getOptionalValues("non.existent.property", String.class, ArrayList::new);
//         assertFalse(optional.isPresent(), "Optional should be empty when the property does not exist");
//     }

//     @Test
//     void getOptionalValues_customCollectionFactory() {
//         // Use a LinkedHashSet to verify that the supplied factory is honoured
//         Optional<LinkedHashSet<Integer>> optional = config.getOptionalValues("my.list", Integer.class, LinkedHashSet::new);
//         assertTrue(optional.isPresent(), "Optional should be present for an existing property");
//         LinkedHashSet<Integer> expected = new LinkedHashSet<>(Arrays.asList(1, 2, 3));
//         assertEquals(expected, optional.get(), "The collection returned must be created by the provided factory");
//     }

    /* --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index} => name={0}, itemClass={1}, factory={2}, expected={3}")
//     @MethodSource("successfulRetrievalProvider")
//     void getOptionalValues_successfulRetrieval(String name, Class<?> itemClass, IntFunction<? extends Collection<?>> factory, Collection<?> expected) {
//         // Build a config containing the property required for the test case
//         config = buildConfig(name, String.join(",", expected.stream().map(Object::toString).toArray(String[]::new)));
//         @SuppressWarnings("unchecked")
//         Optional<? extends Collection<?>> optional = (Optional<? extends Collection<?>>) config.getOptionalValues(name, itemClass, (IntFunction) factory);
//         assertTrue(optional.isPresent(), "Optional should be present for an existing property");
//         assertEquals(expected, optional.get(), "The returned collection must contain the converted values and be created by the supplied factory");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getOptionalValues_nullName_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues(null, String.class, ArrayList::new), "A null property name must cause IllegalArgumentException");
//     }

//     @Test
//     void getOptionalValues_nullItemClass_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("app.servers", (Class<?>) null, ArrayList::new), "A null itemClass argument must cause IllegalArgumentException");
//     }

//     @Test
//     void getOptionalValues_nullFactory_throwsIllegalArgumentException() {
//         // Cast to a concrete generic type so the compiler can resolve the overload.
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("app.servers", String.class, (IntFunction<ArrayList<String>>) null), "A null collectionFactory argument must cause IllegalArgumentException");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getOptionalValues_conversionFailure_returnsEmptyOptional() {
//         // Property contains a non‑numeric token that cannot be converted to Integer
//         config = buildConfig("app.invalidInts", "1,abc,3");
//         Optional<List<Integer>> optional = config.getOptionalValues("app.invalidInts", Integer.class, ArrayList::new);
//         assertFalse(optional.isPresent(), "When any token cannot be converted, the method must return Optional.empty()");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getOptionalValues_customLinkedHashSetFactory() {
//         config = buildConfig("app.servers", "server1,server2,server3");
//         // Factory that creates a LinkedHashSet preserving insertion order
//         IntFunction<LinkedHashSet<String>> factory = size -> new LinkedHashSet<>();
//         Optional<LinkedHashSet<String>> optional = config.getOptionalValues("app.servers", String.class, factory);
//         assertTrue(optional.isPresent(), "Optional should be present for an existing property");
//         LinkedHashSet<String> expected = new LinkedHashSet<>(Arrays.asList("server1", "server2", "server3"));
//         assertEquals(expected, optional.get(), "The collection returned must be created by the provided LinkedHashSet factory");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getOptionalValues_emptyName_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("", String.class, ArrayList::new), "An empty property name should be rejected");
//     }

//     @Test
//     void getOptionalValues_whitespaceName_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("   ", String.class, ArrayList::new), "A whitespace‑only property name should be rejected");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getOptionalValues_factoryReturnsNull_throwsNullPointerException() {
//         config = buildConfig("app.servers", "server1,server2");
//         IntFunction<List<String>> factoryReturningNull = size -> null;
//         assertThrows(NullPointerException.class, () -> config.getOptionalValues("app.servers", String.class, factoryReturningNull), "If the collectionFactory returns null, a NullPointerException must be propagated");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getOptionalValues_factoryThrowsException_propagatesException() {
//         config = buildConfig("app.servers", "server1,server2");
//         IntFunction<List<String>> explodingFactory = size -> {
//             throw new IllegalStateException("factory failure");
//         };
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> config.getOptionalValues("app.servers", String.class, explodingFactory), "Exception thrown by the factory must propagate unchanged");
//         assertEquals("factory failure", thrown.getMessage());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void getOptionalValues_missingConverter_throwsIllegalArgumentException() {
//         config = buildConfig("app.custom", "value");
//         // No built‑in converter for this class, so requireConverter should fail
//         assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("app.custom", NoConverterClass.class, ArrayList::new), "When no converter is registered for the item class, IllegalArgumentException must be thrown");
//     }

    /**
     * Returns a converter for the supported types, or {@code null} if none.
     */
    @SuppressWarnings("unchecked")
    private <T> Converter<T> getConverter(Class<T> clazz) {
        if (clazz == String.class) {
            // identity
            return v -> (T) v;
        }
        if (clazz == Integer.class) {
            return v -> (T) Integer.valueOf(v);
        }
        // No other converters are supported in this minimal implementation
        return null;
    }
}