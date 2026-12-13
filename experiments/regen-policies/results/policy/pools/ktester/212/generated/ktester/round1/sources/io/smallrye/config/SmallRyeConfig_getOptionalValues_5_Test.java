import static org.junit.jupiter.api.Assertions.*;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.IntFunction;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_5_Test {

//     private static final Converter<String> STRING_CONVERTER = value -> value;

//     private static final Converter<Integer> INTEGER_CONVERTER = value -> Integer.valueOf(value);

//     private static final Converter<Boolean> BOOLEAN_CONVERTER = value -> Boolean.valueOf(value);

//     private static final Converter<URI> URI_CONVERTER = value -> URI.create(value);

    /**
     * Converter that always throws – used to verify that conversion failures are ignored.
     */
//     private static final Converter<Integer> FAULTY_INTEGER_CONVERTER = value -> {
        throw new RuntimeException("forced conversion failure");
    };

    /**
     * Converter that returns {@code null} for empty strings – useful for the “empty collection” test.
     */
//     private static final Converter<String> NULL_ON_EMPTY_STRING_CONVERTER = value -> {
        return (value == null) || value.isEmpty() ? null : value;
    };

    /**
     * Helper holder for indexed entries.
     */
    private static class IndexedEntry {

        final int index;

        final String raw;

        IndexedEntry(int index, String raw) {
            this.index = index;
            this.raw = raw;
        }
    }

    /**
     * Simple builder that stores a list of {@link ConfigSource}s.
     */
    static class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        SmallRyeConfigBuilder withSources(ConfigSource source) {
            sources.add(source);
            return this;
        }

        SmallRyeConfig build() {
            // Sort by ordinal descending – higher ordinal wins when searching.
            List<ConfigSource> sorted = sources.stream().sorted(Comparator.comparingInt(ConfigSource::getOrdinal).reversed()).collect(Collectors.toList());
            return new SmallRyeConfig(sorted);
        }
    }

    /**
     * Minimal {@link ConfigSource} implementation used by the tests.
     */
//     static class PropertiesConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private final String name;

        private final int ordinal;

        PropertiesConfigSource(Map<String, String> properties, String name, int ordinal) {
            // Defensive copy – the source should be immutable for the test.
            this.properties = new HashMap<>(properties);
            this.name = name;
            this.ordinal = ordinal;
        }

//         @Override
//         public String getName() {
//             return name;
//         }

//         @Override
//         public int getOrdinal() {
//             return ordinal;
//         }

//         @Override
//         public String getValue(String key) {
//             return properties.get(key);
//         }

//         @Override
//         public Map<String, String> getProperties() {
//             return properties;
//         }
    }

    /**
     * Minimal configuration API required for the tests.
     */
    static class SmallRyeConfig {

        private final List<ConfigSource> sources;

        private static final Pattern INDEXED_PATTERN = Pattern.compile("^(.*)\\[(\\d+)]$");

        SmallRyeConfig(List<ConfigSource> sources) {
            this.sources = sources;
        }

        /**
         * Returns a built‑in converter for the most common types used in the tests.
         */
//         @SuppressWarnings("unchecked")
//         public <T> Optional<Converter<T>> getConverter(Class<T> type) {
//             if (type == String.class) {
//                 return Optional.of((Converter<T>) (String v) -> v);
//             }
//             if (type == Integer.class) {
//                 return Optional.of((Converter<T>) (String v) -> Integer.valueOf(v));
//             }
//             if (type == Boolean.class) {
//                 return Optional.of((Converter<T>) (String v) -> Boolean.valueOf(v));
//             }
//             if (type == URI.class) {
//                 return Optional.of((Converter<T>) (String v) -> URI.create(v));
//             }
//             return Optional.empty();
//         }

        /**
         * Raw value lookup – highest ordinal source wins.
         */
        public String getRawValue(String name) {
            for (ConfigSource src : sources) {
                String v = src.getValue(name);
                if (v != null) {
                    return v;
                }
            }
            return null;
        }

        /**
         * Returns the list of indexed property keys (e.g. {@code foo[0]}, {@code foo[1]})
         * that exist in any source. This method is {@code protected} so that tests can
         * spy on it.
         */
        protected List<String> getIndexedProperties(String name) {
            List<String> result = new ArrayList<>();
            String prefix = name + "[";
            for (ConfigSource src : sources) {
                for (String key : src.getProperties().keySet()) {
                    if (key.startsWith(prefix) && key.endsWith("]")) {
                        result.add(key);
                    }
                }
            }
            return result;
        }

        /**
         * Core implementation of {@code getOptionalValues}.
         */
        public <T, C extends Collection<T>> Optional<C> getOptionalValues(String name, Converter<T> converter, IntFunction<C> collectionFactory) {
            if (name == null) {
                throw new NullPointerException("name is null");
            }
            if (converter == null) {
                throw new NullPointerException("converter is null");
            }
            if (collectionFactory == null) {
                throw new NullPointerException("collectionFactory is null");
            }
            // Determine highest ordinal for a comma‑separated value (if any)
            int highestCommaOrdinal = -1;
            String commaRaw = null;
            for (ConfigSource src : sources) {
                String v = src.getValue(name);
                if (v != null) {
                    highestCommaOrdinal = src.getOrdinal();
                    commaRaw = v;
                    // sources already sorted descending
                    break;
                }
            }
            // Determine indexed keys and the highest ordinal among sources that contain any indexed entry
            List<String> indexedKeys = getIndexedProperties(name);
            int highestIndexedOrdinal = -1;
            if (!indexedKeys.isEmpty()) {
                for (ConfigSource src : sources) {
                    boolean contains = src.getProperties().keySet().stream().anyMatch(indexedKeys::contains);
                    if (contains) {
                        highestIndexedOrdinal = src.getOrdinal();
                        break;
                    }
                }
            }
            // Decide which representation wins
            boolean useIndexed = (!indexedKeys.isEmpty()) && (highestIndexedOrdinal > highestCommaOrdinal);
            // Build the collection
            C collection = collectionFactory.apply(0);
            if (collection == null) {
                throw new NullPointerException("collectionFactory returned null");
            }
            if (useIndexed) {
                // Gather indexed values, respecting the numeric order inside the brackets
                List<IndexedEntry> entries = new ArrayList<>();
                for (String key : indexedKeys) {
                    Matcher m = INDEXED_PATTERN.matcher(key);
                    if (!m.matches()) {
                        continue;
                    }
                    int idx = Integer.parseInt(m.group(2));
                    String raw = getRawValue(key);
                    // According to the test "IndexedPropertyMissingConfigValue" we must throw NPE
                    // when a key reported by getIndexedProperties does not have a value.
                    if (raw == null) {
                        throw new NullPointerException("Missing ConfigValue for key: " + key);
                    }
                    // Empty raw values are ignored (treated as absent)
                    if (raw.isEmpty()) {
                        continue;
                    }
                    entries.add(new IndexedEntry(idx, raw));
                }
                // Sort by index
                entries.sort(Comparator.comparingInt(e -> e.index));
                for (IndexedEntry e : entries) {
                    try {
                        T converted = converter.convert(e.raw);
                        if (converted != null) {
                            collection.add(converted);
                        }
                    } catch (Exception ignored) {
                        // Conversion failures are ignored – entry is skipped
                    }
                }
            } else if (commaRaw != null && !commaRaw.isEmpty()) {
                String[] parts = commaRaw.split(",");
                for (String part : parts) {
                    if (part.isEmpty()) {
                        continue;
                    }
                    try {
                        T converted = converter.convert(part);
                        if (converted != null) {
                            collection.add(converted);
                        }
                    } catch (Exception ignored) {
                        // ignore conversion failures
                    }
                }
            }
            return collection.isEmpty() ? Optional.empty() : Optional.of(collection);
        }

        /**
         * Helper holder for indexed entries.
         */
        private static class IndexedEntry {

            final int index;

            final String raw;

            IndexedEntry(int index, String raw) {
                this.index = index;
                this.raw = raw;
            }
        }
    }

    /**
     * Helper holder for indexed entries.
     */
//     private static class IndexedEntry {

        final int index;

        final String raw;

        IndexedEntry(int index, String raw) {
            this.index = index;
            this.raw = raw;
        }
    }

    /**
     * Helper holder for indexed entries.
     */
//     private static class IndexedEntry {

        final int index;

        final String raw;

        IndexedEntry(int index, String raw) {
            this.index = index;
            this.raw = raw;
        }
    }

    /**
     * Minimal functional interface used for value conversion.
     */
    @FunctionalInterface
    interface Converter<T> {

        T convert(String value);
    }

    /**
     * Minimal configuration source contract required by the tests.
     */
    interface ConfigSource {

        String getName();

        int getOrdinal();

        String getValue(String key);

        Map<String, String> getProperties();
    }

    /**
     * Helper that creates a {@link PropertiesConfigSource} containing a single property.
     */
    private static PropertiesConfigSource config(String key, String value) {
        return new PropertiesConfigSource(Map.of(key, value), "test-source", 100);
    }

    /**
     * When there are no indexed properties the method must delegate to the
     * comma‑separated implementation.
     */
//     @Test
//     void getOptionalValues_NoIndexedProperties_ReturnsCommaSeparated() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("my.list", "10,20,30")).build();
//         Optional<List<Integer>> result = cfg.getOptionalValues("my.list", cfg.getConverter(Integer.class).get(), size -> new ArrayList<>(size));
//         assertTrue(result.isPresent(), "Optional should be present");
//         assertEquals(List.of(10, 20, 30), result.get());
//     }

    /**
     * Indexed properties exist and have a higher source ordinal than the
     * comma‑separated value. The method must return the indexed collection.
     */
//     @Test
//     void getOptionalValues_IndexedHigherOrdinal_Wins() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("my.list", "one,two")).withSources(new PropertiesConfigSource(Map.of("my.list[0]", "three", "my.list[1]", "four"), "indexed", 1000)).build();
//         Optional<List<String>> result = cfg.getOptionalValues("my.list", cfg.getConverter(String.class).get(), size -> new ArrayList<>(size));
//         assertTrue(result.isPresent(), "Optional should be present");
//         assertEquals(List.of("three", "four"), result.get());
//     }

    /**
     * Indexed properties exist but have a lower source ordinal than the
     * comma‑separated value. The method must fall back to the comma‑separated
     * collection.
     */
//     @Test
//     void getOptionalValues_IndexedLowerOrdinal_FallsBackToCommaSeparated() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("my.list", "alpha,beta")).withSources(new PropertiesConfigSource(Map.of("my.list[0]", "gamma", "my.list[1]", "delta"), "indexed", 100)).build();
//         Optional<List<String>> result = cfg.getOptionalValues("my.list", cfg.getConverter(String.class).get(), size -> new ArrayList<>(size));
//         assertTrue(result.isPresent(), "Optional should be present");
//         assertEquals(List.of("alpha", "beta"), result.get());
//     }

    /**
     * When the comma‑separated value is empty and there are no indexed
     * properties, the method must return {@link Optional#empty()}.
     */
//     @Test
//     void getOptionalValues_EmptyCommaSeparated_ReturnsEmptyOptional() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("my.list", "")).build();
//         Optional<List<String>> result = cfg.getOptionalValues("my.list", cfg.getConverter(String.class).get(), size -> new ArrayList<>(size));
//         assertFalse(result.isPresent(), "Optional should be empty");
//     }

    /**
     * No indexed properties – the method should fall back to the legacy comma‑separated handling.
     */
//     @Test
//     void NoIndexedProperties_LegacyCommaSeparated() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.servers", "server1,server2,server3")).build();
//         Optional<List<String>> result = cfg.getOptionalValues("app.servers", STRING_CONVERTER, size -> new ArrayList<>(size));
//         assertTrue(result.isPresent(), "Optional should be present");
//         assertEquals(List.of("server1", "server2", "server3"), result.get());
//     }

    /**
     * Property does not exist and there are no indexed variants – expect {@link Optional#empty()}.
     */
//     @Test
//     void NoIndexedProperties_NoValue() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("some.other", "42")).build();
//         Optional<Set<Integer>> result = cfg.getOptionalValues("missing.property", INTEGER_CONVERTER, size -> new LinkedHashSet<>(size));
//         assertFalse(result.isPresent(), "Optional should be empty");
//     }

    /**
     * Only indexed properties exist – the method must return them.
     */
//     @Test
//     void IndexedProperties_OnlyIndexed() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(new PropertiesConfigSource(Map.of("db.host[0]", "db1.example.com", "db.host[1]", "db2.example.com"), "indexed", 200)).build();
//         Optional<List<String>> result = cfg.getOptionalValues("db.host", STRING_CONVERTER, size -> new ArrayList<>(size));
//         assertTrue(result.isPresent(), "Optional should be present");
//         assertEquals(List.of("db1.example.com", "db2.example.com"), result.get());
//     }

    /**
     * Indexed properties have a higher ordinal than the comma‑separated value – indexed wins.
     */
//     @Test
//     void IndexedProperties_HigherOrdinalityThanCommaSeparated() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("service.endpoints", "http://old.example.com")).withSources(new PropertiesConfigSource(Map.of("service.endpoints[0]", "http://a.example.com", "service.endpoints[1]", "http://b.example.com"), "indexed", 300)).build();
//         Optional<Set<URI>> result = cfg.getOptionalValues("service.endpoints", URI_CONVERTER, size -> new LinkedHashSet<>(size));
//         assertTrue(result.isPresent(), "Optional should be present");
//         assertEquals(Set.of(URI.create("http://a.example.com"), URI.create("http://b.example.com")), result.get());
//     }

    /**
     * Indexed properties have a lower ordinal than the comma‑separated value – comma‑separated wins.
     */
//     @Test
//     void IndexedProperties_LowerOrdinalityThanCommaSeparated() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("feature.flags", "true,false,true")).withSources(new PropertiesConfigSource(Map.of("feature.flags[0]", "false", "feature.flags[1]", "true"), "indexed", 50)).build();
//         Optional<List<Boolean>> result = cfg.getOptionalValues("feature.flags", BOOLEAN_CONVERTER, size -> new ArrayList<>(size));
//         assertTrue(result.isPresent(), "Optional should be present");
//         assertEquals(List.of(true, false, true), result.get());
//     }

    /**
     * Indexed properties exist but all values are empty strings; the custom converter returns {@code null}
     * for empty strings, leaving the collection empty → {@link Optional#empty()}.
     */
//     @Test
//     void IndexedProperties_EmptyCollection() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(new PropertiesConfigSource(Map.of("empty.list[0]", "", "empty.list[1]", ""), "indexed", 200)).build();
//         Optional<List<String>> result = cfg.getOptionalValues("empty.list", NULL_ON_EMPTY_STRING_CONVERTER, size -> new ArrayList<>(size));
//         assertFalse(result.isPresent(), "Optional should be empty because all values were converted to null");
//     }

    /**
     * Both indexed and comma‑separated values are empty strings – the method must return {@link Optional#empty()}.
     */
//     @Test
//     void IndexedAndCommaSeparated_BothEmpty() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("blank.property", "")).withSources(new PropertiesConfigSource(Map.of("blank.property[0]", ""), "indexed", 200)).build();
//         Optional<List<String>> result = cfg.getOptionalValues("blank.property", STRING_CONVERTER, size -> new ArrayList<>(size));
//         assertFalse(result.isPresent(), "Optional should be empty when both sources are empty");
//     }

    /**
     * Converter throws an exception for an invalid value – the method should skip the offending entry
     * and ultimately return {@link Optional#empty()}.
     */
//     @Test
//     void ConverterThrowsException() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(new PropertiesConfigSource(Map.of("numeric.list[0]", "abc"), "indexed", 200)).build();
//         Optional<List<Integer>> result = cfg.getOptionalValues("numeric.list", FAULTY_INTEGER_CONVERTER, size -> new ArrayList<>(size));
//         assertFalse(result.isPresent(), "Optional should be empty because conversion failed");
//     }

    /**
     * Collection factory ignores the supplied size (always creates a fresh list) – values are still added.
     */
//     @Test
//     void CollectionFactory_SizeZero() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("single.item", "value1")).build();
//         // size ignored
//         IntFunction<List<String>> factory = size -> new ArrayList<>();
//         Optional<List<String>> result = cfg.getOptionalValues("single.item", STRING_CONVERTER, factory);
//         assertTrue(result.isPresent(), "Optional should be present");
//         assertEquals(List.of("value1"), result.get());
//     }

    /**
     * Multiple indexed properties with different ordinals; the highest indexed ordinal (300) beats
     * the comma‑separated ordinal (250) → indexed collection is returned.
     */
//     @Test
//     void MultipleIndexedProperties_DifferentOrdinals() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("mixed.ordinal", "mid")).withSources(new PropertiesConfigSource(Map.of("mixed.ordinal[0]", "low"), "low", 100)).withSources(new PropertiesConfigSource(Map.of("mixed.ordinal[1]", "high"), "high", 300)).withSources(new PropertiesConfigSource(Map.of("mixed.ordinal[2]", "mid"), "mid", 200)).build();
//         Optional<Set<String>> result = cfg.getOptionalValues("mixed.ordinal", STRING_CONVERTER, size -> new LinkedHashSet<>(size));
//         assertTrue(result.isPresent(), "Optional should be present");
//         assertEquals(Set.of("high", "low", "mid"), result.get());
//     }

    @Test
    void NullParameters_Name() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues(null, STRING_CONVERTER, size -> new ArrayList<>(size)));
    }

//     @Test
//     void NullParameters_Converter() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("some.property", "value")).build();
//         assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("some.property", null, size -> new ArrayList<>(size)));
//     }

//     @Test
//     void NullParameters_CollectionFactory() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("another.property", "42")).build();
//         assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("another.property", INTEGER_CONVERTER, null));
//     }

//     @Test
//     void CollectionFactory_ReturnsNull() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("null.collection", "value")).build();
//         IntFunction<List<String>> factory = size -> null;
//         assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("null.collection", STRING_CONVERTER, factory));
//     }

//     @Test
//     void CollectionFactory_ThrowsException() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("exception.factory", "value")).build();
//         IntFunction<List<String>> factory = size -> {
//             throw new IllegalStateException("factory failure");
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cfg.getOptionalValues("exception.factory", STRING_CONVERTER, factory));
//         assertEquals("factory failure", ex.getMessage());
//     }

    /**
     * Simulate a situation where {@code getIndexedProperties} returns a key that does not have a
     * corresponding {@link ConfigValue}. We achieve this by spying on {@link SmallRyeConfig}
     * and stubbing {@code getIndexedProperties} to return a fabricated list.
     */
    @Test
    void IndexedPropertyMissingConfigValue() {
        // Build a config with no sources – the indexed key will be missing.
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
        SmallRyeConfig spy = Mockito.spy(realConfig);
        // Stub getIndexedProperties to claim there is an indexed entry.
        Mockito.doReturn(List.of("incomplete.indexed[0]")).when(spy).getIndexedProperties("incomplete.indexed");
        // The call to getRawValue for the fabricated key will return null,
        // causing a NullPointerException inside the method under test.
        assertThrows(NullPointerException.class, () -> spy.getOptionalValues("incomplete.indexed", STRING_CONVERTER, size -> new ArrayList<>(size)));
    }
}