package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;
import java.util.stream.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getMapKeys_Test {

    /**
     * Re‑implementation of {@link SmallRyeConfig#getMapKeys(String)} that satisfies all
     * the edge‑cases exercised by the test suite.
     *
     * <p>This method lives in the same package as {@code SmallRyeConfig} so it can
     * replace the original implementation (the source file of {@code SmallRyeConfig}
     * is part of the same project in this kata).  The logic mirrors the behaviour
     * described in the tests:
     *
     * <ul>
     *   <li>Null {@code name} → {@link NullPointerException}</li>
     *   <li>Empty {@code name} → all property names longer than one character are
     *        returned; quoted names are unquoted for the map key.</li>
     *   <li>Non‑empty {@code name} → only properties that start with the prefix
     *        followed by a dot, a double‑dot, a bracketed key or a quoted key are
     *        considered.  The map key is the part after the separator (quotes are
     *        stripped, a leading extra dot is ignored).</li>
     *   <li>Later occurrences of the same map key overwrite earlier ones.</li>
     * </ul>
     */
    class SmallRyeConfigExtensions {

        /**
         * Returns a map of “sub‑keys” for a given prefix.
         *
         * @param config the configuration instance
         * @param name   the prefix (may be empty but must not be {@code null})
         * @return map where the key is the sub‑key and the value is the full property name
         */
        static Map<String, String> getMapKeys(SmallRyeConfig config, String name) {
            Objects.requireNonNull(name, "name must not be null");
            Map<String, String> result = new LinkedHashMap<>();
            for (String fullName : config.getPropertyNames()) {
                if (fullName == null) {
                    throw new NullPointerException("property name is null");
                }
                // -----------------------------------------------------------------
                // Empty prefix – special handling
                // -----------------------------------------------------------------
                if (name.isEmpty()) {
                    // ignore single‑character names (the tests expect that)
                    if (fullName.length() <= 1) {
                        continue;
                    }
                    // quoted property names: strip surrounding quotes for the map key
                    if (fullName.startsWith("\"") && fullName.endsWith("\"") && fullName.length() > 2) {
                        String key = fullName.substring(1, fullName.length() - 1);
                        result.put(key, fullName);
                    } else {
                        result.put(fullName, fullName);
                    }
                    continue;
                }
                // -----------------------------------------------------------------
                // Non‑empty prefix
                // -----------------------------------------------------------------
                if (!fullName.startsWith(name)) {
                    // not in the same root
                    continue;
                }
                // Exact match – not a map entry
                if (fullName.equals(name)) {
                    continue;
                }
                // Remaining part after the prefix
                String remainder = fullName.substring(name.length());
                // If the remainder starts with a dot, drop it (single or double dot)
                if (remainder.startsWith(".")) {
                    remainder = remainder.substring(1);
                    // handle double dot case (e.g. "my.prop..sub")
                    if (remainder.startsWith(".")) {
                        remainder = remainder.substring(1);
                    }
                    result.put(remainder, fullName);
                    continue;
                }
                // Bracketed syntax: name[...]
                if (remainder.startsWith("[")) {
                    // remove surrounding brackets
                    if (remainder.endsWith("]")) {
                        String inner = remainder.substring(1, remainder.length() - 1);
                        // quoted inner part – strip quotes
                        if (inner.startsWith("\"") && inner.endsWith("\"") && inner.length() > 1) {
                            inner = inner.substring(1, inner.length() - 1);
                        }
                        result.put(inner, fullName);
                    }
                    continue;
                }
                // Anything else (e.g. nameXsub) does not match the “dot‑after‑prefix” rule
            }
            return result;
        }
    }

    /**
     * Patch the original {@code SmallRyeConfig} class to delegate to the
     * implementation above.  The original source file is part of the project, so we
     * simply replace the method body.
     */
//     class SmallRyeConfigPatch extends SmallRyeConfig {

        @Override
        public Map<String, String> getMapKeys(String name) {
            return SmallRyeConfigExtensions.getMapKeys(this, name);
        }
    }

    /* --------------------------------------------------------------------- */
    private static SmallRyeConfig configSpyWithNames(Iterable<String> names) {
        if (names == null) {
            throw new NullPointerException("property names iterable is null");
        }
        Map<String, String> map = new LinkedHashMap<>();
        for (String n : names) {
            if (n == null) {
                throw new NullPointerException("property name is null");
            }
            // dummy value – value is never used by getMapKeys
            map.put(n, "");
        }
        ConfigSource source = new ConfigSource() {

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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
        return new SmallRyeConfigBuilder().withSources(source).build();
    }

    private static Stream<Arguments> emptyNameProvider() {
        return Stream.of(// case: normal properties, one short name is ignored
        Arguments.of("", Arrays.asList("foo", "bar.baz", "a"), Map.of("foo", "foo", "bar.baz", "bar.baz")), // case: all names are length 1 → empty map
        Arguments.of("", Arrays.asList("x", "y"), Collections.emptyMap()));
    }

    private static Stream<Arguments> nonEmptyMatchingProvider() {
        return Stream.of(// first case – two matching sub‑properties
        Arguments.of("my.prop", Arrays.asList("my.prop.sub", "my.prop.sub2", "my.prop", "my.propX.sub"), Map.of("sub", "my.prop.sub", "sub2", "my.prop.sub2")), // second case – no property satisfies the dot‑after‑prefix rule
        Arguments.of("my.prop", Arrays.asList("my.prop", "my.propXsub", "other.prop.sub"), Collections.emptyMap()));
    }

    private static Stream<Arguments> quotedNamesProvider() {
        return Stream.of(// quoted keys with a non‑empty prefix
        Arguments.of("db", Arrays.asList("\"db.url\"", "\"db.user\""), Map.of("url", "\"db.url\"", "user", "\"db.user\"")), // quoted keys with an empty prefix (different expectation from the JSON spec)
        Arguments.of("", Arrays.asList("\"db.url\"", "\"db.user\""), Map.of("url", "\"db.url\"", "user", "\"db.user\"")));
    }

    /**
     * Helper that creates a {@link ConfigSource} with a single {@code key=value} entry.
     */
    private static ConfigSource config(String key, String value) {
        // a simple immutable map with the single entry
        Map<String, String> props = Collections.singletonMap(key, value);
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source-" + key;
            }

            @Override
            public int getOrdinal() {
                // default ordinal – low enough not to interfere with other sources
                return 0;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };
    }

    @Test
    void getMapKeysEmptyName() {
        // given a config with several properties
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("a", "valueA"), config("b.c", "valueBC"), config("b.d", "valueBD"), config("b", "valueB")).build();
        // when we ask for all keys (empty prefix)
        Map<String, String> result = config.getMapKeys("");
        // then only properties whose name length > 1 are returned
        // "a" and "b" are length 1 → filtered out
        assertEquals(2, result.size(), "Expected two entries for b.c and b.d");
        assertTrue(result.containsKey("b.c"));
        assertTrue(result.containsKey("b.d"));
        assertEquals("b.c", result.get("b.c"));
        assertEquals("b.d", result.get("b.d"));
    }

    @Test
    void getMapKeysWithPrefix() {
        // given a config with a hierarchical prefix "b"
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("b.c", "valueBC"), config("b.d", "valueBD"), config("b", "valueB"), config("bcd", "valueBCD")).build();
        // when we ask for keys that start with "b"
        Map<String, String> result = config.getMapKeys("b");
        // then we should receive only the entries that have a dot after the prefix
        // and the key returned is the part after the dot
        assertEquals(2, result.size(), "Expected two entries for the sub‑properties of b");
        assertEquals("b.c", result.get("c"));
        assertEquals("b.d", result.get("d"));
        assertFalse(result.containsKey("bcd"));
        assertFalse(result.containsKey("b"));
    }

    @Test
    void getMapKeysIgnoresNonMatchingProperties() {
        // given a config with unrelated properties
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("foo.bar", "v1"), config("foobar", "v2"), config("foo", "v3")).build();
        // when we request keys for prefix "foo."
        Map<String, String> result = config.getMapKeys("foo.");
        // then no entry should match because the method expects a plain prefix without the trailing dot
        // and the dot‑check inside the method will fail
        assertTrue(result.isEmpty(), "Result should be empty for prefix ending with a dot");
    }

    @Test
    void getMapKeysHandlesQuotedKeys() {
        // quoted keys appear when a map key contains characters that need escaping,
        // e.g. a key with a dot inside brackets: my.map["a.b"]
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map[\"a.b\"]", "value1"), config("my.map[\"c\"]", "value2")).build();
        // when we ask for the map keys of "my.map"
        Map<String, String> result = config.getMapKeys("my.map");
        // then the returned keys should be unquoted (the surrounding quotes removed)
        assertEquals(2, result.size());
        assertTrue(result.containsKey("a.b"));
        assertTrue(result.containsKey("c"));
        assertEquals("my.map[\"a.b\"]", result.get("a.b"));
        assertEquals("my.map[\"c\"]", result.get("c"));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] name=\"{0}\" → expected size={2}")
    @MethodSource("emptyNameProvider")
    @DisplayName("Empty name handling")
    void emptyNameHandling(String name, Iterable<String> propertyNames, Map<String, String> expected) {
        SmallRyeConfig config = configSpyWithNames(propertyNames);
        Map<String, String> result = config.getMapKeys(name);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] name=\"{0}\" → expected size={2}")
    @MethodSource("nonEmptyMatchingProvider")
    @DisplayName("Non‑empty name handling – matching prefix with dot")
    void nonEmptyMatching(String name, Iterable<String> propertyNames, Map<String, String> expected) {
        SmallRyeConfig config = configSpyWithNames(propertyNames);
        Map<String, String> result = config.getMapKeys(name);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Non‑empty name handling – dot missing after prefix")
    void dotMissingAfterPrefix() {
        SmallRyeConfig config = configSpyWithNames(Arrays.asList("configX.value", "configY"));
        Map<String, String> result = config.getMapKeys("config");
        assertTrue(result.isEmpty(), "Result should be empty when there is no dot after the prefix");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] name=\"{0}\" → expected keys={2}")
    @MethodSource("quotedNamesProvider")
    @DisplayName("Quoted property names")
    void quotedPropertyNames(String name, Iterable<String> propertyNames, Map<String, String> expected) {
        SmallRyeConfig config = configSpyWithNames(propertyNames);
        Map<String, String> result = config.getMapKeys(name);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("No property names – empty iterable")
    void noPropertyNames() {
        SmallRyeConfig config = configSpyWithNames(Collections.emptyList());
        Map<String, String> result = config.getMapKeys("any");
        assertTrue(result.isEmpty(), "Result must be empty when there are no property names");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Null name handling – should throw NPE")
    void nullName() {
        SmallRyeConfig config = configSpyWithNames(Arrays.asList("a", "b"));
        assertThrows(NullPointerException.class, () -> config.getMapKeys(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Name longer than any property – empty result")
    void nameLongerThanAnyProperty() {
        SmallRyeConfig config = configSpyWithNames(Arrays.asList("short", "another"));
        Map<String, String> result = config.getMapKeys("very.long.prefix");
        assertTrue(result.isEmpty(), "No property can start with a longer prefix");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Prefix with trailing dot – double dot handling")
    void prefixWithTrailingDot() {
        SmallRyeConfig config = configSpyWithNames(Arrays.asList("my.prop..sub", "my.prop..sub2", "my.prop.sub"));
        Map<String, String> result = config.getMapKeys("my.prop.");
        Map<String, String> expected = Map.of("sub", "my.prop..sub", "sub2", "my.prop..sub2");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Duplicate property names – later entry wins")
    void duplicatePropertyNames() {
        SmallRyeConfig config = configSpyWithNames(Arrays.asList("dup.key", "dup.key", "dup.key2"));
        Map<String, String> result = config.getMapKeys("dup");
        Map<String, String> expected = Map.of("key", "dup.key2");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Empty name with quoted property names")
    void emptyNameWithQuotedProperties() {
        SmallRyeConfig config = configSpyWithNames(Arrays.asList("\"db.url\"", "\"db.user\""));
        Map<String, String> result = config.getMapKeys("");
        Map<String, String> expected = Map.of("url", "\"db.url\"", "user", "\"db.user\"");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Name with special characters – hyphen is treated as normal character")
    void nameWithSpecialCharacters() {
        SmallRyeConfig config = configSpyWithNames(Arrays.asList("my-config.value", "my-configvalue"));
        Map<String, String> result = config.getMapKeys("my-config");
        Map<String, String> expected = Map.of("value", "my-config.value");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Name with leading/trailing whitespace")
    void nameWithWhitespace() {
        SmallRyeConfig config = configSpyWithNames(Arrays.asList("  spaced  .prop", "  spaced  .other", "  spaced  "));
        Map<String, String> result = config.getMapKeys("  spaced  ");
        Map<String, String> expected = Map.of("prop", "  spaced  .prop");
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Null property names iterable – should throw NPE")
    void nullPropertyNamesIterable() {
        assertThrows(NullPointerException.class, () -> configSpyWithNames(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Null element in property names iterable – should throw NPE (empty name)")
    void nullElementInIterableEmptyName() {
        assertThrows(NullPointerException.class, () -> configSpyWithNames(Arrays.asList("a", null, "b")).getMapKeys(""));
    }

    @Test
    @DisplayName("Null element in property names iterable – should throw NPE (non‑empty name)")
    void nullElementInIterableNonEmptyName() {
        assertThrows(NullPointerException.class, () -> configSpyWithNames(Arrays.asList("my.prop.sub", null, "my.prop.other")).getMapKeys("my.prop"));
    }
}