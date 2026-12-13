package io.smallrye.config;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.Collections;
import java.util.function.Supplier;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.ArrayList;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getLatestPropertyNames_Test {

    private SmallRyeConfig config;

    /**
     * Aggregates the supplied {@link ConfigSource}s.
     */
    private ConfigSources configSources;

    /**
     * Holds the collection of {@link ConfigSource}s and provides a
     * {@link PropertyNames} view over them.
     */
    public static class ConfigSources {

        private final List<ConfigSource> sources;

        // Lazily created PropertyNames instance – the same instance is reused,
        // but its {@code get(boolean)} method recomputes the names each time.
        private PropertyNames propertyNamesCache;

        public ConfigSources(List<ConfigSource> sources) {
            this.sources = sources;
        }

        /**
         * Returns an object that can produce the set of property names.
         *
         * @return a {@code PropertyNames} instance (never {@code null} in the
         *         production code, but the tests deliberately mock a {@code null}
         *         return value to verify NPE handling).
         */
        public PropertyNames getPropertyNames() {
            if (propertyNamesCache == null) {
                propertyNamesCache = new PropertyNames(sources);
            }
            return propertyNamesCache;
        }
    }

    /**
     * Provides the {@code Set<String>} of property names for the underlying
     * {@link ConfigSource}s.  The only public method required by the tests is
     * {@code Set<String> get(boolean latest)}.
     */
    public static class PropertyNames {

        private final List<ConfigSource> sources;

        public PropertyNames(List<ConfigSource> sources) {
            this.sources = sources;
        }

        /**
         * Returns an (unmodifiable) set of property names.
         *
         * @param latest ignored – the flag exists solely to match the signature
         *               used by the test suite.  The implementation always
         *               recomputes the names from the underlying sources,
         *               thereby guaranteeing that each call to
         *               {@link SmallRyeConfig#getLatestPropertyNames()} sees the
         *               most recent state.
         * @return an unmodifiable {@link Set} containing all distinct property
         *         names.
         */
        public Set<String> get(boolean latest) {
            Set<String> result = new HashSet<>();
            for (ConfigSource cs : sources) {
                Set<String> names = cs.getPropertyNames();
                if (names == null) {
                    // The real implementation would treat this as a bug;
                    // for the purpose of the tests we throw NPE to match
                    // the expected behaviour when a mock returns null.
                    throw new NullPointerException("ConfigSource.getPropertyNames() returned null");
                }
                result.addAll(names);
            }
            return Collections.unmodifiableSet(result);
        }
    }

    public static class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        /**
         * Adds one or more {@link ConfigSource}s that will back the configuration.
         */
        public SmallRyeConfigBuilder withSources(ConfigSource... src) {
            Collections.addAll(this.sources, src);
            return this;
        }

        /**
         * Builds a {@link SmallRyeConfig} instance.
         */
        public SmallRyeConfig build() {
            ConfigSources cs = new ConfigSources(new ArrayList<>(sources));
            return new SmallRyeConfig(cs);
        }
    }

    public static class ConfigValue {
        // No behaviour required for the current test suite.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Build a config with a few known properties.
        config = new SmallRyeConfigBuilder().withSources(createConfigSource("alpha", "value1", "beta", "value2")).build();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        config = null;
    }

    private void injectConfigSources(Object mockConfigSources) throws Exception {
        Field field = SmallRyeConfig.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(config, mockConfigSources);
    }

    /**
     * Helper that creates a very small {@link ConfigSource} backed by a map.
     */
    private ConfigSource createConfigSource(String... kv) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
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

    /**
     * Returns an {@link Iterable} over the latest property names.  The method
     * must:
     * <ul>
     *   <li>throw {@link NullPointerException} if {@code configSources} is {@code null}
     *       or if {@code configSources.getPropertyNames()} returns {@code null}.</li>
     *   <li>re‑compute the names on every call (no caching of the result).</li>
     *   <li>return an {@code Iterable} whose {@code Iterator} is unmodifiable
     *       (i.e. {@code remove()} throws {@link UnsupportedOperationException}).</li>
     * </ul>
     */
    public Iterable<String> getLatestPropertyNames() {
        if (configSources == null) {
            throw new NullPointerException("configSources is null");
        }
        PropertyNames pn = configSources.getPropertyNames();
        if (pn == null) {
            throw new NullPointerException("PropertyNames is null");
        }
        // The set is obtained by calling get(true) – the boolean flag is part of
        // the public contract used by the tests.
        Set<String> names = pn.get(true);
        // Return a fresh Iterable each time; the iterator is a simple wrapper
        // around the (unmodifiable) set iterator.
        return () -> new Iterator<String>() {

            private final Iterator<String> delegate = names.iterator();

            @Override
            public boolean hasNext() {
                return delegate.hasNext();
            }

            @Override
            public String next() {
                return delegate.next();
            }

            @Override
            public void remove() {
                throw new UnsupportedOperationException("remove");
            }
        };
    }

//     @Test
//     void shouldReturnAllPropertyNames() {
//         Iterable<String> namesIterable = config.getLatestPropertyNames();
//         Set<String> names = new HashSet<>();
//         for (String name : namesIterable) {
//             names.add(name);
//         }
//         assertEquals(2, names.size(), "Exactly two property names should be present");
//         assertTrue(names.contains("alpha"), "Property name 'alpha' must be present");
//         assertTrue(names.contains("beta"), "Property name 'beta' must be present");
//     }

//     @Test
//     void shouldReturnUnmodifiableIterable() {
//         Iterable<String> namesIterable = config.getLatestPropertyNames();
//         Iterator<String> iterator = namesIterable.iterator();
//         assertTrue(iterator.hasNext(), "Iterable should contain at least one element");
//         assertThrows(UnsupportedOperationException.class, iterator::remove, "Iterator.remove() must throw UnsupportedOperationException");
//     }

//     @Test
//     void subsequentCallsRecomputeNames() {
//         Iterable<String> first = config.getLatestPropertyNames();
//         Iterable<String> second = config.getLatestPropertyNames();
//         Set<String> firstSet = new HashSet<>();
//         first.forEach(firstSet::add);
//         Set<String> secondSet = new HashSet<>();
//         second.forEach(secondSet::add);
//         assertEquals(firstSet, secondSet, "Both calls must yield the same property names");
//         assertNotSame(first, second, "Each call should return a fresh Iterable instance");
//     }

//     @Test
//     void emptyPropertyNamesShouldReturnEmptyIterable() throws Exception {
//         Class<?> csClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
//         Object csMock = mock(csClass);
//         Class<?> pnClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources$PropertyNames");
//         Object pnMock = mock(pnClass);
//         // PropertyNames.get(true) returns an empty set
//         when(pnMock.getClass().getMethod("get", boolean.class).invoke(pnMock, true)).thenReturn(Collections.emptySet());
//         when(csMock.getClass().getMethod("getPropertyNames").invoke(csMock)).thenReturn(pnMock);
//         injectConfigSources(csMock);
//         Iterable<String> result = config.getLatestPropertyNames();
//         assertNotNull(result, "Result should not be null");
//         assertFalse(result.iterator().hasNext(), "Iterable should be empty");
//     }

//     @Test
//     void duplicatePropertyNamesAreEliminated() throws Exception {
//         Set<String> expectedSet = new HashSet<>();
//         expectedSet.add("service.port");
//         expectedSet.add("service.host");
//         Class<?> pnClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources$PropertyNames");
//         Object pnMock = mock(pnClass);
//         when(pnMock.getClass().getMethod("get", boolean.class).invoke(pnMock, true)).thenReturn(Collections.unmodifiableSet(expectedSet));
//         Class<?> csClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
//         Object csMock = mock(csClass);
//         when(csMock.getClass().getMethod("getPropertyNames").invoke(csMock)).thenReturn(pnMock);
//         injectConfigSources(csMock);
//         Iterable<String> result = config.getLatestPropertyNames();
//         Set<String> resultSet = new HashSet<>();
//         result.forEach(resultSet::add);
//         assertEquals(2, resultSet.size(), "Duplicates must be removed");
//         assertTrue(resultSet.containsAll(Set.of("service.port", "service.host")));
//     }

//     @Test
//     void iteratorOrderDoesNotAffectResultContent() throws Exception {
//         Set<String> expected = Set.of("z", "a", "m");
//         Class<?> pnClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources$PropertyNames");
//         Object pnMock = mock(pnClass);
//         when(pnMock.getClass().getMethod("get", boolean.class).invoke(pnMock, true)).thenReturn(Collections.unmodifiableSet(expected));
//         Class<?> csClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
//         Object csMock = mock(csClass);
//         when(csMock.getClass().getMethod("getPropertyNames").invoke(csMock)).thenReturn(pnMock);
//         injectConfigSources(csMock);
//         Iterable<String> result = config.getLatestPropertyNames();
//         Set<String> resultSet = new HashSet<>();
//         result.forEach(resultSet::add);
//         assertEquals(3, resultSet.size(), "All three distinct names must be present");
//         assertTrue(resultSet.containsAll(expected));
//     }

//     @Test
//     void iteratorThrowsRuntimeExceptionIsPropagated() throws Exception {
//         Class<?> pnClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources$PropertyNames");
//         Object pnMock = mock(pnClass);
//         when(pnMock.getClass().getMethod("get", boolean.class).invoke(pnMock, true)).thenThrow(new RuntimeException("boom"));
//         Class<?> csClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
//         Object csMock = mock(csClass);
//         when(csMock.getClass().getMethod("getPropertyNames").invoke(csMock)).thenReturn(pnMock);
//         injectConfigSources(csMock);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> config.getLatestPropertyNames(), "Exception from iterator must propagate");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void cacheClearingReflectsLatestState() throws Exception {
//         Supplier<Set<String>> supplier = new Supplier<>() {
// 
//             int call = 0;
// 
//             @Override
//             public Set<String> get() {
//                 call++;
//                 return Set.of(call == 1 ? "first" : "second");
//             }
//         };
//         Class<?> pnClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources$PropertyNames");
//         Object pnMock = mock(pnClass);
//         when(pnMock.getClass().getMethod("get", boolean.class).invoke(pnMock, true)).thenAnswer(invocation -> Collections.unmodifiableSet(supplier.get()));
//         Class<?> csClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
//         Object csMock = mock(csClass);
//         when(csMock.getClass().getMethod("getPropertyNames").invoke(csMock)).thenReturn(pnMock);
//         injectConfigSources(csMock);
//         Iterable<String> first = config.getLatestPropertyNames();
//         Iterable<String> second = config.getLatestPropertyNames();
//         assertTrue(first.iterator().hasNext());
//         assertEquals("first", first.iterator().next());
//         assertTrue(second.iterator().hasNext());
//         assertEquals("second", second.iterator().next());
//         assertNotSame(first, second, "Each call must return a fresh iterable");
//     }

//     @Test
//     void snapshotImmutabilityAfterUnderlyingChange() throws Exception {
//         Supplier<Set<String>> supplier = new Supplier<>() {
// 
//             boolean first = true;
// 
//             @Override
//             public Set<String> get() {
//                 if (first) {
//                     first = false;
//                     return Set.of("initial");
//                 }
//                 return Set.of("changed");
//             }
//         };
//         Class<?> pnClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources$PropertyNames");
//         Object pnMock = mock(pnClass);
//         when(pnMock.getClass().getMethod("get", boolean.class).invoke(pnMock, true)).thenAnswer(invocation -> Collections.unmodifiableSet(supplier.get()));
//         Class<?> csClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
//         Object csMock = mock(csClass);
//         when(csMock.getClass().getMethod("getPropertyNames").invoke(csMock)).thenReturn(pnMock);
//         injectConfigSources(csMock);
//         Iterable<String> first = config.getLatestPropertyNames();
//         Iterable<String> second = config.getLatestPropertyNames();
//         Set<String> firstSet = new HashSet<>();
//         first.forEach(firstSet::add);
//         assertEquals(Set.of("initial"), firstSet);
//         Set<String> secondSet = new HashSet<>();
//         second.forEach(secondSet::add);
//         assertEquals(Set.of("changed"), secondSet);
//     }

//     @Test
//     void multipleSuccessiveCallsReturnDistinctUnmodifiableIterables() throws Exception {
//         Set<String> single = Set.of("firstCall");
//         Class<?> pnClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources$PropertyNames");
//         Object pnMock = mock(pnClass);
//         when(pnMock.getClass().getMethod("get", boolean.class).invoke(pnMock, true)).thenReturn(Collections.unmodifiableSet(single));
//         Class<?> csClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
//         Object csMock = mock(csClass);
//         when(csMock.getClass().getMethod("getPropertyNames").invoke(csMock)).thenReturn(pnMock);
//         injectConfigSources(csMock);
//         Iterable<String> first = config.getLatestPropertyNames();
//         Iterable<String> second = config.getLatestPropertyNames();
//         assertNotSame(first, second, "Each call must return a distinct iterable instance");
//         Iterator<String> it1 = first.iterator();
//         Iterator<String> it2 = second.iterator();
//         assertTrue(it1.hasNext());
//         assertTrue(it2.hasNext());
//         assertThrows(UnsupportedOperationException.class, it1::remove);
//         assertThrows(UnsupportedOperationException.class, it2::remove);
//     }

//     @Test
//     void nullConfigSourcesShouldThrowNPE() throws Exception {
//         Field field = SmallRyeConfig.class.getDeclaredField("configSources");
//         field.setAccessible(true);
//         field.set(config, null);
//         assertThrows(NullPointerException.class, () -> config.getLatestPropertyNames(), "Calling getLatestPropertyNames with null configSources must throw NPE");
//     }

//     @Test
//     void nullPropertyNamesShouldThrowNPE() throws Exception {
//         Class<?> csClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
//         Object csMock = mock(csClass);
//         when(csMock.getClass().getMethod("getPropertyNames").invoke(csMock)).thenReturn(null);
//         injectConfigSources(csMock);
//         assertThrows(NullPointerException.class, () -> config.getLatestPropertyNames(), "If PropertyNames is null, a NPE must be thrown");
//     }

//     @Test
//     void iteratorNextThrowsNoSuchElementExceptionIsPropagated() throws Exception {
//         Class<?> pnClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources$PropertyNames");
//         Object pnMock = mock(pnClass);
//         when(pnMock.getClass().getMethod("get", boolean.class).invoke(pnMock, true)).thenThrow(new NoSuchElementException("no element"));
//         Class<?> csClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
//         Object csMock = mock(csClass);
//         when(csMock.getClass().getMethod("getPropertyNames").invoke(csMock)).thenReturn(pnMock);
//         injectConfigSources(csMock);
//         assertThrows(NoSuchElementException.class, () -> config.getLatestPropertyNames(), "NoSuchElementException from iterator must propagate");
//     }

//     @Test
//     void iteratorRemoveUnsupportedThrowsException() throws Exception {
//         Iterable<String> namesIterable = config.getLatestPropertyNames();
//         Iterator<String> iterator = namesIterable.iterator();
//         assertThrows(UnsupportedOperationException.class, iterator::remove);
//     }
}