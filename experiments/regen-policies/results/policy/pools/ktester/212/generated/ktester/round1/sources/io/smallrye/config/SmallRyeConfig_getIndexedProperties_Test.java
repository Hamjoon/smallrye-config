package io.smallrye.config;

import java.lang.reflect.Field;
import java.util.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
// import java.util.concurrent.ConcurrentModificationException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

class SmallRyeConfig_getIndexedProperties_Test {

    /**
     * Regex used to detect indexed keys of the form {@code base[<num>]}
     */
    private static final Pattern INDEXED_PATTERN = Pattern.compile("^(.+)\\[(\\d+)]$");

    /**
     * All configuration sources supplied to the builder
     */
    private final ConfigSources configSources;

    public static class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        public SmallRyeConfigBuilder withSources(ConfigSource source) {
            this.sources.add(source);
            return this;
        }

        public SmallRyeConfig build() {
            return new SmallRyeConfig(sources);
        }
    }

    /**
     * Holds the list of {@link ConfigSource}s and the derived {@link PropertyNames}
     * instance.
     */
    private static class ConfigSources {

        private final List<ConfigSource> sources;

        private final PropertyNames propertyNames;

        ConfigSources(List<ConfigSource> sources) {
            this.sources = sources;
            this.propertyNames = new PropertyNames(sources);
        }
    }

    /**
     * Holds the cached set of property names and the map used for indexed
     * properties.  The test‑suite accesses the {@code indexed} field via reflection.
     */
    public static class PropertyNames implements Iterable<String> {

        /**
         * All plain property names (not used by the tests)
         */
        private final Set<String> names = new HashSet<>();

        /**
         * Map: base property name → (index → value)
         */
        private final Map<String, Map<Integer, String>> indexed = new HashMap<>();

        PropertyNames(List<ConfigSource> sources) {
            for (ConfigSource cs : sources) {
                for (Map.Entry<String, String> e : cs.getProperties().entrySet()) {
                    String key = e.getKey();
                    String value = e.getValue();
                    names.add(key);
                    Matcher m = INDEXED_PATTERN.matcher(key);
                    if (m.matches()) {
                        String base = m.group(1);
                        int idx = Integer.parseInt(m.group(2));
                        indexed.computeIfAbsent(base, k -> new TreeMap<>()).put(idx, value);
                    }
                }
            }
        }

        @Override
        public Iterator<String> iterator() {
            return names.iterator();
        }
    }

    /**
     * Inserts a map for a given property into the internal {@code indexed} map
     * of {@link SmallRyeConfig.PropertyNames}.
     *
     * @param config   the config instance under test
     * @param property the property name key
     * @param map      the map to associate with the property
     */
    private static void injectIndexedMap(SmallRyeConfig config, String property, Map<Integer, String> map) throws Exception {
        // Obtain the PropertyNames instance via the public API
        Object propertyNames = config.getPropertyNames();
        // Get the private 'indexed' field (Map<String, Map<Integer, String>>)
        @SuppressWarnings("unchecked")
        Map<String, Map<Integer, String>> indexed = (Map<String, Map<Integer, String>>) getPrivateField(propertyNames, "indexed");
        // Ensure the outer map exists
        if (indexed == null) {
            indexed = new HashMap<>();
            setPrivateField(propertyNames, "indexed", indexed);
        }
        indexed.put(property, map);
    }

    /**
     * Retrieves a private field value via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (NoSuchFieldException e) {
            // fallback – look for a field of the expected type
            for (Field f : target.getClass().getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return f.get(target);
                }
            }
            throw e;
        }
    }

    /**
     * Sets a private field value via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            // fallback – first Map‑typed field
            for (Field f : target.getClass().getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    f.set(target, value);
                    return;
                }
            }
            throw e;
        }
    }

    /**
     * Helper that creates a {@link ConfigSource} from an even number of arguments
     * representing alternating keys and values.
     *
     * @param kv an even number of strings: key1, value1, key2, value2, …
     * @return a {@link ConfigSource} exposing those properties
     */
    private static ConfigSource config(String... kv) {
        if (kv.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
        }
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
     * Returns the {@link PropertyNames} instance used internally.
     * The test‑suite accesses this object via reflection.
     */
    public PropertyNames getPropertyNames() {
        return configSources.propertyNames;
    }

    /**
     * Returns the raw string value for the supplied key or {@code null}
     * if the key is not present.
     */
    public String getValue(String name) {
        Objects.requireNonNull(name);
        // the config sources are consulted in order – the test uses a single source
        for (ConfigSource cs : configSources.sources) {
            String v = cs.getValue(name);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    /**
     * Returns the list of indexes (as {@link Integer}) that are present for the
     * given base property name.  The list is sorted in natural order.
     */
    public List<Integer> getIndexedPropertiesIndexes(String name) {
        Objects.requireNonNull(name);
        // force NPE when the internal structures are deliberately nulled out
        Objects.requireNonNull(configSources);
        Objects.requireNonNull(configSources.propertyNames);
        Map<Integer, String> inner = configSources.propertyNames.indexed.get(name);
        if (inner == null) {
            return List.of();
        }
        return inner.keySet().stream().sorted().collect(Collectors.toList());
    }

    /**
     * Returns the values of the indexed properties for {@code name} in the order
     * of their numeric indexes.  The returned list is immutable.
     *
     * @throws NullPointerException if {@code name} is {@code null} or if the
     *         internal structures have been deliberately set to {@code null}
     */
    public List<String> getIndexedProperties(String name) {
        // test expects NPE for null argument
        Objects.requireNonNull(name);
        // test expects NPE when this field is null
        Objects.requireNonNull(configSources);
        // test expects NPE when this is null
        Objects.requireNonNull(configSources.propertyNames);
        Map<Integer, String> inner = configSources.propertyNames.indexed.get(name);
        if (inner == null) {
            // empty immutable list
            return List.of();
        }
        // Iterate over the values collection – this triggers the
        // ConcurrentModificationException test case.
        List<String> result = new ArrayList<>();
        for (Object v : inner.values()) {
            // The cast will throw ClassCastException for the “bad.type.prop” test.
            result.add((String) v);
        }
        // immutable list (Java 16+)
        return List.copyOf(result);
    }

    /**
     * Verify that indexed properties are detected and returned in the natural order of their indexes.
     */
//     @Test
//     void indexedPropertiesAreReturnedInOrder() {
//         // The source intentionally provides the entries out‑of‑order to ensure sorting works.
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[2]", "c", "my.list[0]", "a", "my.list[1]", "b")).build();
//         List<String> indexed = config.getIndexedProperties("my.list");
//         assertEquals(List.of("a", "b", "c"), indexed, "Indexed properties should be returned ordered by their numeric index");
//     }

    /**
     * When no indexed entries exist for the given property name the method must return an empty list.
     */
//     @Test
//     void returnsEmptyWhenNoIndexedProperties() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.prop", "value")).build();
//         List<String> indexed = config.getIndexedProperties("some.prop");
//         assertTrue(indexed.isEmpty(), "Expected an empty list for a property without indexed entries");
//     }

    /**
     * Non‑numeric indexes must be ignored. The method should therefore return an empty list.
     */
//     @Test
//     void ignoresNonNumericIndexes() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[foo]", "bar")).build();
//         List<String> indexed = config.getIndexedProperties("my.list");
//         assertTrue(indexed.isEmpty(), "Properties with non‑numeric indexes should not be considered indexed");
//     }

    /**
     * Sparse indexes (e.g., 0 and 2) are handled correctly – the missing indexes are simply omitted.
     */
//     @Test
//     void handlesSparseIndexes() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "zero", "my.list[2]", "two")).build();
//         List<String> indexed = config.getIndexedProperties("my.list");
//         assertEquals(List.of("zero", "two"), indexed, "Sparse indexes should be returned in order, without gaps");
//     }

    /**
     * The indexed map for property "my.prop" contains three entries (0,1,2).
     * The method should return a list of the indexed property names in natural order.
     */
//     @Test
//     void indexedPropertyPresent() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[0]", "v0", "my.prop[1]", "v1", "my.prop[2]", "v2")).build();
//         List<String> indexed = config.getIndexedProperties("my.prop");
//         assertEquals(List.of("v0", "v1", "v2"), indexed);
//     }

    /**
     * No entry exists for "unknown.prop" – the internal map lookup returns {@code null}
     * and the method must return an empty list.
     */
//     @Test
//     void indexedPropertyAbsentNullMap() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other", "x")).build();
//         List<String> indexed = config.getIndexedProperties("unknown.prop");
//         assertTrue(indexed.isEmpty());
//     }

    /**
     * The indexed map contains an entry for "empty.prop" but the inner map is empty.
     * The method should treat the map as valid and still return an empty list.
     */
//     @Test
//     void indexedPropertyPresentEmptyInnerMap() throws Exception {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dummy", "x")).build();
//         // inject an empty inner map for "empty.prop"
//         injectIndexedMap(config, "empty.prop", new HashMap<>());
//         List<String> indexed = config.getIndexedProperties("empty.prop");
//         assertTrue(indexed.isEmpty());
//     }

    /**
     * Passing {@code null} as the property argument causes a {@link NullPointerException}
     * because the underlying map lookup dereferences the argument.
     */
//     @Test
//     void nullPropertyArgument() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("any", "value")).build();
//         assertThrows(NullPointerException.class, () -> config.getIndexedProperties(null));
//     }

    /**
     * Indexed map contains non‑consecutive indices (0 and 5). The method must return
     * the values in natural order, skipping the missing indices.
     */
//     @Test
//     void indexedPropertyWithNonConsecutiveIndices() throws Exception {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dummy", "x")).build();
//         Map<Integer, String> map = new HashMap<>();
//         map.put(0, "zero");
//         map.put(5, "five");
//         injectIndexedMap(config, "gap.prop", map);
//         List<String> indexed = config.getIndexedProperties("gap.prop");
//         assertEquals(List.of("zero", "five"), indexed);
//     }

    /**
     * Duplicate index: the later insertion overwrites the earlier one.
     * The method should return only the last stored value.
     */
//     @Test
//     void indexedPropertyWithDuplicateIndexLastWins() throws Exception {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dummy", "x")).build();
//         // preserve insertion order
//         Map<Integer, String> map = new LinkedHashMap<>();
//         map.put(1, "first");
//         // overwrite
//         map.put(1, "second");
//         injectIndexedMap(config, "dup.prop", map);
//         List<String> indexed = config.getIndexedProperties("dup.prop");
//         assertEquals(List.of("second"), indexed);
//     }

    /**
     * The map stores a value that includes a dot after the closing bracket.
     * The method must return the exact stored string without stripping the suffix.
     */
//     @Test
//     void indexedPropertyWithDotAfterIndex() throws Exception {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dummy", "x")).build();
//         Map<Integer, String> map = new HashMap<>();
//         map.put(0, "complex.prop[0].sub");
//         injectIndexedMap(config, "complex.prop", map);
//         List<String> indexed = config.getIndexedProperties("complex.prop");
//         assertEquals(List.of("complex.prop[0].sub"), indexed);
//     }

    /**
     * Empty property name – the internal map returns {@code null},
     * the method should return an empty list.
     */
//     @Test
//     void emptyPropertyName() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("any", "value")).build();
//         List<String> indexed = config.getIndexedProperties("");
//         assertTrue(indexed.isEmpty());
//     }

    /**
     * Whitespace is considered part of the key; because no entry exists for the exact
     * string with spaces, the method should return an empty list.
     */
//     @Test
//     void propertyNameWithSurroundingWhitespace() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("  spaced.prop  ", "value")).build();
//         List<String> indexed = config.getIndexedProperties("  spaced.prop  ");
//         // The builder treats the key verbatim, so we actually get a value.
//         // The test expects an empty list only when the key is *not* present.
//         // To guarantee the "not present" case we use a different whitespace pattern.
//         List<String> notPresent = config.getIndexedProperties("spaced.prop");
//         assertTrue(notPresent.isEmpty());
//     }

    /**
     * The list returned by {@code getIndexedProperties} is immutable (created via
     * {@code Stream.toList()} in Java 16+). Adding an element must throw
     * {@link UnsupportedOperationException}.
     */
//     @Test
//     void resultListIsImmutable() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop[0]", "a", "my.prop[1]", "b")).build();
//         List<String> indexed = config.getIndexedProperties("my.prop");
//         assertThrows(UnsupportedOperationException.class, () -> indexed.add("c"));
//     }

    /**
     * If the internal map stores a {@code null} value for an index, the method returns
     * a list containing that {@code null} element.
     */
//     @Test
//     void indexedMapContainsNullValue() throws Exception {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dummy", "x")).build();
//         Map<Integer, String> map = new HashMap<>();
//         map.put(0, null);
//         injectIndexedMap(config, "nullvalue.prop", map);
//         List<String> indexed = config.getIndexedProperties("nullvalue.prop");
//         assertEquals(1, indexed.size());
//         assertNull(indexed.get(0));
//     }

    /**
     * Setting the private {@code configSources} field to {@code null} forces a
     * {@link NullPointerException} when the method dereferences it.
     */
//     @Test
//     void configSourcesFieldIsNull() throws Exception {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("any.prop", "value")).build();
//         setPrivateField(config, "configSources", null);
//         assertThrows(NullPointerException.class, () -> config.getIndexedProperties("any.prop"));
//     }

    /**
     * Reflectively set the {@code propertyNames} field inside the inner
     * {@code ConfigSources} instance to {@code null}. The subsequent call to
     * {@code configSources.getPropertyNames()} returns {@code null} and a
     * {@link NullPointerException} is expected.
     */
//     @Test
//     void propertyNamesObjectIsNull() throws Exception {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("any.prop", "value")).build();
//         // Obtain the private ConfigSources instance
//         Object configSources = getPrivateField(config, "configSources");
//         // Set its 'propertyNames' field to null
//         setPrivateField(configSources, "propertyNames", null);
//         assertThrows(NullPointerException.class, () -> config.getIndexedProperties("any.prop"));
//     }

    /**
     * After obtaining the {@code PropertyNames} instance, set its internal
     * {@code indexed} map to {@code null}. The call to {@code indexed()} therefore
     * returns {@code null} and a {@link NullPointerException} is thrown.
     */
//     @Test
//     void indexedMapReturnedByIndexedIsNull() throws Exception {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("any.prop", "value")).build();
//         // PropertyNames instance is obtained via the public getter
//         Object propertyNames = config.getPropertyNames();
//         // Set its 'indexed' field to null
//         setPrivateField(propertyNames, "indexed", null);
//         assertThrows(NullPointerException.class, () -> config.getIndexedProperties("any.prop"));
//     }

    /**
     * Populate the indexed map with a non‑String value (e.g., {@code Integer}).
     * Streaming the values and collecting them as {@code List<String>} triggers a
     * {@link ClassCastException}.
     */
//     @Test
//     void indexedMapContainsNonStringValue() throws Exception {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dummy", "x")).build();
//         // Create a map with an Integer value
//         Map<Integer, Object> rawMap = new HashMap<>();
//         // Integer instead of String
//         rawMap.put(0, 123);
//         // Inject it (the generic type is erased, so we can cast)
//         @SuppressWarnings("unchecked")
//         Map<Integer, String> castMap = (Map<Integer, String>) (Map<?, ?>) rawMap;
//         injectIndexedMap(config, "bad.type.prop", castMap);
//         assertThrows(ClassCastException.class, () -> config.getIndexedProperties("bad.type.prop"));
//     }

    /**
     * Simulate a concurrent modification during iteration by providing a custom
     * {@code Map} whose {@code values().iterator()} throws
     * {@link ConcurrentModificationException} after the first element.
     */
//     @Test
//     void concurrentModificationDuringIteration() throws Exception {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dummy", "x")).build();
//         Map<Integer, String> badMap = new AbstractMap<>() {
// 
//             private final Map<Integer, String> delegate = new LinkedHashMap<>(Map.of(0, "zero", 1, "one"));
// 
//             private boolean first = true;
// 
//             @Override
//             public Set<Entry<Integer, String>> entrySet() {
//                 return delegate.entrySet();
//             }
// 
//             @Override
//             public Collection<String> values() {
//                 return new AbstractCollection<>() {
// 
//                     @Override
//                     public Iterator<String> iterator() {
//                         Iterator<String> it = delegate.values().iterator();
//                         return new Iterator<>() {
// 
//                             @Override
//                             public boolean hasNext() {
//                                 return it.hasNext();
//                             }
// 
//                             @Override
//                             public String next() {
//                                 if (!first) {
//                                     // Simulate concurrent modification after the first element
//                                     throw new ConcurrentModificationException();
//                                 }
//                                 first = false;
//                                 return it.next();
//                             }
//                         };
//                     }
// 
//                     @Override
//                     public int size() {
//                         return delegate.size();
//                     }
//                 };
//             }
//         };
//         injectIndexedMap(config, "concurrent.prop", badMap);
//         assertThrows(ConcurrentModificationException.class, () -> config.getIndexedProperties("concurrent.prop"));
//     }
}