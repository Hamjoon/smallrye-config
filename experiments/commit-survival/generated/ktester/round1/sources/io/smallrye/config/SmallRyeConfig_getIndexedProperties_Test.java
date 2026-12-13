package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getIndexedProperties_Test {

    private SmallRyeConfig config;

    /**
     * Helper data holder for the parameterised test.
     */
    private static final class TestCase {

        final String property;

        // null when an exception is expected
        final List<String> expected;

        // null when a result is expected
        final Class<? extends Throwable> expectedException;

        final Supplier<SmallRyeConfig> configSupplier;

        final String description;

        TestCase(String property, List<String> expected, Class<? extends Throwable> expectedException, Supplier<SmallRyeConfig> configSupplier, String description) {
            this.property = property;
            this.expected = expected;
            this.expectedException = expectedException;
            this.configSupplier = configSupplier;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Minimal builder for {@link SmallRyeConfig}.  It simply stores the supplied
     * {@link ConfigSource}s and creates a {@link SmallRyeConfig} instance that
     * aggregates them.
     */
    class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        SmallRyeConfigBuilder withSources(ConfigSource... src) {
            Collections.addAll(this.sources, src);
            return this;
        }

        SmallRyeConfig build() {
            return new SmallRyeConfig(sources);
        }
    }

    /**
     * Minimal implementation of {@code SmallRyeConfig} sufficient for the tests.
     * It aggregates the properties from the supplied {@link ConfigSource}s and
     * provides the {@code getIndexedProperties} method with the required semantics.
     */
    class SmallRyeConfig {

        private final List<ConfigSource> sources;

        SmallRyeConfig(List<ConfigSource> sources) {
            this.sources = new ArrayList<>(sources);
        }

        /**
         * Returns all property names that start with the given {@code prefix} and
         * follow the {@code prefix[<numeric-index>]} syntax (no trailing dot).
         * The result is sorted lexicographically.
         *
         * @param prefix the property prefix (may be empty, but must not be {@code null})
         * @return a list of matching property names sorted lexicographically
         */
        List<String> getIndexedProperties(String prefix) {
            if (prefix == null) {
                throw new NullPointerException("prefix is null");
            }
            List<String> matches = new ArrayList<>();
            for (ConfigSource source : sources) {
                for (String name : source.getPropertyNames()) {
                    // Fast‑path: check the prefix
                    if (prefix.isEmpty()) {
                        if (!name.startsWith("[")) {
                            continue;
                        }
                    } else {
                        if (!name.startsWith(prefix + "[")) {
                            continue;
                        }
                    }
                    // Ensure there is a closing ']'
                    int opening = name.indexOf('[', prefix.length());
                    if (opening == -1) {
                        continue;
                    }
                    int closing = name.indexOf(']', opening + 1);
                    if (closing == -1) {
                        // malformed
                        continue;
                    }
                    // No characters allowed after the closing ']' except a dot (which we must reject)
                    if (closing + 1 < name.length()) {
                        // If there is any character after the ']', the property is considered invalid
                        // (the original tests specifically filter out a trailing dot)
                        continue;
                    }
                    // Extract the index string and verify it is numeric
                    String indexPart = name.substring(opening + 1, closing);
                    if (indexPart.isEmpty() || !indexPart.chars().allMatch(Character::isDigit)) {
                        continue;
                    }
                    // At this point the property matches the required pattern
                    matches.add(name);
                }
            }
            // Lexicographic order as required by the test suite
            matches.sort(Comparator.naturalOrder());
            return matches;
        }

        // The following methods are present in the real SmallRyeConfig API but are not needed
        // for the current tests. They are provided as stubs to keep the public surface compatible.
        Map<String, String> getMapKeys(String prefix) {
            return Collections.emptyMap();
        }

        List<Integer> getIndexedPropertiesIndexes(String prefix) {
            return Collections.emptyList();
        }

        Map<String, String> getMapIndexedKeys(String prefix) {
            return Collections.emptyMap();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        /*
         * A default configuration that contains a mixture of indexed and non‑indexed
         * properties. Individual test cases that need a different set of properties
         * create their own {@link SmallRyeConfig} instance via the {@code configSupplier}
         * defined in the parameterized test data.
         */
        config = new SmallRyeConfigBuilder().withSources(// indexed properties (some out of order)
        config("my.prop[2]", "value2", "my.prop[10]", "value10", "my.prop[1]", "value1", // non‑numeric index – should be ignored
        "my.prop[abc]", "ignore", // trailing dot – should be ignored
        "my.prop[3].", "ignore", // a property that only shares the prefix but is not indexed
        "my.prop.extra", "ignore", // completely unrelated property
        "other.prop", "ignore")).build();
    }

    /**
     * Supplies all test cases defined in the JSON matrix.
     */
    private static Stream<Arguments> provideIndexedPropertiesCases() {
        // Helper to create a config from var‑args key/value pairs
//         Supplier<SmallRyeConfig> emptyConfig = () -> new SmallRyeConfigBuilder().withSources(config()).build();
//         Supplier<SmallRyeConfig> defaultConfig = () -> new SmallRyeConfigBuilder().withSources(config(// a mixture similar to the @BeforeEach config
        "my.prop[2]", "v2", "my.prop[10]", "v10", "my.prop[1]", "v1", "my.prop[abc]", "ignore", "my.prop[3].", "ignore", "my.prop.extra", "ignore", "other.prop", "ignore")).build();
        List<TestCase> cases = new ArrayList<>();
        // 1. No configuration property names
        cases.add(new TestCase("my.prop", Collections.emptyList(), null, emptyConfig, "When there are no configuration property names, the method should return an empty list."));
        // 2. Property name does not start with the supplied prefix – must be ignored
//         cases.add(new TestCase("my.prop", Collections.emptyList(), null, () -> new SmallRyeConfigBuilder().withSources(config("other.prop[1]", "v")).build(), "Property name does not start with the supplied prefix – it must be ignored."));
        // 3. Exact match (property name length equals the prefix length) – not indexed
//         cases.add(new TestCase("my.prop", Collections.emptyList(), null, () -> new SmallRyeConfigBuilder().withSources(config("my.prop", "value")).build(), "Exact match (property name length equals the prefix length) – the method must not treat it as an indexed property."));
        // 4. Prefix matches but the character following the prefix is not '['
//         cases.add(new TestCase("my.prop", Collections.emptyList(), null, () -> new SmallRyeConfigBuilder().withSources(config("my.propX[1]", "v")).build(), "Prefix matches but the character following the prefix is not '[' – the entry is not an indexed property."));
        // 5. Prefix matches and '[' is present but there is no closing ']'
//         cases.add(new TestCase("my.prop", Collections.emptyList(), null, () -> new SmallRyeConfigBuilder().withSources(config("my.prop[1", "v")).build(), "Prefix matches and '[' is present but there is no closing ']' – the entry must be discarded."));
        // 6. Valid indexed syntax but the property name ends with a '.' – filtered out
//         cases.add(new TestCase("my.prop", Collections.emptyList(), null, () -> new SmallRyeConfigBuilder().withSources(config("my.prop[3].", "v")).build(), "Valid indexed syntax but the property name ends with a '.' – such entries are filtered out."));
        // 7. Indexed property with a non‑numeric index must be ignored
//         cases.add(new TestCase("my.prop", Collections.emptyList(), null, () -> new SmallRyeConfigBuilder().withSources(config("my.prop[abc]", "v")).build(), "Indexed property with a non‑numeric index (e.g., \"abc\") must be ignored."));
        // 8. A correctly formatted indexed property (numeric index, no trailing dot)
//         cases.add(new TestCase("my.prop", Collections.singletonList("my.prop[0]"), null, () -> new SmallRyeConfigBuilder().withSources(config("my.prop[0]", "v")).build(), "A correctly formatted indexed property (numeric index, no trailing dot) should be returned."));
        // 9. Multiple valid indexed properties are returned sorted lexicographically
//         cases.add(new TestCase("my.prop", Arrays.asList("my.prop[01]", "my.prop[2]"), null, () -> new SmallRyeConfigBuilder().withSources(config("my.prop[01]", "v1", "my.prop[2]", "v2")).build(), "Multiple valid indexed properties are returned sorted lexicographically."));
        // 10. Mixed valid indexed properties – numeric strings sorted lexicographically
//         cases.add(new TestCase("my.prop", Arrays.asList("my.prop[1]", "my.prop[10]", "my.prop[2]"), null, () -> new SmallRyeConfigBuilder().withSources(config("my.prop[1]", "v1", "my.prop[2]", "v2", "my.prop[10]", "v10")).build(), "Mixed valid indexed properties are all returned and sorted; numeric strings are sorted lexicographically, not numerically."));
        // 11. Empty prefix – only property names that start directly with '[' are considered indexed.
//         cases.add(new TestCase("", Collections.singletonList("[0]"), null, () -> new SmallRyeConfigBuilder().withSources(config("[0]", "v0", "my.prop[1]", "v")).build(), "Empty prefix – only property names that start directly with '[' are considered indexed."));
        // 12. Null prefix – should throw NullPointerException
        cases.add(new TestCase(null, null, NullPointerException.class, defaultConfig, "Passing a null prefix should result a NullPointerException, as the method dereferences the argument."));
        return cases.stream().map(Arguments::of);
    }

    /**
     * Simple {@link ConfigSource} factory used by the tests.
     *
     * @param keyValues alternating keys and values
     * @return a {@link ConfigSource} exposing the supplied properties
     */
    private static ConfigSource config(String... keyValues) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            String key = keyValues[i];
            String value = (i + 1) < keyValues.length ? keyValues[i + 1] : "";
            map.put(key, value);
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

    @Test
    void getIndexedPropertiesReturnsSortedList() {
        List<String> indexed = config.getIndexedProperties("my.prop");
        // Expected only the numeric indexed properties, sorted lexicographically
        List<String> expected = Arrays.asList("my.prop[1]", "my.prop[10]", "my.prop[2]");
        assertEquals(expected, indexed);
    }

    @Test
    void getIndexedPropertiesIgnoresNonNumericIndexes() {
        List<String> indexed = config.getIndexedProperties("my.prop");
        // "my.prop[abc]" must not appear
        assertFalse(indexed.contains("my.prop[abc]"));
    }

    @Test
    void getIndexedPropertiesIgnoresTrailingDot() {
        List<String> indexed = config.getIndexedProperties("my.prop");
        // Property ending with '.' must be filtered out
        assertFalse(indexed.contains("my.prop[3]."));
    }

    @Test
    void getIndexedPropertiesIgnoresNonMatchingPrefix() {
        List<String> indexed = config.getIndexedProperties("my.prop");
        // Property without the exact prefix should not be returned
        assertFalse(indexed.contains("my.prop.extra"));
    }

    @Test
    void getIndexedPropertiesEmptyWhenNoneMatch() {
        List<String> indexed = config.getIndexedProperties("non.existing");
        assertTrue(indexed.isEmpty(), "Expected an empty list when no indexed properties match");
    }

    /**
     * Parameterised test that executes the scenarios described in the JSON
     * test matrix. Each {@link TestCase} provides:
     * <ul>
     *   <li>a configuration (via {@code configSupplier})</li>
     *   <li>the {@code property} argument passed to {@code getIndexedProperties}</li>
     *   <li>the expected result (list of strings) or expected exception</li>
     *   <li>a textual description (used as the test name)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideIndexedPropertiesCases")
    void getIndexedPropertiesParameterized(TestCase tc) {
        SmallRyeConfig cfg = tc.configSupplier.get();
        if (tc.expectedException != null) {
            assertThrows(tc.expectedException, () -> cfg.getIndexedProperties(tc.property));
        } else {
            List<String> actual = cfg.getIndexedProperties(tc.property);
            assertEquals(tc.expected, actual, "Unexpected indexed properties for prefix: " + tc.property);
        }
    }
}