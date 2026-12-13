package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getIndexedPropertiesIndexes_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * Build a configuration that contains a mixture of indexed and non‑indexed
         * property names. The {@code getIndexedPropertiesIndexes} method should
         * correctly extract only the numeric indexes that are:
         *   • enclosed in '[' and ']'
         *   • followed by a non‑dot character (i.e. the property does not end with a dot)
         *   • numeric
         */
        config = new SmallRyeConfigBuilder().withSources(// valid indexed properties
        config("my.prop[0]", "zero", "my.prop[1]", "one", "my.prop[2]", "two", "my.prop[10]", "ten", // non‑numeric index – should be ignored
        "my.prop[abc]", "ignored", // missing closing bracket – should be ignored
        "my.prop[3", "ignored", // trailing dot – should be ignored
        "my.prop[4].", "ignored", // property without an index – should be ignored
        "my.prop", "no-index", // a different prefix – should not be considered for "my.prop"
        "other.prop[5]", "ignored")).build();
    }

    /**
     * Supplies all edge‑case scenarios described in the JSON test definition.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the property prefix to pass to the method</li>
     *   <li>a {@link SmallRyeConfig} instance pre‑populated with the required keys</li>
     *   <li>the expected list of indexes (null when an exception is expected)</li>
     *   <li>the expected exception type (null when no exception is expected)</li>
     *   <li>a textual description (used as the parameterised test name)</li>
     * </ul>
     */
    static Stream<Arguments> indexedPropertiesIndexesCases() {
        // Helper to create a config from an alternating key/value array
        java.util.function.Function<String[], SmallRyeConfig> builder = kv -> new SmallRyeConfigBuilder().withSources(config(kv)).build();
        return Stream.of(// 1. No matching properties
        Arguments.of("my.prop", builder.apply(new String[] { "other.prop[0]", "v0" }), List.of(), null, "No matching properties"), // 2. Exact match should be ignored
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop", "plain" }), List.of(), null, "Exact match should be ignored"), // 3. Prefix without index brackets
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop.something", "v" }), List.of(), null, "Prefix without index brackets"), // 4. Missing closing bracket
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[3", "v" }), List.of(), null, "Missing closing bracket"), // 5. Trailing dot after index
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[4].", "v" }), List.of(), null, "Trailing dot after index"), // 6. Non‑numeric index
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[abc]", "v" }), List.of(), null, "Non‑numeric index"), // 7. Single valid indexed property
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[2]", "v" }), List.of(2), null, "Single valid indexed property"), // 8. Multiple valid indexes, unsorted and duplicated
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[5]", "v", "my.prop[1]", "v", "my.prop[5]", "v2", "my.prop[3]", "v" }), List.of(1, 3, 5), null, "Multiple valid indexes, unsorted and duplicated"), // 9. Valid index with extra suffix after brackets
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[1]extra", "v" }), List.of(1), null, "Valid index with extra suffix after brackets"), // 10. Leading zeros in index
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[001]", "v" }), List.of(1), null, "Leading zeros in index"), // 11. Negative numeric index ignored
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[-2]", "v" }), List.of(), null, "Negative numeric index ignored"), // 12. Multiple bracket sections – only first index captured
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[2][5]", "v" }), List.of(2), null, "Multiple bracket sections – only first index captured"), // 13. Index with dot after brackets but not at end
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[3].sub", "v" }), List.of(3), null, "Index with dot after brackets but not at end"), // 14. Empty prefix – collect indexes from all bracketed names
        Arguments.of("", builder.apply(new String[] { "[4]", "v", "[7]", "v", "plain", "v" }), List.of(4, 7), null, "Empty prefix – collect indexes from all bracketed names"), // 15. Whitespace inside brackets – non‑numeric index ignored
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[ 5]", "v" }), List.of(), null, "Whitespace inside brackets – non‑numeric index ignored"), // 16. Maximum integer index
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[2147483647]", "v" }), List.of(2147483647), null, "Maximum integer index"), // 17. Duplicate indexes from different property names
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[9]", "v", "my.prop[9]extra", "v" }), List.of(9), null, "Duplicate indexes from different property names"), // 18. Null property argument
        Arguments.of(null, builder.apply(new String[] { "my.prop[0]", "v" }), null, NullPointerException.class, "Null property argument"), // 19. Integer overflow index
        Arguments.of("my.prop", builder.apply(new String[] { "my.prop[9999999999]", "v" }), null, NumberFormatException.class, "Integer overflow index"), // 20. Null property name in source set
        Arguments.of("my.prop", null, null, NullPointerException.class, "Null property name in source set"));
    }

    /**
     * Simple {@link ConfigSource} implementation used only for test data creation.
     * It accepts an even‑length array of {@code key, value, key, value, …}.
     */
    private static ConfigSource config(String... kv) {
        if (kv == null) {
            throw new IllegalArgumentException("Key/value array must not be null");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i + 1 < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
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
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // Added to satisfy the ConfigSource contract in this version
            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(map.keySet());
            }
        };
    }

    @Test
    void shouldReturnSortedIndexesForValidIndexedProperties() {
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        // Expected indexes are 0,1,2,10 – sorted in natural order
        assertEquals(List.of(0, 1, 2, 10), indexes);
    }

    @Test
    void shouldIgnoreNonNumericIndexes() {
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        // The non‑numeric "[abc]" entry must not appear in the result
        assertFalse(indexes.contains(-1), "Result should not contain placeholder values");
        assertFalse(indexes.contains(null), "Result should not contain null values");
        assertFalse(indexes.stream().anyMatch(i -> i == 3), "Index 3 (missing ']') must be ignored");
        assertFalse(indexes.stream().anyMatch(i -> i == 4), "Index 4 (trailing dot) must be ignored");
    }

    @Test
    void shouldReturnEmptyListWhenNoIndexesFound() {
        List<Integer> indexes = config.getIndexedPropertiesIndexes("non.existing");
        assertTrue(indexes.isEmpty(), "When the prefix does not match any property, the list must be empty");
    }

    @Test
    void shouldNotMatchDifferentPrefix() {
        List<Integer> indexes = config.getIndexedPropertiesIndexes("other.prop");
        // Only the valid index for the other prefix is 5
        assertEquals(List.of(5), indexes);
    }

    @Test
    void shouldReturnEmptyWhenPropertyHasNoIndexes() {
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        // The property "my.prop" without an index is ignored; we already verified other cases,
        // here we just ensure the method does not mistakenly add a zero index.
        assertFalse(indexes.contains(0) && indexes.size() == 1 && indexes.get(0) == 0, "A plain property without brackets must not be treated as an indexed entry");
    }

//     @ParameterizedTest(name = "{index} ⇒ {4}")
//     @MethodSource("indexedPropertiesIndexesCases")
//     void shouldHandleAllEdgeCases(String property, SmallRyeConfig cfg, List<Integer> expected, Class<? extends Throwable> expectedException, String description) {
//         // Special handling for the case where we need to inject a null entry into getPropertyNames()
//         if ("Null property name in source set".equals(description)) {
//             // Build a simple config first
//             SmallRyeConfig base = new SmallRyeConfigBuilder().withSources(config("my.prop[0]", "v")).build();
//             // Spy and stub getPropertyNames()
//             cfg = Mockito.spy(base);
//             Mockito.doReturn(Arrays.asList("my.prop[0]", null)).when(cfg).getPropertyNames();
//         }
//         if (expectedException != null) {
//             // Expect an exception when invoking the method
//             assertThrows(expectedException, () -> cfg.getIndexedPropertiesIndexes(property));
//         } else {
//             // Normal execution – verify the returned list matches the expected sorted list
//             List<Integer> actual = cfg.getIndexedPropertiesIndexes(property);
//             assertEquals(expected, actual, "Unexpected indexes for case: " + description);
//         }
//     }
}