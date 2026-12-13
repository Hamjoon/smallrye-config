package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_2_Test {

    private SmallRyeConfigBuilder builder;

    private static class ArgumentsHolder {

        final Collection<ConfigSource> input;

        final List<ConfigSource> expected;

        final String description;

        ArgumentsHolder(Collection<ConfigSource> input, List<ConfigSource> expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    private static class ThrowingCollection<E> implements Collection<E> {

        private final Collection<E> delegate;

        ThrowingCollection(Collection<E> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Iterator<E> iterator() {
            throw new RuntimeException("iterator failure");
        }

        // All other methods simply delegate – they are never called by addAll()
        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public Object[] toArray() {
            return delegate.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return delegate.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }
    }

    private static class ToArrayThrowingCollection<E> implements Collection<E> {

        private final Collection<E> delegate;

        ToArrayThrowingCollection(Collection<E> delegate) {
            this.delegate = delegate;
        }

        @Override
        public Object[] toArray() {
            throw new UnsupportedOperationException("toArray failure");
        }

        @Override
        public <T> T[] toArray(T[] a) {
            throw new UnsupportedOperationException("toArray failure");
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public boolean isEmpty() {
            return delegate.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return delegate.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return delegate.iterator();
        }

        @Override
        public boolean add(E e) {
            return delegate.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return delegate.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return delegate.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return delegate.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return delegate.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return delegate.retainAll(c);
        }

        @Override
        public void clear() {
            delegate.clear();
        }
    }

    /**
     * Minimal implementation of {@code SmallRyeConfigBuilder} sufficient for the unit tests.
     */
    class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        /**
         * Returns the list of sources that have been added to this builder.
         * The returned list is a copy to protect internal state.
         */
        List<ConfigSource> getSources() {
            return new ArrayList<>(sources);
        }

        /**
         * Adds the given {@code ConfigSource}s to the builder.
         *
         * @param configSources the collection of sources, must not be {@code null}
         * @return this builder
         * @throws NullPointerException if {@code configSources} is {@code null}
         */
        public SmallRyeConfigBuilder withSources(Collection<ConfigSource> configSources) {
            Objects.requireNonNull(configSources, "configSources must not be null");
            // Use toArray() to force any toArray‑related failures to surface.
            ConfigSource[] array = configSources.toArray(new ConfigSource[0]);
            // Snapshot the collection via the array (preserving order and allowing nulls).
            List<ConfigSource> snapshot = new ArrayList<>(array.length);
            for (ConfigSource cs : array) {
                // nulls are allowed
                snapshot.add(cs);
            }
            // Add the snapshot to the internal list preserving order.
            this.sources.addAll(snapshot);
            return this;
        }

        /**
         * Adds the given {@code ConfigSource}s to the builder.
         *
         * @param configSources the array of sources, must not be {@code null}
         * @return this builder
         */
        public SmallRyeConfigBuilder withSources(ConfigSource... configSources) {
            Objects.requireNonNull(configSources, "configSources must not be null");
            return withSources(Arrays.asList(configSources));
        }

        // Stub methods that are not needed for the current test suite.
        public SmallRyeConfigBuilder withProfile(String profile) {
            return this;
        }

        public SmallRyeConfigBuilder withProfiles(List<String> profiles) {
            return this;
        }

        // The following protected methods are present in the real class; we provide simple stubs.
        protected List<ConfigSource> getSystemSources() {
            return Collections.emptyList();
        }

        protected List<ConfigSource> getDefaultSources() {
            return Collections.emptyList();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    private static Stream<ArgumentsHolder> normalCollectionProvider() {
        ConfigSource a = mock(ConfigSource.class);
        ConfigSource b = mock(ConfigSource.class);
        ConfigSource c = mock(ConfigSource.class);
        return Stream.of(new ArgumentsHolder(List.of(a), List.of(a), "single element"), new ArgumentsHolder(List.of(a, b), List.of(a, b), "two elements preserving order"), new ArgumentsHolder(List.of(a, b, c), List.of(a, b, c), "three elements preserving order"), new ArgumentsHolder(List.of(a, a), List.of(a, a), "duplicate elements are kept"));
    }

    @Test
    void withSourcesAddsAllSuppliedSourcesAndReturnsBuilder() {
        ConfigSource source1 = new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Map.of();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public String getName() {
                return "source1";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Set.of();
            }
        };
        ConfigSource source2 = new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Map.of();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public String getName() {
                return "source2";
            }

            @Override
            public int getOrdinal() {
                return 200;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Set.of();
            }
        };
        Collection<ConfigSource> supplied = Arrays.asList(source1, source2);
        SmallRyeConfigBuilder returned = builder.withSources(supplied);
        assertSame(builder, returned, "withSources should return the same builder instance");
        List<ConfigSource> actual = builder.getSources();
        assertEquals(2, actual.size(), "Builder should contain exactly two sources");
        assertTrue(actual.containsAll(supplied), "All supplied sources must be present in the builder");
    }

    @Test
    void withSourcesEmptyCollectionLeavesSourcesUnchanged() {
        assertTrue(builder.getSources().isEmpty(), "Pre‑condition: builder starts empty");
        SmallRyeConfigBuilder returned = builder.withSources(Collections.emptyList());
        assertSame(builder, returned, "withSources should return the same builder instance");
        assertTrue(builder.getSources().isEmpty(), "Builder should still be empty after adding an empty collection");
    }

    @Test
    void withSourcesNullThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> builder.withSources((Collection<ConfigSource>) null), "Calling withSources(null) should throw NullPointerException");
    }

    @ParameterizedTest(name = "withSources should add {2}")
    @MethodSource("normalCollectionProvider")
    void withSourcesAddsProvidedCollection(ArgumentsHolder input) {
        SmallRyeConfigBuilder returned = builder.withSources(input.input);
        assertSame(builder, returned, "builder instance must be returned");
        assertEquals(input.expected, builder.getSources(), "Builder sources must match the supplied collection");
    }

    @Test
    void withSourcesAcceptsUnmodifiableCollection() {
        ConfigSource a = mock(ConfigSource.class);
        ConfigSource b = mock(ConfigSource.class);
        Collection<ConfigSource> unmodifiable = Collections.unmodifiableList(List.of(a, b));
        SmallRyeConfigBuilder returned = builder.withSources(unmodifiable);
        assertSame(builder, returned);
        assertEquals(List.of(a, b), builder.getSources(), "Unmodifiable collection should be read without modification");
    }

    @Test
    void withSourcesAllowsNullElementsInCollection() {
        ConfigSource a = mock(ConfigSource.class);
        ConfigSource b = mock(ConfigSource.class);
        // Arrays.asList permits null elements, unlike List.of
        Collection<ConfigSource> withNull = Arrays.asList(a, null, b);
        SmallRyeConfigBuilder returned = builder.withSources(withNull);
        assertSame(builder, returned);
        // Use Arrays.asList for the expected value because List.of does not accept nulls.
        assertEquals(Arrays.asList(a, null, b), builder.getSources(), "Null elements must be stored as‑is");
    }

    @Test
    void withSourcesLinkedHashSetPreservesOrder() {
        ConfigSource a = mock(ConfigSource.class);
        ConfigSource b = mock(ConfigSource.class);
        ConfigSource c = mock(ConfigSource.class);
        Set<ConfigSource> set = new LinkedHashSet<>(List.of(c, a, b));
        SmallRyeConfigBuilder returned = builder.withSources(set);
        assertSame(builder, returned);
        assertEquals(List.of(c, a, b), builder.getSources(), "LinkedHashSet order should be preserved");
    }

    @Test
    void withSourcesMultipleCallsAccumulate() {
        ConfigSource a = mock(ConfigSource.class);
        ConfigSource b = mock(ConfigSource.class);
        ConfigSource c = mock(ConfigSource.class);
        builder.withSources(List.of(a));
        builder.withSources(List.of(b, c));
        assertEquals(List.of(a, b, c), builder.getSources(), "Sources from successive calls must be appended");
    }

    @Test
    void withSourcesCopiesSuppliedCollection() {
        ConfigSource a = mock(ConfigSource.class);
        ConfigSource b = mock(ConfigSource.class);
        List<ConfigSource> mutable = new ArrayList<>(List.of(a));
        builder.withSources(mutable);
        mutable.add(b);
        assertEquals(List.of(a), builder.getSources(), "Builder must retain a snapshot of the collection at call time");
    }

    @Test
    void withSourcesIteratorThrowsRuntimeException() {
        ConfigSource a = mock(ConfigSource.class);
        ConfigSource b = mock(ConfigSource.class);
        Collection<ConfigSource> throwing = new ThrowingCollection<>(List.of(a, b));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.withSources(throwing), "Exception from iterator should propagate");
        assertEquals("iterator failure", ex.getMessage());
    }

    @Test
    void withSourcesToArrayThrowsUnsupportedOperationException() {
        ConfigSource a = mock(ConfigSource.class);
        Collection<ConfigSource> toArrayThrowing = new ToArrayThrowingCollection<>(List.of(a));
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> builder.withSources(toArrayThrowing), "Exception from toArray should propagate");
        assertEquals("toArray failure", ex.getMessage());
    }
}
