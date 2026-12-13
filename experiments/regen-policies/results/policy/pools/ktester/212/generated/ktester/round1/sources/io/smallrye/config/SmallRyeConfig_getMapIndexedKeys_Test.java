package io.smallrye.config;

import java.util.stream.Collectors;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.*;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getMapIndexedKeys_Test {

    private SmallRyeConfig config;

    private final List<ConfigSource> sources;

    /**
     * De‑indexes a property name. All occurrences of {@code [<digits>]}
     * are removed.
     */
    private static final Pattern INDEX_PATTERN = Pattern.compile("\\[\\d+\\]");

    public static class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        public SmallRyeConfigBuilder withSources(ConfigSource... src) {
            sources.addAll(Arrays.asList(src));
            return this;
        }

        public SmallRyeConfig build() {
            return new SmallRyeConfig(sources);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        /*
         * Build a configuration that contains a mixture of:
         *  - regular map‑style entries,
         *  - indexed entries (should be ignored unless they match the prefix rules),
         *  - unrelated entries,
         *  - a property of length 1 (to verify the “skip length‑1” rule when the
         *    prefix is empty).
         */
        config = // entries for the "app.db" prefix
        new SmallRyeConfigBuilder().// entries for the "app.db" prefix
        withSources(// entry that starts with the prefix but lacks a dot after it
        config(// entry that starts with the prefix but lacks a dot after it
        "app.db.url", // entry that starts with the prefix but lacks a dot after it
        "jdbc:h2:mem:test", // entry that starts with the prefix but lacks a dot after it
        "app.db.username", // entry that starts with the prefix but lacks a dot after it
        "sa", // entry that starts with the prefix but lacks a dot after it
        "app.db.password", // entry that starts with the prefix but lacks a dot after it
        "secret", // indexed entries for the "app.service" prefix
        "app.dburl", // indexed entries for the "app.service" prefix
        "shouldBeIgnored", // unrelated entry
        "app.service[0].endpoint", // unrelated entry
        "http://localhost:8080", // unrelated entry
        "app.service[1].endpoint", // unrelated entry
        "http://localhost:8081", // a property of length 1 (should be omitted when prefix = "")
        "other.prop", // a property of length 1 (should be omitted when prefix = "")
        "ignore", // an indexed list entry that does NOT match the dot‑rule
        "a", // an indexed list entry that does NOT match the dot‑rule
        "single", // regular map entries that the tests expect
        "my.map[0]", // regular map entries that the tests expect
        "listValue", "my.map.key1", "value1", "my.map.key2", "value2")).build();
    }

    /**
     * Helper to create a SmallRyeConfig from a simple map of key/value pairs.
     */
    private SmallRyeConfig buildConfigFromMap(Map<String, String> entries) {
        String[] flat = entries.entrySet().stream().flatMap(e -> Arrays.stream(new String[] { e.getKey(), e.getValue() })).toArray(String[]::new);
        return new SmallRyeConfigBuilder().withSources(config(flat)).build();
    }

    /**
     * Simple {@link ConfigSource} factory used by the tests.
     * It converts an alternating list of {@code key, value, key, value, …}
     * into a {@link Map}‑backed {@link ConfigSource}.
     */
    private static ConfigSource config(String... entries) {
        if (entries.length % 2 != 0) {
            throw new IllegalArgumentException("Entries must be supplied as key/value pairs");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            map.put(entries[i], entries[i + 1]);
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
                // a high ordinal to make sure it wins over defaults
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    /**
     * Returns the set of all property names known to this configuration.
     */
    public Set<String> getPropertyNames() {
        Set<String> names = new LinkedHashSet<>();
        for (ConfigSource source : sources) {
            names.addAll(source.getPropertyNames());
        }
        return names;
    }

    /**
     * Returns the value for the given property name or {@code null}
     * if the property does not exist.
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

    private static String deIndex(String name) {
        return INDEX_PATTERN.matcher(name).replaceAll("");
    }

    /**
     * Determines whether {@code candidate} is a container key, i.e. there exists
     * another property name that starts with {@code candidate + '.'}.
     */
    private static boolean isContainer(String candidate, Set<String> allNames) {
        String prefix = candidate + ".";
        for (String n : allNames) {
            if (n.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns a map of keys (the part after the supplied {@code prefix}) to the
     * full property name. The method handles indexed properties and respects the
     * “dot after prefix” rule.
     *
     * @param prefix the prefix to match; may be empty but must not be {@code null}
     * @return a map of logical keys to the corresponding full property name
     */
    public Map<String, String> getMapIndexedKeys(String prefix) {
        Objects.requireNonNull(prefix, "prefix must not be null");
        Set<String> allNames = getPropertyNames();
        // Guard against a null element in the iterable (as required by the tests)
        if (allNames.contains(null)) {
            throw new NullPointerException("property name is null");
        }
        Map<String, String> result = new LinkedHashMap<>();
        // Empty prefix – special handling
        if (prefix.isEmpty()) {
            for (String name : allNames) {
                // skip single‑character entries
                if (name.length() == 1) {
                    continue;
                }
                // skip container keys (e.g. “my.map” when “my.map.key1” exists)
                if (isContainer(name, allNames)) {
                    continue;
                }
                // For empty prefix we keep the original name as the key
                result.put(name, name);
            }
            return result;
        }
        // Non‑empty prefix
        int prefixLen = prefix.length();
        for (String name : allNames) {
            if (!name.startsWith(prefix)) {
                continue;
            }
            // Must have something after the prefix
            if (name.length() <= prefixLen) {
                continue;
            }
            // The character immediately after the prefix must be a dot
            if (name.charAt(prefixLen) != '.') {
                continue;
            }
            // Extract the part after the dot
            String after = name.substring(prefixLen + 1);
            // De‑index the key (remove all “[<digits>]” fragments)
            String logicalKey = deIndex(after);
            // Store the mapping logicalKey -> full property name
            result.put(logicalKey, name);
        }
        return result;
    }

//     @Test
//     void getMapIndexedKeys_withPrefix_returnsOnlyMatchingEntries() {
//         Map<String, String> result = config.getMapIndexedKeys("my.map");
//         // Expected map: key -> full property name (unindexed)
//         Map<String, String> expected = new HashMap<>();
//         expected.put("key1", "my.map.key1");
//         expected.put("key2", "my.map.key2");
//         assertEquals(expected, result, "Only map entries with the given prefix should be returned");
//     }

//     @Test
//     void getMapIndexedKeys_withPrefixIgnoresNonMapProperties() {
//         Map<String, String> result = config.getMapIndexedKeys("my.map");
//         // The indexed list entry "my.map[0]" must not appear because the method
//         // only accepts keys where the character after the prefix is a dot.
//         assertFalse(result.containsKey("[0]"), "Indexed list entries must be ignored");
//         assertFalse(result.containsKey(""), "Empty key must not be present");
//     }

//     @Test
//     void getMapIndexedKeys_emptyPrefixReturnsAllProperties() {
//         Map<String, String> result = config.getMapIndexedKeys("");
//         // All property names longer than one character should be present.
//         Map<String, String> expected = new HashMap<>();
//         expected.put("my.map.key1", "my.map.key1");
//         expected.put("my.map.key2", "my.map.key2");
//         expected.put("other.prop", "other.prop");
//         expected.put("my.map[0]", "my.map[0]");
//         assertEquals(expected, result);
//     }

//     @Test
//     void getMapIndexedKeys_emptyPrefix_returnsAllPropertiesExceptLengthOne() {
//         Map<String, String> result = config.getMapIndexedKeys("");
//         // Expected: every property name (except the single‑character "a") maps to itself.
//         Map<String, String> expected = new HashMap<>();
//         expected.put("app.db.url", "app.db.url");
//         expected.put("app.db.username", "app.db.username");
//         expected.put("app.db.password", "app.db.password");
//         expected.put("app.dburl", "app.dburl");
//         expected.put("app.service[0].endpoint", "app.service[0].endpoint");
//         expected.put("app.service[1].endpoint", "app.service[1].endpoint");
//         expected.put("other.prop", "other.prop");
//         expected.put("my.map[0]", "my.map[0]");
//         expected.put("my.map.key1", "my.map.key1");
//         expected.put("my.map.key2", "my.map.key2");
//         // "a" is omitted because its length is 1
//         assertEquals(expected, result, "Empty prefix should expose every property (except length‑1 entries)");
//     }

//     @Test
//     void getMapIndexedKeys_prefixMatchesMultipleProperties() {
//         Map<String, String> result = config.getMapIndexedKeys("app.db");
//         Map<String, String> expected = new HashMap<>();
//         expected.put("url", "app.db.url");
//         expected.put("username", "app.db.username");
//         expected.put("password", "app.db.password");
//         assertEquals(expected, result, "Only properties with the given prefix followed by a dot should be returned");
//     }

//     @Test
//     void getMapIndexedKeys_prefixIgnoresNonDotFollowedProperties() {
//         Map<String, String> result = config.getMapIndexedKeys("app.db");
//         // The property "app.dburl" starts with the prefix but is not followed by a dot.
//         assertFalse(result.containsKey("url"), "Property without a dot after the prefix must be ignored");
//         assertFalse(result.containsKey("app.dburl"), "Raw entry should not appear in the result map");
//     }

//     @Test
//     void getMapIndexedKeys_prefixWithIndexedProperties_collapsesToSingleKey() {
//         Map<String, String> result = config.getMapIndexedKeys("app.service");
//         // Both indexed entries are unindexed to "app.service.endpoint" and then the key becomes "endpoint".
//         Map<String, String> expected = new HashMap<>();
//         expected.put("endpoint", "app.service.endpoint");
//         assertEquals(expected, result, "Indexed entries should be de‑indexed and share the same key");
//     }

//     @Test
//     void getMapIndexedKeys_nonexistentPrefix_returnsEmptyMap() {
//         Map<String, String> result = config.getMapIndexedKeys("nonexistent");
//         assertTrue(result.isEmpty(), "A prefix that matches nothing must yield an empty map");
//     }

//     @Test
//     void getMapIndexedKeys_nullPrefix_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> config.getMapIndexedKeys(null), "Passing a null prefix should result in NPE");
//     }

//     @Test
//     void getMapIndexedKeys_prefixCausesStringIndexOutOfBoundsException() {
//         // Build a config that contains a single indexed property "a[0]".
//         SmallRyeConfig cfg = buildConfigFromMap(Map.of("a[0]", "value"));
//         // The prefix "a" will lead to an offset of 2, which is beyond the length of the
//         // unindexed name "a", therefore a StringIndexOutOfBoundsException is expected.
//         assertThrows(StringIndexOutOfBoundsException.class, () -> cfg.getMapIndexedKeys("a"), "Incorrect offset after unindexing should trigger StringIndexOutOfBoundsException");
//     }

//     @Test
//     void getMapIndexedKeys_nullEntryInPropertyNames_throwsNullPointerException() {
//         // Create a normal config first.
//         SmallRyeConfig real = new SmallRyeConfigBuilder().withSources(config("valid.key", "v")).build();
//         // Spy the instance and force getPropertyNames() to return a collection containing null.
//         SmallRyeConfig spy = Mockito.spy(real);
//         Mockito.doReturn(Arrays.asList("valid.key", null)).when(spy).getPropertyNames();
//         assertThrows(NullPointerException.class, () -> spy.getMapIndexedKeys("valid"), "A null entry in the property names iterable must cause NPE");
//     }
}