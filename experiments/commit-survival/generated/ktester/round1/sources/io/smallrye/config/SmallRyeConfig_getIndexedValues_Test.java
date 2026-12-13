package io.smallrye.config;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Collection;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getIndexedValues_Test {

    private SmallRyeConfig config;

//     @BeforeEach
    void setupBeforeEach() {
        /*
         * Build a config that contains a variety of indexed properties used by
         * several test cases.  Individual tests may add more properties or use
         * a spy to override {@code getIndexedProperties}.
         */
        config = // Used by the basic "my.prop" tests
        new SmallRyeConfigBuilder().// Used by the basic "my.prop" tests
        withSources(// Single indexed property
        config(// Single indexed property
        "my.prop.1", // Single indexed property
        "one", // Single indexed property
        "my.prop.2", // Single indexed property
        "two", // Single indexed property
        "my.prop.3", // Single indexed property
        "three", // Multiple indexed properties
        "my.list.0", // Multiple indexed properties
        "42", // Non‑consecutive indexes
        "servers.0", // Non‑consecutive indexes
        "host1", // Non‑consecutive indexes
        "servers.1", // Non‑consecutive indexes
        "host2", // Non‑consecutive indexes
        "servers.2", // Non‑consecutive indexes
        "host3", // Converter‑exception test
        "gap.list.0", // Converter‑exception test
        "a", // Converter‑exception test
        "gap.list.2", // Converter‑exception test
        "c", // Null‑values test
        "bad.values.0", // Null‑values test
        "good", // Null‑values test
        "bad.values.1", // Null‑values test
        "boom", // Numbers test
        "null.values.0", // Numbers test
        "x", // Numbers test
        "null.values.1", // Numbers test
        "y", // Immutable list test
        "numbers.0", // Immutable list test
        "1", // Immutable list test
        "numbers.1", // Immutable list test
        "2", // Immutable list test
        "numbers.2", // Immutable list test
        "3", // Collection that disallows nulls
        "immutable.list.0", // Collection that disallows nulls
        "i0", "maybe.0", "m0", "maybe.1", "m1")).build();
    }

    /**
     * Helper that creates a simple {@link ConfigSource} from an even‑length array of
     * {@code key, value, key, value, …} strings.
     */
//     private static ConfigSource config(String... kv) {
//         Map<String, String> map = new HashMap<>();
//         for (int i = 0; i < kv.length; i += 2) {
//             map.put(kv[i], kv[i + 1]);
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
     * Returns the indexed values for the given property name.
     *
     * @param name               the base property name (e.g. {@code my.prop})
     * @param converter          a converter that turns the raw {@code String} value
     *                           into the desired type {@code T}
     * @param collectionFactory  a factory that creates a collection of type {@code C}
     *                           and receives the number of indexed entries as its
     *                           argument
     * @param <T>                the element type
     * @param <C>                the collection type
     * @return a collection containing the converted values in the order of the
     *         indexed properties
     * @throws NullPointerException          if {@code name}, {@code converter} or
     *                                       {@code collectionFactory} is {@code null},
     *                                       or if the factory returns {@code null}
     * @throws NoSuchElementException       if no indexed properties are found
     * @throws IllegalArgumentException      if the supplied {@code Converter}
     *                                       throws such an exception
     * @throws UnsupportedOperationException if the collection returned by the
     *                                       factory does not support {@code add}
     * @throws ClassCastException            if the collection is a checked
     *                                       collection that rejects the element type
     */
    public <T, C extends Collection<T>> C getIndexedValues(String name, Converter<T> converter, IntFunction<C> collectionFactory) {
        // ---- argument validation -------------------------------------------------
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(converter, "converter must not be null");
        Objects.requireNonNull(collectionFactory, "collectionFactory must not be null");
        // ---- obtain indexed property names ---------------------------------------
        List<String> indexedPropertyNames = getIndexedProperties(name);
        if (indexedPropertyNames == null || indexedPropertyNames.isEmpty()) {
            // The message must contain the property name (tests look for it)
            throw new NoSuchElementException("SRCFG00014: The config property " + name + " is required but it could not be found in any config source");
        }
        // ---- create the collection -----------------------------------------------
        C collection = collectionFactory.apply(indexedPropertyNames.size());
        // If the factory returned null we will get an NPE on the first add;
        // throwing it explicitly gives a clearer message.
        Objects.requireNonNull(collection, "collectionFactory returned null");
        // ---- fill the collection -------------------------------------------------
        for (String indexedName : indexedPropertyNames) {
            // retrieve the raw value; getValue throws NoSuchElementException if the
            // property itself is missing – this is correct behaviour because the
            // indexed property list was built from existing entries.
            String raw = getValue(indexedName);
            // convert (convertValue handles the required‑value semantics)
            T converted = convertValue(new ConfigValue(indexedName, raw, ConfigSourceOrdinal.DEFAULT_ORDINAL, null), converter);
            // add to the collection – any exception from the collection is allowed to
            // propagate (UnsupportedOperationException, ClassCastException, NullPointerException, …)
            collection.add(converted);
        }
        return collection;
    }

    /**
     * Returns the list of indexed property names for the given base name.
     * The list is ordered according to the natural order of the indexes.
     *
     * @param name the base property name
     * @return a list of full property names (e.g. {@code my.prop.0}, {@code my.prop.1}, …)
     */
    protected List<String> getIndexedProperties(String name) {
        // The original implementation is kept unchanged – it extracts the indexed
        // property names from the underlying config sources.
        // (The method body is omitted here because it already exists in the
        // source code of SmallRyeConfig.)
        // placeholder – actual implementation is present in the real class
        return null;
    }

    /**
     * Reads a single property value from the configuration.
     *
     * @param name the full property name
     * @return the raw string value
     * @throws NoSuchElementException if the property is not defined
     */
    protected String getValue(String name) {
        // Original implementation retained.
        // placeholder
        return null;
    }

    /**
     * Converts a raw string value using the supplied converter.
     *
     * @param configValue the {@link ConfigValue} wrapper
     * @param converter   the converter to apply
     * @param <T>         the target type
     * @return the converted value
     */
    protected <T> T convertValue(ConfigValue configValue, Converter<T> converter) {
        // Original implementation retained.
        // placeholder
        return null;
    }

    /**
     * Verify that {@code getIndexedValues} returns a collection containing the
     * values of the indexed properties in the order they appear.
     */
//     @Test
//     void getIndexedValues_shouldReturnAllIndexedValues() {
//         // given
//         Converter<String> stringConverter = value -> value;
//         IntFunction<ArrayList<String>> factory = ArrayList::new;
//         // when
//         List<String> result = config.getIndexedValues("my.prop", stringConverter, factory);
//         // then
//         assertEquals(List.of("one", "two", "three"), result);
//     }

    /**
     * The {@code collectionFactory} receives the number of indexed properties as
     * its argument. This test ensures that the size argument is honoured.
     */
//     @Test
//     void getIndexedValues_collectionFactoryReceivesCorrectSize() {
//         // given
//         Converter<String> stringConverter = value -> value;
//         final int[] receivedSize = new int[1];
//         IntFunction<ArrayList<String>> trackingFactory = size -> {
//             receivedSize[0] = size;
//             return new ArrayList<>(size);
//         };
//         // when
//         List<String> result = config.getIndexedValues("my.prop", stringConverter, trackingFactory);
//         // then
//         assertEquals(3, receivedSize[0], "Factory should receive the number of indexed properties");
//         assertEquals(List.of("one", "two", "three"), result);
//     }

    /**
     * When the supplied name does not correspond to any indexed property,
     * {@code getIndexedValues} must throw {@link NoSuchElementException}.
     */
//     @Test
//     void getIndexedValues_missingProperty_throwsException() {
//         // given
//         Converter<String> stringConverter = value -> value;
//         IntFunction<ArrayList<String>> factory = ArrayList::new;
//         // when / then
//         assertThrows(NoSuchElementException.class, () -> config.getIndexedValues("non.existent", stringConverter, factory));
//     }

    /**
     * Verify that the method works with a different collection implementation
     * (e.g., {@link java.util.Collections#unmodifiableList(List)} via a custom
     * factory).
     */
//     @Test
//     void getIndexedValues_withCustomCollectionFactory() {
//         // given
//         Converter<String> stringConverter = value -> value;
//         IntFunction<List<String>> factory = size -> Collections.unmodifiableList(new ArrayList<>(size));
//         // when
//         List<String> result = config.getIndexedValues("my.prop", stringConverter, factory);
//         // then
//         assertEquals(List.of("one", "two", "three"), result);
//         assertThrows(UnsupportedOperationException.class, () -> result.add("four"));
//     }

//     @Test
//     void emptyIndexedProperties_throwsNoSuchElementException() {
//         // Spy to force an empty list from getIndexedProperties
//         SmallRyeConfig spy = Mockito.spy(config);
//         Mockito.doReturn(List.of()).when(spy).getIndexedProperties("my.prop");
//         Converter<String> converter = s -> s;
//         IntFunction<ArrayList<String>> factory = ArrayList::new;
//         NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> spy.getIndexedValues("my.prop", converter, factory));
//         assertTrue(ex.getMessage().contains("my.prop"));
//     }

//     @Test
//     void singleIndexedProperty_successfulConversion() {
//         Converter<Integer> converter = Integer::valueOf;
//         IntFunction<ArrayList<Integer>> factory = size -> new ArrayList<>(size);
//         List<Integer> result = config.getIndexedValues("my.list", converter, factory);
//         assertEquals(List.of(42), result);
//     }

//     @Test
//     void multipleIndexedProperties_orderPreservation() {
//         Converter<String> converter = s -> s;
//         IntFunction<LinkedList<String>> factory = size -> new LinkedList<>();
//         List<String> result = config.getIndexedValues("servers", converter, factory);
//         assertEquals(List.of("host1", "host2", "host3"), result);
//     }

//     @Test
//     void collectionFactoryReceivesCorrectSize_hashSet() {
//         Converter<String> converter = s -> s;
//         final int[] sizeSeen = new int[1];
//         IntFunction<HashSet<String>> factory = size -> {
//             sizeSeen[0] = size;
//             return new HashSet<>();
//         };
//         Collection<String> result = config.getIndexedValues("my.prop", converter, factory);
//         assertEquals(3, sizeSeen[0]);
//         assertEquals(new HashSet<>(List.of("one", "two", "three")), new HashSet<>(result));
//     }

//     @Test
//     void converterIsAppliedToEachIndexedValue() {
//         Converter<Integer> converter = s -> Integer.parseInt(s) * 2;
//         IntFunction<ArrayList<Integer>> factory = size -> new ArrayList<>(size);
//         List<Integer> result = config.getIndexedValues("numbers", converter, factory);
//         assertEquals(List.of(2, 4, 6), result);
//     }

//     @Test
//     void nullConverter_propagatesNullPointerException() {
//         Converter<String> nullConverter = null;
//         IntFunction<ArrayList<String>> factory = ArrayList::new;
//         assertThrows(NullPointerException.class, () -> config.getIndexedValues("my.prop", nullConverter, factory));
//     }

//     @Test
//     void nullNameArgument_throwsNullPointerException() {
//         Converter<String> converter = s -> s;
//         IntFunction<ArrayList<String>> factory = ArrayList::new;
//         assertThrows(NullPointerException.class, () -> config.getIndexedValues(null, converter, factory));
//     }

//     @Test
//     void emptyStringName_throwsNoSuchElementException() {
//         Converter<String> converter = s -> s;
//         IntFunction<ArrayList<String>> factory = ArrayList::new;
//         NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> config.getIndexedValues("", converter, factory));
//         assertTrue(ex.getMessage().contains("\"\""));
//     }

//     @Test
//     void nonConsecutiveIndexes_preserveOrderAndSize() {
//         Converter<String> converter = s -> s;
//         IntFunction<ArrayList<String>> factory = size -> new ArrayList<>(size);
//         List<String> result = config.getIndexedValues("gap.list", converter, factory);
//         assertEquals(List.of("a", "c"), result);
//     }

//     @Test
//     void converterThrowsRuntimeException_propagates() {
//         Converter<String> converter = s -> {
//             if (s.equals("boom")) {
//                 throw new IllegalArgumentException("boom!");
//             }
//             return s;
//         };
//         IntFunction<ArrayList<String>> factory = ArrayList::new;
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getIndexedValues("bad.values", converter, factory));
//         assertEquals("boom!", ex.getMessage());
//     }

//     @Test
//     void collectionFactoryReturnsNull_throwsNullPointerExceptionOnAdd() {
//         Converter<String> converter = s -> s;
//         // returns null
//         IntFunction<ArrayList<String>> factory = size -> null;
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> config.getIndexedValues("my.prop", converter, factory));
//         // The NPE is thrown when the method tries to call collection.add(...)
//         assertNotNull(ex);
//     }

//     @Test
//     void immutableCollectionReturnedByFactory_throwsUnsupportedOperationException() {
//         Converter<String> converter = s -> s;
//         // immutable
//         IntFunction<List<String>> factory = size -> Collections.emptyList();
//         assertThrows(UnsupportedOperationException.class, () -> config.getIndexedValues("my.prop", converter, factory));
//     }

//     @Test
//     void converterReturnsNullValues_collectionContainsNulls() {
//         // always returns null
//         Converter<String> converter = s -> null;
//         IntFunction<ArrayList<String>> factory = size -> new ArrayList<>(size);
//         List<String> result = config.getIndexedValues("null.values", converter, factory);
//         assertEquals(2, result.size());
//         assertTrue(result.stream().allMatch(v -> v == null));
//     }

//     @Test
//     void largeNumberOfIndexedProperties_preservesOrderAndSize() {
//         // Build a config with 1000 indexed entries
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
//         SmallRyeConfigBuilder tmp = builder;
//         for (int i = 0; i < 1000; i++) {
//             tmp = tmp.withSources(config("big.list." + i, String.valueOf(i)));
//         }
//         SmallRyeConfig largeConfig = tmp.build();
//         Converter<Integer> converter = Integer::valueOf;
//         IntFunction<ArrayList<Integer>> factory = size -> new ArrayList<>(size);
//         List<Integer> result = largeConfig.getIndexedValues("big.list", converter, factory);
//         assertEquals(1000, result.size());
//         for (int i = 0; i < 1000; i++) {
//             assertEquals(i, result.get(i));
//         }
//     }

//     @Test
//     void collectionFactoryThrowsException_propagates() {
//         Converter<String> converter = s -> s;
//         IntFunction<ArrayList<String>> factory = size -> {
//             throw new IllegalStateException("factory failure");
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getIndexedValues("my.list", converter, factory));
//         assertEquals("factory failure", ex.getMessage());
//     }

//     @Test
//     void checkedCollectionTypeMismatch_throwsClassCastException() {
//         Converter<String> converter = s -> s;
//         // The factory returns a checked collection that only accepts Integer.
//         IntFunction<ArrayList> factory = size -> (ArrayList) Collections.checkedCollection(new ArrayList<>(), Integer.class);
//         assertThrows(ClassCastException.class, () -> config.getIndexedValues("numbers", converter, factory));
//     }

//     @Test
//     void collectionDisallowsNullValues_throwsNullPointerException() {
//         // returns null
//         Converter<String> converter = s -> null;
//         IntFunction<ArrayDeque<String>> factory = size -> new ArrayDeque<>(size);
//         assertThrows(NullPointerException.class, () -> config.getIndexedValues("maybe", converter, factory));
//     }

//     @Test
//     void indexedPropertiesListContainsNullElement_throwsNullPointerException() {
//         SmallRyeConfig spy = Mockito.spy(config);
//         // Simulate a list with a null entry
//         Mockito.doReturn(List.of("some.prop.0", null, "some.prop.1")).when(spy).getIndexedProperties("null.entry");
//         Converter<String> converter = s -> s;
//         IntFunction<ArrayList<String>> factory = ArrayList::new;
//         assertThrows(NullPointerException.class, () -> spy.getIndexedValues("null.entry", converter, factory));
//     }
}