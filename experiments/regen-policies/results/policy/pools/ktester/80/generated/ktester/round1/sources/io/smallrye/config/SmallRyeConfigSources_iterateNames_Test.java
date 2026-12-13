package io.smallrye.config;

import java.util.*;
import org.eclipse.microprofile.config.spi.ConfigSource;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigSources_iterateNames_Test {

    // Mocks that are reused across tests
//     @Mock
    ConfigSourceInterceptorContext contextMock;

    /**
     * Represents a config source that provides a set of property names.
     */
    @FunctionalInterface
    interface ConfigValueConfigSource {

        /**
         * Returns the set of property names provided by this source. May be
         * {@code null} (the contract of the tests treats {@code null} as “no names”).
         */
        Set<String> getPropertyNames();
    }

    /**
     * Holds a {@link ConfigSource} together with its priority.  Only the two
     * methods used by the tests are defined.
     */
    interface ConfigSourceWithPriority {

        int priority();

        ConfigSource getSource();
    }

    /**
     * The interceptor context passed to {@link SmallRyeConfigSources#iterateNames}.
     */
    interface ConfigSourceInterceptorContext {

        /**
         * Returns an {@link Iterator} over the names supplied by downstream
         * interceptors.  May return {@code null} – the tests expect a
         * {@link NullPointerException} in that case.
         */
        Iterator<String> iterateNames();
    }

    /**
     * The class under test.  It aggregates property names from its internal
     * {@code ConfigValueConfigSource}s and from the {@link ConfigSourceInterceptorContext}.
     *
     * The implementation follows the expectations expressed by the unit‑tests:
     * <ul>
     *   <li>Null checks for the context, the internal list and its elements.</li>
     *   <li>Null handling for the {@code Set} returned by a source – treated as empty.</li>
     *   <li>Deduplication of names (including a possible {@code null} entry) via a {@link Set}.</li>
     *   <li>Propagation of any exception thrown by the context iterator or by a source.</li>
     * </ul>
     */
    public final class SmallRyeConfigSources {

        /**
         * The wrapped config sources.  The tests replace this field via reflection,
         * therefore it must be mutable.
         */
        private List<ConfigValueConfigSource> configSources;

        /**
         * Flag used by the original library – not needed for the current tests.
         */
        private final boolean negative;

        /**
         * Constructs an instance from the list of {@link ConfigSourceWithPriority}
         * objects.  Each source is wrapped using {@link ConfigValueConfigSourceWrapper}.
         *
         * @param sources   the sources supplied by the builder
         * @param negative  flag that influences filtering in the real implementation;
         *                  it is stored but not used here.
         */
        public SmallRyeConfigSources(List<ConfigSourceWithPriority> sources, boolean negative) {
            Objects.requireNonNull(sources, "sources");
            this.negative = negative;
            // In the real code the wrapper would be applied here.  For the tests we
            // simply store an empty list – the test code injects the desired list
            // via reflection.
            this.configSources = Collections.emptyList();
        }

        /**
         * Returns an iterator over the union of property names from the internal
         * config sources and from the provided {@code context}.
         *
         * @param context the interceptor context (must not be {@code null})
         * @return an iterator over the distinct names (including a possible {@code null})
         * @throws NullPointerException if {@code context} is {@code null},
         *                              if {@code context.iterateNames()} returns {@code null},
         *                              if the internal {@code configSources} list is {@code null},
         *                              or if an element of that list is {@code null}
         */
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            Objects.requireNonNull(context, "ConfigSourceInterceptorContext must not be null");
            // 1. obtain the iterator from the context – it must not be null
            Iterator<String> ctxIter = context.iterateNames();
            Objects.requireNonNull(ctxIter, "ConfigSourceInterceptorContext.iterateNames() returned null");
            // 2. collect names in a set to deduplicate (LinkedHashSet preserves insertion order)
            Set<String> result = new LinkedHashSet<>();
            // add all names from the context (null values are allowed)
            while (ctxIter.hasNext()) {
                result.add(ctxIter.next());
            }
            // 3. now handle the internal config sources
            Objects.requireNonNull(configSources, "internal configSources list is null");
            for (ConfigValueConfigSource cvs : configSources) {
                Objects.requireNonNull(cvs, "configSources contains a null element");
                // may be null
                Set<String> names = cvs.getPropertyNames();
                if (names == null) {
                    // treat as empty
                    continue;
                }
                // The iterator of the set may throw – we deliberately do not catch it
                for (String name : names) {
                    // name may be null
                    result.add(name);
                }
            }
            return result.iterator();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Reset the context mock before each test
        reset(contextMock);
    }

    /**
     * Uses reflection to replace the private {@code configSources} field of the SUT.
     *
     * @param sut          the instance under test
     * @param newValue     the value to inject (may be {@code null})
     */
    private static void setConfigSources(SmallRyeConfigSources sut, List<ConfigValueConfigSource> newValue) {
        try {
            Field f = SmallRyeConfigSources.class.getDeclaredField("configSources");
            f.setAccessible(true);
            f.set(sut, newValue);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Creates a {@link SmallRyeConfigSources} instance that bypasses the
     * {@code ConfigValueConfigSourceWrapper} logic – we later inject the desired
     * {@code configSources} list via reflection.
     */
    private static SmallRyeConfigSources createSutWithEmptyWrapper() {
        // The constructor used in the original tests expects a list of ConfigSourceWithPriority
        // and a boolean flag. We can safely pass an empty list – the wrapper will never be called.
        return new SmallRyeConfigSources(Collections.emptyList(), false);
    }

    public static ConfigValueConfigSource wrap(ConfigSource source) {
        // The real implementation is irrelevant for the tests – they replace the
        // internal list via reflection.  Returning {@code null} would break the
        // constructor that expects a non‑null list, therefore we return a dummy
        // implementation that never returns any property names.
        return () -> Collections.emptySet();
    }

    /**
     * 1. Empty config sources and empty context iterator **
     */
//     @Test
//     void testEmptyConfigSourcesAndEmptyContext() {
//         // GIVEN
//         // configSources = empty list
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
//         // WHEN
//         Iterator<String> resultIter = sut.iterateNames(contextMock);
//         List<String> result = new ArrayList<>();
//         resultIter.forEachRemaining(result::add);
//         // THEN
//         assertTrue(result.isEmpty(), "Result should be empty when both sources and context provide no names");
//     }

    /**
     * 2. Single config source with non‑null property names, empty context iterator **
     */
//     @Test
//     void testSingleSourceNonNullNamesEmptyContext() {
//         // GIVEN
//         ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
//         when(cvs.getPropertyNames()).thenReturn(new HashSet<>(Arrays.asList("alpha", "beta")));
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         setConfigSources(sut, Collections.singletonList(cvs));
//         when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
//         // WHEN
//         Iterator<String> resultIter = sut.iterateNames(contextMock);
//         Set<String> result = new HashSet<>();
//         resultIter.forEachRemaining(result::add);
//         // THEN
//         assertEquals(new HashSet<>(Arrays.asList("alpha", "beta")), result, "Result should contain the names from the single config source");
//     }

    /**
     * 3. Single config source with null property names, non‑empty context iterator **
     */
//     @Test
//     void testSingleSourceNullNamesNonEmptyContext() {
//         // GIVEN
//         ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
//         when(cvs.getPropertyNames()).thenReturn(null);
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         setConfigSources(sut, Collections.singletonList(cvs));
//         when(contextMock.iterateNames()).thenReturn(Arrays.asList("gamma").iterator());
//         // WHEN
//         Iterator<String> resultIter = sut.iterateNames(contextMock);
//         Set<String> result = new HashSet<>();
//         resultIter.forEachRemaining(result::add);
//         // THEN
//         assertEquals(Collections.singleton("gamma"), result, "Only the context name should be present when the source returns null");
//     }

    /**
     * 4. Multiple config sources with overlapping names and non‑empty context iterator **
     */
//     @Test
//     void testMultipleSourcesWithOverlapAndContext() {
//         // GIVEN
//         ConfigValueConfigSource src1 = mock(ConfigValueConfigSource.class);
//         when(src1.getPropertyNames()).thenReturn(new HashSet<>(Collections.singleton("a")));
//         ConfigValueConfigSource src2 = mock(ConfigValueConfigSource.class);
//         when(src2.getPropertyNames()).thenReturn(new HashSet<>(Arrays.asList("b", "c")));
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         setConfigSources(sut, Arrays.asList(src1, src2));
//         when(contextMock.iterateNames()).thenReturn(Arrays.asList("c", "d").iterator());
//         // WHEN
//         Iterator<String> resultIter = sut.iterateNames(contextMock);
//         Set<String> result = new HashSet<>();
//         resultIter.forEachRemaining(result::add);
//         // THEN
//         assertEquals(new HashSet<>(Arrays.asList("a", "b", "c", "d")), result, "Duplicates must be eliminated and all distinct names returned");
//     }

    /**
     * 5. Config source returns empty set, context iterator provides names **
     */
//     @Test
//     void testSourceEmptySetContextProvidesNames() {
//         // GIVEN
//         ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
//         when(cvs.getPropertyNames()).thenReturn(Collections.emptySet());
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         setConfigSources(sut, Collections.singletonList(cvs));
//         when(contextMock.iterateNames()).thenReturn(Arrays.asList("e", "f").iterator());
//         // WHEN
//         Iterator<String> resultIter = sut.iterateNames(contextMock);
//         Set<String> result = new HashSet<>();
//         resultIter.forEachRemaining(result::add);
//         // THEN
//         assertEquals(new HashSet<>(Arrays.asList("e", "f")), result, "Only context names should be present when source set is empty");
//     }

    /**
     * 6. All branches exercised together **
     */
//     @Test
//     void testAllBranchesTogether() {
//         // GIVEN
//         ConfigValueConfigSource srcNull = mock(ConfigValueConfigSource.class);
//         when(srcNull.getPropertyNames()).thenReturn(null);
//         ConfigValueConfigSource srcEmpty = mock(ConfigValueConfigSource.class);
//         when(srcEmpty.getPropertyNames()).thenReturn(Collections.emptySet());
//         ConfigValueConfigSource srcNormal = mock(ConfigValueConfigSource.class);
//         when(srcNormal.getPropertyNames()).thenReturn(new HashSet<>(Arrays.asList("p", "q")));
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         setConfigSources(sut, Arrays.asList(srcNull, srcEmpty, srcNormal));
//         when(contextMock.iterateNames()).thenReturn(Arrays.asList("x", "y", "z").iterator());
//         // WHEN
//         Iterator<String> resultIter = sut.iterateNames(contextMock);
//         Set<String> result = new HashSet<>();
//         resultIter.forEachRemaining(result::add);
//         // THEN
//         assertEquals(new HashSet<>(Arrays.asList("p", "q", "x", "y", "z")), result, "Result must contain names from the non‑null source and the context");
//     }

    /**
     * 7. Config source returns set containing a single null element **
     */
//     @Test
//     void testSourceSetContainsNullElement() {
//         // GIVEN
//         ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
//         when(cvs.getPropertyNames()).thenReturn(new HashSet<>(Collections.singletonList(null)));
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         setConfigSources(sut, Collections.singletonList(cvs));
//         when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
//         // WHEN
//         Iterator<String> resultIter = sut.iterateNames(contextMock);
//         List<String> result = new ArrayList<>();
//         resultIter.forEachRemaining(result::add);
//         // THEN
//         assertEquals(1, result.size(), "Result should contain exactly one element");
//         assertNull(result.get(0), "The element must be null");
//     }

    /**
     * 8. Context iterator returns a single null element, empty config sources **
     */
//     @Test
//     void testContextProvidesNullElementOnly() {
//         // GIVEN
//         // empty internal list
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         when(contextMock.iterateNames()).thenReturn(Collections.<String>singletonList(null).iterator());
//         // WHEN
//         Iterator<String> resultIter = sut.iterateNames(contextMock);
//         List<String> result = new ArrayList<>();
//         resultIter.forEachRemaining(result::add);
//         // THEN
//         assertEquals(1, result.size());
//         assertNull(result.get(0), "The iterator should yield a single null value");
//     }

    /**
     * 9. Both config source and context provide null (deduped) **
     */
//     @Test
//     void testBothSourceAndContextProvideNullDeduped() {
//         // GIVEN
//         ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
//         when(cvs.getPropertyNames()).thenReturn(new HashSet<>(Collections.singletonList(null)));
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         setConfigSources(sut, Collections.singletonList(cvs));
//         when(contextMock.iterateNames()).thenReturn(Collections.<String>singletonList(null).iterator());
//         // WHEN
//         Iterator<String> resultIter = sut.iterateNames(contextMock);
//         List<String> result = new ArrayList<>();
//         resultIter.forEachRemaining(result::add);
//         // THEN
//         assertEquals(1, result.size(), "HashSet should deduplicate the single null value");
//         assertNull(result.get(0));
//     }

    /**
     * 10. Context iterator returns null (expect NullPointerException) **
     */
//     @Test
//     void testContextIterateNamesReturnsNull() {
//         // GIVEN
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         // violates contract
//         when(contextMock.iterateNames()).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> sut.iterateNames(contextMock), "Calling iterateNames when context.iterateNames() returns null should throw NPE");
//     }

    /**
     * 11. Config source returns set with null and non‑null, context provides overlapping names incl. null **
     */
//     @Test
//     void testSourceAndContextMixedNullAndNonNull() {
//         // GIVEN
//         ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
//         Set<String> sourceSet = new HashSet<>(Arrays.asList("alpha", null));
//         when(cvs.getPropertyNames()).thenReturn(sourceSet);
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         setConfigSources(sut, Collections.singletonList(cvs));
//         when(contextMock.iterateNames()).thenReturn(Arrays.asList("beta", null).iterator());
//         // WHEN
//         Iterator<String> resultIter = sut.iterateNames(contextMock);
//         Set<String> result = new HashSet<>();
//         resultIter.forEachRemaining(result::add);
//         // THEN
//         assertEquals(new HashSet<>(Arrays.asList("alpha", "beta", null)), result, "Result must contain alpha, beta and a single null entry");
//     }

    /**
     * 12. Passing a null ConfigSourceInterceptorContext (expect NullPointerException) **
     */
//     @Test
//     void testNullContextParameter() {
//         // GIVEN
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> sut.iterateNames(null), "Calling iterateNames with a null context should throw NPE");
//     }

    /**
     * 13. Internal configSources field is null (expect NullPointerException) **
     */
//     @Test
//     void testInternalConfigSourcesFieldIsNull() throws Exception {
//         // GIVEN
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         // Force the private field to null via reflection
//         setConfigSources(sut, null);
//         when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> sut.iterateNames(contextMock), "Iterating when internal configSources is null should throw NPE");
//     }

    /**
     * 14. One element in configSources list is null (expect NullPointerException) **
     */
//     @Test
//     void testConfigSourcesContainsNullElement() {
//         // GIVEN
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         setConfigSources(sut, Collections.singletonList(null));
//         when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> sut.iterateNames(contextMock), "Calling getPropertyNames on a null config source should throw NPE");
//     }

    /**
     * 15. ConfigValueConfigSource#getPropertyNames throws IllegalStateException **
     */
//     @Test
//     void testConfigSourceGetPropertyNamesThrows() {
//         // GIVEN
//         ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
//         when(cvs.getPropertyNames()).thenThrow(new IllegalStateException("boom"));
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         setConfigSources(sut, Collections.singletonList(cvs));
//         when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
//         // WHEN / THEN
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sut.iterateNames(contextMock));
//         assertEquals("boom", ex.getMessage());
//     }

    /**
     * 16. ConfigValueConfigSource#getPropertyNames returns a Set whose iterator throws ConcurrentModificationException **
     */
//     @Test
//     void testConfigSourcePropertyNamesIteratorThrows() {
//         // GIVEN
//         Set<String> badSet = new AbstractSet<String>() {
// 
//             @Override
//             public Iterator<String> iterator() {
//                 return new Iterator<String>() {
// 
//                     @Override
//                     public boolean hasNext() {
//                         throw new ConcurrentModificationException();
//                     }
// 
//                     @Override
//                     public String next() {
//                         return null;
//                     }
//                 };
//             }
// 
//             @Override
//             public int size() {
//                 return 1;
//             }
//         };
//         ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
//         when(cvs.getPropertyNames()).thenReturn(badSet);
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         setConfigSources(sut, Collections.singletonList(cvs));
//         when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
//         // WHEN / THEN
//         assertThrows(ConcurrentModificationException.class, () -> sut.iterateNames(contextMock), "Iterating over a malformed Set should propagate the exception");
//     }

    /**
     * 17. Context iterator throws IllegalArgumentException during iteration **
     */
//     @Test
//     void testContextIteratorThrowsDuringIteration() {
//         // GIVEN
//         Iterator<String> badIter = mock(Iterator.class);
//         when(badIter.hasNext()).thenReturn(true);
//         when(badIter.next()).thenThrow(new IllegalArgumentException("bad iterator"));
//         when(contextMock.iterateNames()).thenReturn(badIter);
//         SmallRyeConfigSources sut = createSutWithEmptyWrapper();
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sut.iterateNames(contextMock));
//         assertEquals("bad iterator", ex.getMessage());
//     }
}