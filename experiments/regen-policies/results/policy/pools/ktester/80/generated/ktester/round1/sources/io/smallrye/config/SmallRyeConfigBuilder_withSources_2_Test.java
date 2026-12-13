package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_2_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * A deliberately broken collection that throws {@link ConcurrentModificationException}
     * when its iterator is used.  This mimics a collection that is modified concurrently
     * during iteration, causing {@code ArrayList.addAll} to fail.
     */
    private static class ConcurrentModifyingCollection extends AbstractCollection<ConfigSource> {

        private final List<ConfigSource> data;

        ConcurrentModifyingCollection(ConfigSource... elements) {
            this.data = new ArrayList<>(Arrays.asList(elements));
        }

        @Override
        public Iterator<ConfigSource> iterator() {
            return new Iterator<ConfigSource>() {

                private boolean first = true;

                @Override
                public boolean hasNext() {
                    return !data.isEmpty();
                }

                @Override
                public ConfigSource next() {
                    if (first) {
                        first = false;
                        // Simulate concurrent modification
                        throw new ConcurrentModificationException("Simulated concurrent modification");
                    }
                    throw new NoSuchElementException();
                }
            };
        }

        @Override
        public int size() {
            return data.size();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    @DisplayName("withSources(Collection) adds all supplied ConfigSource instances")
    void testWithSourcesAddsAll() {
        // given
        ConfigSource source1 = mock(ConfigSource.class);
        ConfigSource source2 = mock(ConfigSource.class);
        Collection<ConfigSource> sources = Arrays.asList(source1, source2);
        // when
        SmallRyeConfigBuilder returned = builder.withSources(sources);
        // then
        assertSame(builder, returned, "withSources should return the same builder instance");
        List<ConfigSource> actual = builder.getSources();
        assertEquals(2, actual.size(), "Builder should contain exactly two sources");
        assertTrue(actual.containsAll(sources), "Builder should contain the supplied sources");
        // Verify order is preserved
        assertEquals(source1, actual.get(0));
        assertEquals(source2, actual.get(1));
    }

    @Test
    @DisplayName("withSources can be called multiple times and accumulates sources")
    void testWithSourcesMultipleCalls() {
        // given
        ConfigSource sourceA = mock(ConfigSource.class);
        ConfigSource sourceB = mock(ConfigSource.class);
        ConfigSource sourceC = mock(ConfigSource.class);
        // when
        builder.withSources(Collections.singleton(sourceA));
        builder.withSources(Arrays.asList(sourceB, sourceC));
        // then
        List<ConfigSource> actual = builder.getSources();
        assertEquals(3, actual.size(), "All sources from successive calls should be accumulated");
        assertEquals(sourceA, actual.get(0));
        assertEquals(sourceB, actual.get(1));
        assertEquals(sourceC, actual.get(2));
    }

    @Test
    @DisplayName("withSources with an empty collection leaves the sources list unchanged")
    void testWithSourcesEmptyCollection() {
        // given
        ConfigSource existing = mock(ConfigSource.class);
        builder.withSources(Collections.singleton(existing));
        // when
        builder.withSources(Collections.emptyList());
        // then
        List<ConfigSource> actual = builder.getSources();
        assertEquals(1, actual.size(), "Empty collection should not remove existing sources");
        assertEquals(existing, actual.get(0));
    }

    @Test
    @DisplayName("withSources(null) throws NullPointerException")
    void testNullInput() {
        // The method directly calls addAll on the internal list, so a null collection
        // must result in a NPE.
        assertThrows(NullPointerException.class, () -> builder.withSources((Collection<ConfigSource>) null));
    }

    @Test
    @DisplayName("withSources(empty collection) leaves sources list unchanged")
    void testEmptyCollection() {
        // No sources have been added yet
        assertTrue(builder.getSources().isEmpty(), "Pre‑condition: builder should start empty");
        builder.withSources(Collections.emptyList());
        assertTrue(builder.getSources().isEmpty(), "An empty collection must not modify the internal sources list");
    }

    @Test
    @DisplayName("withSources adds all supplied ConfigSource instances preserving order")
    void testMultipleSources() {
        ConfigSource sourceA = mock(ConfigSource.class);
        ConfigSource sourceB = mock(ConfigSource.class);
        ConfigSource sourceC = mock(ConfigSource.class);
        Collection<ConfigSource> sources = List.of(sourceA, sourceB, sourceC);
        builder.withSources(sources);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(3, actual.size(), "All supplied sources must be added");
        assertEquals(List.of(sourceA, sourceB, sourceC), actual, "Insertion order must be preserved");
    }

    @Test
    @DisplayName("withSources returns the same builder instance for fluent chaining")
    void testFluentReturn() {
        ConfigSource sourceX = mock(ConfigSource.class);
        SmallRyeConfigBuilder returned = builder.withSources(List.of(sourceX));
        assertSame(builder, returned, "Method must return the same builder instance");
    }

    @Test
    @DisplayName("Multiple calls to withSources accumulate sources")
    void testAccumulationAcrossCalls() {
        ConfigSource source1 = mock(ConfigSource.class);
        ConfigSource source2 = mock(ConfigSource.class);
        ConfigSource source3 = mock(ConfigSource.class);
        builder.withSources(List.of(source1, source2));
        builder.withSources(List.of(source3));
        List<ConfigSource> actual = builder.getSources();
        assertEquals(List.of(source1, source2, source3), actual, "Sources from successive calls must be accumulated in order");
    }

    @Test
    @DisplayName("Builder copies elements; later changes to the original collection do not affect it")
    void testCollectionMutabilityAfterCall() {
        ConfigSource sourceA = mock(ConfigSource.class);
        ConfigSource sourceB = mock(ConfigSource.class);
        ConfigSource sourceC = mock(ConfigSource.class);
        List<ConfigSource> mutableList = new ArrayList<>(List.of(sourceA, sourceB));
        builder.withSources(mutableList);
        // Mutate the original list after the call
        mutableList.add(sourceC);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(2, actual.size(), "Builder must have captured the state at call time");
        assertTrue(actual.containsAll(List.of(sourceA, sourceB)), "Captured sources must match the original two elements");
        assertFalse(actual.contains(sourceC), "Later modifications must not be reflected");
    }

    @Test
    @DisplayName("withSources accepts collections containing null elements")
    void testNullElementInCollection() {
        ConfigSource validSource = mock(ConfigSource.class);
        Collection<ConfigSource> collection = List.of(validSource, null);
        builder.withSources(collection);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(2, actual.size(), "Both elements (including null) must be added");
        assertEquals(validSource, actual.get(0));
        assertNull(actual.get(1), "The second element should be null");
    }

    @Test
    @DisplayName("Duplicate ConfigSource instances are preserved")
    void testDuplicateSources() {
        ConfigSource sourceX = mock(ConfigSource.class);
        ConfigSource sourceY = mock(ConfigSource.class);
        Collection<ConfigSource> collection = List.of(sourceX, sourceX, sourceY);
        builder.withSources(collection);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(List.of(sourceX, sourceX, sourceY), actual, "Duplicates must be kept in the order they appear");
    }

    @Test
    @DisplayName("Unmodifiable collections are handled without exception")
    void testUnmodifiableCollection() {
        ConfigSource sourceA = mock(ConfigSource.class);
        ConfigSource sourceB = mock(ConfigSource.class);
        Collection<ConfigSource> unmodifiable = Collections.unmodifiableList(List.of(sourceA, sourceB));
        builder.withSources(unmodifiable);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(List.of(sourceA, sourceB), actual, "Builder must correctly read from an unmodifiable collection");
    }

    @Test
    @DisplayName("Builder correctly adds a large collection of 1000 sources")
    void testLargeCollection() {
        List<ConfigSource> manySources = IntStream.range(0, 1000).mapToObj(i -> mock(ConfigSource.class, "source-" + i)).collect(Collectors.toList());
        builder.withSources(manySources);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(1000, actual.size(), "All 1000 sources must be added");
        assertEquals(manySources, actual, "Iteration order must be preserved");
    }

    @Test
    @DisplayName("LinkedHashSet preserves insertion order when added")
    void testLinkedHashSetOrderPreservation() {
        ConfigSource source1 = mock(ConfigSource.class);
        ConfigSource source2 = mock(ConfigSource.class);
        ConfigSource source3 = mock(ConfigSource.class);
        Set<ConfigSource> linkedSet = new LinkedHashSet<>(List.of(source1, source2, source3));
        builder.withSources(linkedSet);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(List.of(source1, source2, source3), actual, "Order of a LinkedHashSet must be retained");
    }

    @Test
    @DisplayName("Builder isolates from later modifications of an ArrayList")
    void testCollectionMutabilityIsolation() {
        ConfigSource sourceA = mock(ConfigSource.class);
        ConfigSource sourceB = mock(ConfigSource.class);
        ConfigSource sourceC = mock(ConfigSource.class);
        ArrayList<ConfigSource> original = new ArrayList<>(List.of(sourceA, sourceB));
        builder.withSources(original);
        // Mutate after the call
        original.add(sourceC);
        List<ConfigSource> actual = builder.getSources();
        assertEquals(2, actual.size(), "Builder must have captured a snapshot");
        assertTrue(actual.containsAll(List.of(sourceA, sourceB)));
        assertFalse(actual.contains(sourceC), "Newly added element must not appear");
    }

    @Test
    @DisplayName("ConcurrentModificationException from the supplied collection propagates")
    void testConcurrentModificationException() {
        ConfigSource sourceA = mock(ConfigSource.class);
        ConfigSource sourceB = mock(ConfigSource.class);
        Collection<ConfigSource> badCollection = new ConcurrentModifyingCollection(sourceA, sourceB);
        assertThrows(ConcurrentModificationException.class, () -> builder.withSources(badCollection), "The builder should propagate ConcurrentModificationException");
    }
}
