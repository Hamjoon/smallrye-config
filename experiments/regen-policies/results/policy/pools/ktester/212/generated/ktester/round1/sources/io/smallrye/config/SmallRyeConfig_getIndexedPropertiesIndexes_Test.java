package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.HashMap;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getIndexedPropertiesIndexes_Test {

    /**
     * Provider for {@link #shouldReturnCorrectIndexes(String, String[], List)}.
     * Each {@code Arguments} contains:
     * <ul>
     *   <li>the property name to query</li>
     *   <li>an array of key/value pairs that will be loaded into the config source</li>
     *   <li>the expected list of integer indexes (empty list if none)</li>
     * </ul>
     */
    private static Stream<Arguments> indexedPropertiesIndexesProvider() {
        return Stream.of(// ----- basic scenarios -------------------------------------------------
        Arguments.of("my.prop", new String[] { "my.prop", "value" }, Collections.emptyList()), Arguments.of("service.timeout", new String[] { "service.timeout[0]", "10" }, List.of(0)), Arguments.of("db.pool.size", new String[] { "db.pool.size[0]", "a", "db.pool.size[1]", "b", "db.pool.size[2]", "c" }, List.of(0, 1, 2)), Arguments.of("cache.eviction", new String[] { "cache.eviction[abc]", "x" }, Collections.emptyList()), Arguments.of("feature.toggle", new String[] { "feature.toggle[0]", "x", "feature.toggle[0].enabled", "true" }, List.of(0)), Arguments.of("logger.level", new String[] { "logger.level[0].detail", "detail", "logger.level[0]", "val" }, List.of(0)), Arguments.of("processor.core", new String[] { "processor.core[0]", "a", "processor.core[2]", "c", "processor.core[1a]", "invalid" }, List.of(0, 2)), // ----- ordering and edge cases ----------------------------------------
        Arguments.of("invalid", new String[] { "invalid[0]suffix", "x" }, Collections.emptyList()), Arguments.of("order", new String[] { "order[1]", "first", "order[1].detail", "detail" }, List.of(1)), Arguments.of("big.prop", new String[] { "big.prop[9999]", "x", "big.prop[10]", "y" }, List.of(10, 9999)), Arguments.of("neg.prop", new String[] { "neg.prop[-1]", "neg" }, Collections.emptyList()), Arguments.of("leading.zero", new String[] { "leading.zero[001]", "z" }, List.of(1)), Arguments.of("duplicate.exact", new String[] { "duplicate.exact[5]", "a", "duplicate.exact[5]", "b" }, List.of(5)), // ----- additional edge cases -----------------------------------------
        Arguments.of("", new String[] {}, Collections.emptyList()), Arguments.of("   ", new String[] {}, Collections.emptyList()), Arguments.of("plain.prop", new String[] { "plain.prop", "42" }, Collections.emptyList()));
    }

    /**
     * Helper that creates a {@link ConfigSource} from an array of key/value strings.
     * The array must contain an even number of elements where each even index
     * is a property name and the following odd index is its value.
     */
    private static ConfigSource config(String... kvPairs) {
        if (kvPairs.length % 2 != 0) {
            throw new IllegalArgumentException("Key/value pairs must be supplied in pairs");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < kvPairs.length; i += 2) {
            map.put(kvPairs[i], kvPairs[i + 1]);
        }
        // Simple in‑memory ConfigSource implementation used only for tests.
        return new ConfigSource() {

            @Override
            public String getName() {
                return "test";
            }

            @Override
            public int getOrdinal() {
                // Ordinal higher than default sources so it is definitely used.
                return 100;
            }

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void shouldReturnAllIndexesInOrder() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "a", "my.list[1]", "b", "my.list[2]", "c")).build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.list");
        assertEquals(Arrays.asList(0, 1, 2), indexes);
    }

    @Test
    void shouldReturnEmptyWhenNoIndexedProperties() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "value")).build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertTrue(indexes.isEmpty(), "Expected no indexes for a non‑indexed property");
    }

    @Test
    void shouldIgnoreNonIndexedEntryWhenIndexedExist() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[0]", "a", "my.list", "fallback")).build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.list");
        assertEquals(Collections.singletonList(0), indexes);
    }

    @Test
    void shouldReturnSparseIndexesSorted() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.list[2]", "c", "my.list[0]", "a")).build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.list");
        assertEquals(Arrays.asList(0, 2), indexes, "Indexes should be sorted even when gaps exist");
    }

    @Test
    void shouldReturnEmptyForUnknownProperty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other[0]", "x")).build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes("non.existent");
        assertTrue(indexes.isEmpty(), "Unknown property should yield an empty list");
    }

    /**
     * Parameterised test that checks the list of indexes returned for a
     * given property against the expected list.
     */
    @ParameterizedTest(name = "[{index}] property=''{0}'' → expected={2}")
    @MethodSource("indexedPropertiesIndexesProvider")
    void shouldReturnCorrectIndexes(String property, String[] kvPairs, List<Integer> expected) {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(kvPairs)).build();
        List<Integer> indexes = config.getIndexedPropertiesIndexes(property);
        assertEquals(expected, indexes, "Indexes for property '" + property + "' do not match");
    }

    /**
     * Verifies that a {@code null} argument to {@code getIndexedPropertiesIndexes}
     * results in a {@link NullPointerException}.
     */
    @Test
    void shouldThrowNPEWhenPropertyIsNull() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.key[0]", "value")).build();
        assertThrows(NullPointerException.class, () -> config.getIndexedPropertiesIndexes(null));
    }
}
