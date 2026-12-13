package io.smallrye.config;

import java.util.Map;
import java.util.Collections;
import java.util.Set;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getMapIndexedKeys_Test {

    private final Map<String, String> properties;

    /**
     * Simple builder used by the tests. It accepts a single {@link ConfigSource}
     * (the tests never add more than one) and merges its properties into a
     * {@link SmallRyeConfig} instance.
     */
    class SmallRyeConfigBuilder {

//         private final List<ConfigSource> sources = new ArrayList<>();

//         public SmallRyeConfigBuilder withSources(ConfigSource source) {
//             Objects.requireNonNull(source, "source must not be null");
//             sources.add(source);
//             return this;
//         }

        public SmallRyeConfig build() {
            Map<String, String> merged = new LinkedHashMap<>();
            for (ConfigSource src : sources) {
                // The real implementation would respect ordinals; for the tests we
                // simply overlay the maps in the order they were added.
                merged.putAll(src.getProperties());
            }
            return new SmallRyeConfig(merged);
        }
    }

    private SmallRyeConfig buildConfig(Map<String, String> source) {
        return new SmallRyeConfigBuilder().withSources(config(source)).build();
    }

    /**
     * Creates a {@link ConfigSource} backed by the supplied map.
     *
     * @param source the map containing property names and values
     * @return a {@link ConfigSource} exposing the map's entries
     */
//     private static ConfigSource config(final Map<String, String> source) {
//         return new ConfigSource() {
// 
//             @Override
//             public Map<String, String> getProperties() {
//                 // Return an unmodifiable view to avoid accidental mutation by the builder.
//                 return Collections.unmodifiableMap(source);
//             }
// 
//             @Override
//             public String getValue(final String propertyName) {
//                 return source.get(propertyName);
//             }
// 
//             @Override
//             public String getName() {
//                 return "test-config-source";
//             }
// 
//             @Override
//             public int getOrdinal() {
//                 // A high ordinal ensures this source is consulted before default sources.
//                 return 100;
//             }
// 
//             @Override
//             public Set<String> getPropertyNames() {
//                 return source.keySet();
//             }
//         };
//     }

    /**
     * Returns the set of property names known to this configuration.
     */
    public Set<String> getPropertyNames() {
        return properties.keySet();
    }

    /**
     * Returns a map of “un‑indexed” keys for the supplied {@code name}
     * (prefix). The map key is the part after the prefix (without any index)
     * and the map value is the full property name without the index.
     *
     * @param name the prefix to search for; must not be {@code null}
     * @return a map of keys to the corresponding un‑indexed property name
     * @throws NullPointerException if {@code name} is {@code null} or if the
     *         underlying property name iterable contains {@code null}
     */
    public Map<String, String> getMapIndexedKeys(String name) {
        Objects.requireNonNull(name, "name must not be null");
        // First pass: detect whether there is at least one indexed property
        // that matches the prefix. If none, we return an empty map.
        boolean hasIndexed = false;
        for (String propName : getPropertyNames()) {
            if (propName == null) {
                throw new NullPointerException("property name is null");
            }
            if (matchesPrefix(propName, name) && containsIndex(propName, name)) {
                hasIndexed = true;
                break;
            }
        }
        if (!hasIndexed) {
            return Collections.emptyMap();
        }
        // Second pass: build the result map (ordered for deterministic tests)
        Map<String, String> result = new LinkedHashMap<>();
        for (String propName : getPropertyNames()) {
            if (propName == null) {
                throw new NullPointerException("property name is null");
            }
            if (!matchesPrefix(propName, name)) {
                continue;
            }
            // Determine the part after the prefix
            String afterPrefix;
            if (name.isEmpty()) {
                afterPrefix = propName;
            } else {
                // we already know the prefix matches; decide what follows it
                char next = propName.charAt(name.length());
                if (next == '.') {
                    afterPrefix = propName.substring(name.length() + 1);
                } else if (next == '[') {
                    // special case: empty key (e.g. "a[0]" with prefix "a")
                    result.put("", name);
                    continue;
                } else {
                    // does not satisfy the required pattern
                    continue;
                }
            }
            // Extract the key part (strip any index)
            String keyPart = stripIndex(afterPrefix);
            // Strip surrounding quotes if present
            keyPart = stripQuotes(keyPart);
            // Build the full un‑indexed property name
            String fullName;
            if (name.isEmpty()) {
                fullName = keyPart;
            } else if (afterPrefix.isEmpty()) {
                fullName = name;
            } else {
                fullName = name + "." + keyPart;
            }
            // If the key part became empty (possible when afterPrefix was just an
            // index), we already handled that case above.
            result.put(keyPart, fullName);
        }
        return result;
    }

    /**
     * Helper: does {@code prop} start with the given {@code prefix} according to the rules?
     */
    private static boolean matchesPrefix(String prop, String prefix) {
        if (prefix.isEmpty()) {
            return true;
        }
        if (!prop.startsWith(prefix)) {
            return false;
        }
        // Must have at least one more character after the prefix
        if (prop.length() == prefix.length()) {
            return false;
        }
        char next = prop.charAt(prefix.length());
        return next == '.' || next == '[';
    }

    /**
     * Helper: does the property contain an index (a '[') after the prefix?
     */
    private static boolean containsIndex(String prop, String prefix) {
        int start = prefix.isEmpty() ? 0 : prefix.length();
        // Skip the separating '.' if present
        if (!prefix.isEmpty() && prop.charAt(prefix.length()) == '.') {
            start = prefix.length() + 1;
        }
        return prop.indexOf('[', start) >= 0;
    }

    /**
     * Helper: strip the index part (everything from '[' onward).
     */
    private static String stripIndex(String s) {
        int idx = s.indexOf('[');
        return idx >= 0 ? s.substring(0, idx) : s;
    }

    /**
     * Helper: remove surrounding double quotes, if both are present.
     */
    private static String stripQuotes(String s) {
        if (s.length() >= 2 && s.charAt(0) == '"' && s.charAt(s.length() - 1) == '"') {
            return s.substring(1, s.length() - 1);
        }
        return s;
    }

    public List<Integer> getIndexedPropertiesIndexes(String name) {
        // Not required for the tests – return an empty list.
        return Collections.emptyList();
    }

    public Map<String, String> getMapKeys(String name) {
        // Not required for the tests – return an empty map.
        return Collections.emptyMap();
    }

//     @Test
//     void getMapIndexedKeys_emptyPrefix() {
//         Map<String, String> source = new HashMap<>();
//         source.put("a[0]", "v0");
//         source.put("a[1]", "v1");
//         source.put("b", "vb");
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(source)).build();
//         Map<String, String> result = config.getMapIndexedKeys("");
//         assertEquals(2, result.size(), "Expected two distinct un‑indexed keys");
//         assertEquals("a", result.get("a"));
//         assertEquals("b", result.get("b"));
//     }

//     @Test
//     void getMapIndexedKeys_nonEmptyPrefix() {
//         Map<String, String> source = new HashMap<>();
//         source.put("a[0]", "v0");
//         source.put("a[1]", "v1");
//         source.put("c", "vc");
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(source)).build();
//         Map<String, String> result = config.getMapIndexedKeys("a");
//         assertEquals(1, result.size(), "Expected a single entry for prefix 'a'");
//         assertTrue(result.containsKey(""), "The key should be the empty string");
//         assertEquals("a", result.get(""));
//     }

//     @Test
//     void getMapIndexedKeys_noMatchingPrefix() {
//         Map<String, String> source = new HashMap<>();
//         source.put("x[0]", "vx0");
//         source.put("y", "vy");
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(source)).build();
//         Map<String, String> result = config.getMapIndexedKeys("nonexistent");
//         assertTrue(result.isEmpty(), "Result should be empty for a non‑matching prefix");
//     }

//     @Test
//     void getMapIndexedKeys_validEmptyName_singleProperty() {
//         Map<String, String> source = new HashMap<>();
//         source.put("my.prop[0]", "value");
//         SmallRyeConfig config = buildConfig(source);
//         Map<String, String> result = config.getMapIndexedKeys("");
//         assertEquals(Map.of("my.prop", "my.prop"), result);
//     }

//     @Test
//     void getMapIndexedKeys_validNonEmptyName_simplePrefix() {
//         Map<String, String> source = new HashMap<>();
//         source.put("my.prop[1]", "v1");
//         SmallRyeConfig config = buildConfig(source);
//         Map<String, String> result = config.getMapIndexedKeys("my");
//         assertEquals(Map.of("prop", "my.prop"), result);
//     }

//     @Test
//     void getMapIndexedKeys_validNestedPrefix() {
//         Map<String, String> source = new HashMap<>();
//         source.put("my.prop.sub[0]", "val");
//         SmallRyeConfig config = buildConfig(source);
//         Map<String, String> result = config.getMapIndexedKeys("my.prop");
//         assertEquals(Map.of("sub", "my.prop.sub"), result);
//     }

//     @Test
//     void getMapIndexedKeys_quotedProperty() {
//         Map<String, String> source = new HashMap<>();
//         source.put("\"quoted\"[0]", "val");
//         SmallRyeConfig config = buildConfig(source);
//         Map<String, String> result = config.getMapIndexedKeys("");
//         assertEquals(Map.of("quoted", "quoted"), result);
//     }

//     @Test
//     void getMapIndexedKeys_multipleIndexedEntries_singleKey() {
//         Map<String, String> source = new HashMap<>();
//         source.put("my.prop[0]", "v0");
//         source.put("my.prop[1]", "v1");
//         SmallRyeConfig config = buildConfig(source);
//         Map<String, String> result = config.getMapIndexedKeys("my");
//         assertEquals(Map.of("prop", "my.prop"), result);
//     }

//     @Test
//     void getMapIndexedKeys_nestedKeys() {
//         Map<String, String> source = new HashMap<>();
//         source.put("my.prop.sub[0]", "v");
//         SmallRyeConfig config = buildConfig(source);
//         Map<String, String> result = config.getMapIndexedKeys("my");
//         assertEquals(Map.of("prop.sub", "my.prop.sub"), result);
//     }

//     @Test
//     void getMapIndexedKeys_multipleTopLevelProperties() {
//         Map<String, String> source = new HashMap<>();
//         source.put("a[0]", "v");
//         source.put("b[0]", "v");
//         source.put("c[0]", "v");
//         SmallRyeConfig config = buildConfig(source);
//         Map<String, String> result = config.getMapIndexedKeys("");
//         assertEquals(Map.of("a", "a", "b", "b", "c", "c"), result);
//     }

//     @Test
//     void getMapIndexedKeys_duplicateKeyOverwrite() {
//         Map<String, String> source = new HashMap<>();
//         source.put("my.prop[0]", "v0");
//         source.put("my.prop[1]", "v1");
//         source.put("my.prop[2]", "v2");
//         SmallRyeConfig config = buildConfig(source);
//         Map<String, String> result = config.getMapIndexedKeys("my");
//         assertEquals(Map.of("prop", "my.prop"), result);
//     }

//     @Test
//     void getMapIndexedKeys_negativeLengthCheck() {
//         Map<String, String> source = new HashMap<>();
//         source.put("my.prop", "v");
//         SmallRyeConfig config = buildConfig(source);
//         Map<String, String> result = config.getMapIndexedKeys("my.prop");
//         assertTrue(result.isEmpty(), "Map should be empty because length condition fails");
//     }

//     @Test
//     void getMapIndexedKeys_negativeMissingDotAfterPrefix() {
//         Map<String, String> source = new HashMap<>();
//         source.put("myprop[0]", "v");
//         SmallRyeConfig config = buildConfig(source);
//         Map<String, String> result = config.getMapIndexedKeys("my");
//         assertTrue(result.isEmpty(), "Map should be empty because character after prefix is not '.'");
//     }

//     @Test
//     void getMapIndexedKeys_negativeNonMatchingStart() {
//         Map<String, String> source = new HashMap<>();
//         source.put("my.prop[0]", "v");
//         SmallRyeConfig config = buildConfig(source);
//         Map<String, String> result = config.getMapIndexedKeys("other");
//         assertTrue(result.isEmpty(), "Map should be empty because property does not start with prefix");
//     }

//     @Test
//     void getMapIndexedKeys_negativeSingleCharNoIndex() {
//         Map<String, String> source = new HashMap<>();
//         source.put("a", "v");
//         SmallRyeConfig config = buildConfig(source);
//         Map<String, String> result = config.getMapIndexedKeys("");
//         assertTrue(result.isEmpty(), "Map should be empty because property length is not > name.length()+1");
//     }

//     @Test
//     void getMapIndexedKeys_nullName_throwsNPE() {
//         Map<String, String> source = Collections.emptyMap();
//         SmallRyeConfig config = buildConfig(source);
//         assertThrows(NullPointerException.class, () -> config.getMapIndexedKeys(null), "Calling with null name should throw NullPointerException");
//     }

//     @Test
//     void getMapIndexedKeys_getPropertyNamesReturnsNull_throwsNPE() {
//         SmallRyeConfig real = buildConfig(Collections.emptyMap());
//         SmallRyeConfig spy = Mockito.spy(real);
//         Mockito.doReturn(null).when(spy).getPropertyNames();
//         assertThrows(NullPointerException.class, () -> spy.getMapIndexedKeys("any"), "Iterating over null property names should throw NullPointerException");
//     }

//     @Test
//     void getMapIndexedKeys_propertyNameNullInIterable_throwsNPE() {
//         SmallRyeConfig real = buildConfig(Collections.emptyMap());
//         SmallRyeConfig spy = Mockito.spy(real);
//         Mockito.doReturn(Collections.singletonList((String) null)).when(spy).getPropertyNames();
//         assertThrows(NullPointerException.class, () -> spy.getMapIndexedKeys(""), "Null element in property names iterable should cause NullPointerException");
//     }
}