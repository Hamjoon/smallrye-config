package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_2_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Minimal {@link ConfigSource} implementation used in the tests.
     */
    private static class MockConfigSource implements ConfigSource {

        private final String name;

        MockConfigSource(String name) {
            this.name = name;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public Set<String> getPropertyNames() {
            // No properties are defined for this mock source.
            return Collections.emptySet();
        }

        @Override
        public String toString() {
            return "MockConfigSource{name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh builder instance
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void withSourcesAddsAllSuppliedSourcesAndReturnsSelf() {
        // given
        ConfigSource sourceA = new MockConfigSource("sourceA");
        ConfigSource sourceB = new MockConfigSource("sourceB");
        Collection<ConfigSource> sources = Arrays.asList(sourceA, sourceB);
        // when
        SmallRyeConfigBuilder returned = builder.withSources(sources);
        // then
        assertSame(builder, returned, "withSources should return the same builder instance");
        List<ConfigSource> actual = builder.getSources();
        assertEquals(2, actual.size(), "Builder should contain exactly two sources");
        assertEquals(Arrays.asList(sourceA, sourceB), actual, "Sources must be stored in the order they were provided");
    }

    @Test
    void withSourcesEmptyCollectionLeavesSourcesUnchanged() {
        // given
        Collection<ConfigSource> empty = Collections.emptyList();
        // when
        builder.withSources(empty);
        // then
        assertTrue(builder.getSources().isEmpty(), "Builder's source list should remain empty after adding an empty collection");
    }

    @Test
    void withSourcesCanBeCalledMultipleTimesAccumulatesSources() {
        // given
        ConfigSource first = new MockConfigSource("first");
        ConfigSource second = new MockConfigSource("second");
        ConfigSource third = new MockConfigSource("third");
        // when
        builder.withSources(Collections.singleton(first));
        builder.withSources(Arrays.asList(second, third));
        // then
        List<ConfigSource> actual = builder.getSources();
        assertEquals(3, actual.size(), "All sources from successive calls should be accumulated");
        assertEquals(Arrays.asList(first, second, third), actual, "Accumulated sources must preserve the order of insertion across calls");
    }

    @Test
    @DisplayName("withSources(null) throws NullPointerException")
    void withSourcesNullCollectionThrowsNPE() {
        // given
        Collection<ConfigSource> nullCollection = null;
        // when / then
        assertThrows(NullPointerException.class, () -> builder.withSources(nullCollection), "Passing a null collection must result in NullPointerException");
    }

    @Test
    @DisplayName("withSources preserves duplicate ConfigSource instances")
    void withSourcesDuplicateInstancesArePreserved() {
        // given
        ConfigSource dup = new MockConfigSource("dup");
        Collection<ConfigSource> sources = Arrays.asList(dup, dup);
        // when
        builder.withSources(sources);
        // then
        List<ConfigSource> actual = builder.getSources();
        assertEquals(2, actual.size(), "Both duplicate entries should be stored");
        assertSame(dup, actual.get(0), "First element should be the original instance");
        assertSame(dup, actual.get(1), "Second element should be the same instance as the first");
    }

    @Test
    @DisplayName("withSources accepts a collection containing a null element")
    void withSourcesCollectionContainingNullElement() {
        // given
        ConfigSource valid = new MockConfigSource("valid");
        ConfigSource another = new MockConfigSource("another");
        Collection<ConfigSource> sources = Arrays.asList(valid, null, another);
        // when
        builder.withSources(sources);
        // then
        List<ConfigSource> actual = builder.getSources();
        assertEquals(3, actual.size(), "All three elements (including null) should be stored");
        assertEquals(valid, actual.get(0));
        assertNull(actual.get(1), "The second element must be null");
        assertEquals(another, actual.get(2));
    }

    @Test
    @DisplayName("withSources works with an unmodifiable collection")
    void withSourcesUnmodifiableCollection() {
        // given
        ConfigSource unmod1 = new MockConfigSource("unmod1");
        ConfigSource unmod2 = new MockConfigSource("unmod2");
        List<ConfigSource> mutable = Arrays.asList(unmod1, unmod2);
        Collection<ConfigSource> unmodifiable = Collections.unmodifiableList(mutable);
        // when
        builder.withSources(unmodifiable);
        // then
        List<ConfigSource> actual = builder.getSources();
        assertEquals(Arrays.asList(unmod1, unmod2), actual, "Sources from an unmodifiable collection must be added preserving order");
    }

    @Test
    @DisplayName("withSources respects insertion order of a LinkedHashSet")
    void withSourcesLinkedHashSetPreservesInsertionOrder() {
        // given
        ConfigSource first = new MockConfigSource("first");
        ConfigSource second = new MockConfigSource("second");
        ConfigSource third = new MockConfigSource("third");
        Set<ConfigSource> set = new LinkedHashSet<>(Arrays.asList(first, second, third));
        // when
        builder.withSources(set);
        // then
        List<ConfigSource> actual = builder.getSources();
        assertEquals(Arrays.asList(first, second, third), actual, "Insertion order of LinkedHashSet must be preserved in the builder");
    }

    @Test
    @DisplayName("withSources makes a defensive copy – later mutation of original collection has no effect")
    void withSourcesDefensiveCopyAgainstOriginalMutation() {
        // given
        List<ConfigSource> mutableList = new ArrayList<>();
        mutableList.add(new MockConfigSource("initial"));
        // call with current content
        builder.withSources(mutableList);
        // mutate after the call
        mutableList.add(new MockConfigSource("later"));
        // then
        List<ConfigSource> actual = builder.getSources();
        assertEquals(1, actual.size(), "Builder should retain only the elements that were present at the time of the call");
        assertEquals("initial", actual.get(0).getName());
    }

    @Test
    @DisplayName("withSources handles a large collection (stress test)")
    void withSourcesLargeCollectionStressTest() {
        // given: 1000 distinct sources
        List<ConfigSource> manySources = IntStream.range(0, 1000).mapToObj(i -> new MockConfigSource("src" + i)).collect(Collectors.toList());
        // when
        builder.withSources(manySources);
        // then
        List<ConfigSource> actual = builder.getSources();
        assertEquals(1000, actual.size(), "All 1000 sources must be added");
        assertEquals("src0", actual.get(0).getName(), "First element should be src0");
        assertEquals("src999", actual.get(999).getName(), "Last element should be src999");
    }
}
