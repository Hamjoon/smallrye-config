package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import io.smallrye.config.common.MapBackedConfigSource;
import java.util.*;
import java.util.stream.Collectors;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getMapKeys_Test {

    /**
     * The configuration instance used by the tests.
     */
    private SmallRyeConfig config;

    /**
     * Build a fresh {@link SmallRyeConfig} before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The helper method {@code config(...)} creates a {@link ConfigSource}
        // with the supplied key/value pairs.
        config = // a handful of properties that allow us to test different prefixes
        new SmallRyeConfigBuilder().// a handful of properties that allow us to test different prefixes
        withSources(// simple hierarchical keys
        config(// top‑level keys (used when the prefix is empty)
        "my.prop.1", // top‑level keys (used when the prefix is empty)
        "one", // top‑level keys (used when the prefix is empty)
        "my.prop.2", // top‑level keys (used when the prefix is empty)
        "two", // top‑level keys (used when the prefix is empty)
        "my.prop.extra", // top‑level keys (used when the prefix is empty)
        "extra", // top‑level keys (used when the prefix is empty)
        "my.other", "ignore", "alpha", "a", "beta", "b", "gamma", "c")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources to clean up – the config instance will be GC‑ed.
        config = null;
    }

    /* --------------------------------------------------------------------- */
    private static ConfigSource config(Object... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
        }
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(String.valueOf(keyValues[i]), String.valueOf(keyValues[i + 1]));
        }
        // Provide a minimal concrete ConfigSource implementation.
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(map);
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
                // Any positive ordinal is fine for the tests.
                return 100;
            }

            // The MicroProfile ConfigSource interface in the version used by the
            // test suite also declares a {@code getPropertyNames()} method.
            // Implement it to return the set of keys we have stored.
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(map.keySet());
            }
        };
    }

    private static List<Arguments> prefixMapProvider() {
        return // empty prefix – all keys longer than 1 character
        List.// empty prefix – all keys longer than 1 character
        of(// prefix "my" – only entries that have a dot after "my"
        Arguments.of("", Map.of("my.prop", "my.prop", "my.sub.prop", "my.sub.prop", "my.sub.prop2", "my.sub.prop2", "myprop", "myprop", "my.other", "my.other", "other.prop", "other.prop", "b.c", "b.c")), // prefix "my.sub" – entries after "my.sub."
        Arguments.of("my", Map.of("prop", "my.prop", "sub.prop", "my.sub.prop", "sub.prop2", "my.sub.prop2", "other", "my.other")), // prefix that matches nothing
        Arguments.of("my.sub", Map.of("prop", "my.sub.prop", "prop2", "my.sub.prop2")), Arguments.of("nonexistent", Collections.emptyMap()));
    }

    @Test
    void getMapKeysWithEmptyPrefix() {
        // When the prefix is empty, every property name whose length > 1 should be returned.
        Map<String, String> map = config.getMapKeys("");
        // We supplied 8 property names, all longer than 1 character.
        assertEquals(8, map.size(), "All property names should be present for empty prefix");
        // Verify that the map contains the expected entries (key == value for the simple case).
        assertTrue(map.containsKey("my.prop.1"));
        assertTrue(map.containsKey("my.prop.2"));
        assertTrue(map.containsKey("my.prop.extra"));
        assertTrue(map.containsKey("my.other"));
        assertTrue(map.containsKey("alpha"));
        assertTrue(map.containsKey("beta"));
        assertTrue(map.containsKey("gamma"));
        // The value stored should be the original property name.
        assertEquals("my.prop.1", map.get("my.prop.1"));
    }

    @Test
    void getMapKeysWithSpecificPrefix() {
        // Prefix "my.prop" should return only the keys that start with this prefix
        // followed by a dot and then the remainder of the key.
        Map<String, String> map = config.getMapKeys("my.prop");
        // Expected keys are the suffixes after "my.prop."
        assertEquals(3, map.size(), "Only three keys should match the prefix 'my.prop'");
        assertTrue(map.containsKey("1"));
        assertEquals("my.prop.1", map.get("1"));
        assertTrue(map.containsKey("2"));
        assertEquals("my.prop.2", map.get("2"));
        assertTrue(map.containsKey("extra"));
        assertEquals("my.prop.extra", map.get("extra"));
    }

    @Test
    void getMapKeysWhenNoMatchingPrefix() {
        // Prefix that does not match any property should yield an empty map.
        Map<String, String> map = config.getMapKeys("non.existing");
        assertTrue(map.isEmpty(), "No property matches the given prefix");
    }

    @Test
    void getMapKeysIgnoresNonHierarchicalNamesWhenPrefixIsEmpty() {
        // The method only includes property names whose length > (prefix length + 1).
        // For an empty prefix this means length > 1, so a single‑character name would be ignored.
        // Add a single‑character property to the config and verify it is not returned.
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("x", "single", "y.z", "two")).build();
        Map<String, String> map = cfg.getMapKeys("");
        assertEquals(2, map.size(), "Only property names longer than one character should be returned");
        assertFalse(map.containsKey("x"));
        assertTrue(map.containsKey("y.z"));
    }

    @Test
    void getMapKeysEmptyPrefixWithShortNames() {
        // Property "a" has length 1 and must be ignored.
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("a", "val", "b.c", "val2")).build();
        Map<String, String> result = cfg.getMapKeys("");
        assertEquals(1, result.size());
        assertTrue(result.containsKey("b.c"));
        assertEquals("b.c", result.get("b.c"));
    }

    @Test
    void getMapKeysNonEmptyPrefixWithDotSuffixes() {
        // Build a config containing the exact keys required for this scenario.
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("my.prop", "v1", "my.sub.prop", "v2", "my.other", "ignore")).build();
        Map<String, String> map = cfg.getMapKeys("my");
        // Expected suffixes after "my."
        Map<String, String> expected = new HashMap<>();
        expected.put("prop", "my.prop");
        expected.put("sub.prop", "my.sub.prop");
        assertEquals(expected, map, "Only properties with a dot after the prefix should be returned");
    }

    @Test
    void getMapKeysPrefixWithoutFollowingDotIsIgnored() {
        // Property "myprop" starts with the prefix but lacks the required dot.
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("my", "v0", "myprop", "v1", "my.prop", "v2")).build();
        Map<String, String> map = cfg.getMapKeys("my");
        // Only "my.prop" should be considered because it has the dot.
        assertEquals(1, map.size());
        assertTrue(map.containsKey("prop"));
        assertEquals("my.prop", map.get("prop"));
    }

    @Test
    void getMapKeysPrefixFollowedByDotButNoFurtherCharacters() {
        // Property "my." has length exactly prefix+1 and must be excluded.
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("my.", "empty", "my.prop", "value")).build();
        Map<String, String> map = cfg.getMapKeys("my");
        // Only "my.prop" qualifies.
        assertEquals(1, map.size());
        assertTrue(map.containsKey("prop"));
        assertEquals("my.prop", map.get("prop"));
    }

    @Test
    void getMapKeysPropertyDoesNotStartWithPrefix() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("other.prop", "val", "my.prop", "val2")).build();
        Map<String, String> map = cfg.getMapKeys("my");
        // Only "my.prop" matches.
        assertEquals(1, map.size());
        assertTrue(map.containsKey("prop"));
        assertEquals("my.prop", map.get("prop"));
    }

    @Test
    void getMapKeysPrefixContainsInnerDot() {
        // Prefix "my.sub" – we expect suffixes after "my.sub."
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("my.sub.prop", "v1", "my.sub.prop2", "v2", "my.sub", "ignore", "my.other", "ignore")).build();
        Map<String, String> map = cfg.getMapKeys("my.sub");
        Map<String, String> expected = new HashMap<>();
        expected.put("prop", "my.sub.prop");
        expected.put("prop2", "my.sub.prop2");
        assertEquals(expected, map, "Suffixes after the full prefix (including inner dot) must be returned");
    }

    @Test
    void getMapKeys_nullName_throwsNPE() {
        assertThrows(NullPointerException.class, () -> config.getMapKeys(null), "Calling getMapKeys with a null prefix should throw NullPointerException");
    }

    @Test
    void getMapKeys_nullPropertyName_throwsNPE() {
        // Spy the config and stub getPropertyNames to return an Iterable containing a null element.
        SmallRyeConfig spyConfig = spy(new SmallRyeConfigBuilder().withSources(config("valid.key", "v")).build());
        // Force the iterator to contain a null entry.
        doReturn(Arrays.asList("valid.key", null)).when(spyConfig).getPropertyNames();
        assertThrows(NullPointerException.class, () -> spyConfig.getMapKeys("test"), "If getPropertyNames() yields a null element, getMapKeys should throw NPE");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest
    @MethodSource("prefixMapProvider")
    void getMapKeys_parameterized(String prefix, Map<String, String> expected) {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(// common pool of keys used for all parameterized cases
        config("my.prop", "v1", "my.sub.prop", "v2", "my.sub.prop2", "v3", "myprop", "ignore", "my.", "ignore", "my.other", "ignore", "other.prop", "ignore", "a", "ignore", "b.c", "ignore")).build();
        Map<String, String> actual = cfg.getMapKeys(prefix);
        assertEquals(expected, actual);
    }
}
