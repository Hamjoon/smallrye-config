package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import io.smallrye.config.SmallRyeConfig.ConfigSourceWithPriority;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSources_iterateNames_Test {

    // Mocks that are reused across tests
    @Mock
    ConfigSourceInterceptorContext contextMock;

    @BeforeEach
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
        // The real implementation is irrelevant for the tests because it is mocked.
        return null;
    }

    /**
     * Verifies that {@code iterateNames} returns the union of property names
     * from the wrapped config sources and the names supplied by the
     * {@link ConfigSourceInterceptorContext}.
     */
//     @Test
//     void testIterateNamesAggregatesBothSources() {
//         // ----- GIVEN ---------------------------------------------------------
//         // 1. Mock a ConfigSourceWithPriority that will be accepted by the constructor
//         ConfigSourceWithPriority cswpMock = mock(ConfigSourceWithPriority.class);
//         // positive priority
//         when(cswpMock.priority()).thenReturn(10);
//         when(cswpMock.getSource()).thenReturn(mock(ConfigSource.class));
//         // 2. Mock the ConfigValueConfigSource that will be wrapped
//         ConfigValueConfigSource cvsMock = mock(ConfigValueConfigSource.class);
//         Set<String> sourceNames = new HashSet<>(Arrays.asList("a", "b"));
//         when(cvsMock.getPropertyNames()).thenReturn(sourceNames);
//         // 3. Stub the static wrapper to return our mock ConfigValueConfigSource
//         try (MockedStatic<ConfigValueConfigSourceWrapper> wrapperMock = mockStatic(ConfigValueConfigSourceWrapper.class)) {
//             wrapperMock.when(() -> ConfigValueConfigSourceWrapper.wrap(any())).thenReturn(cvsMock);
//             // 4. Prepare the context iterator (names that come from downstream interceptors)
//             Iterator<String> downstreamIter = Arrays.asList("c", "d").iterator();
//             when(contextMock.iterateNames()).thenReturn(downstreamIter);
//             // 5. Build the SmallRyeConfigSources instance (negative = false)
//             List<ConfigSourceWithPriority> list = Collections.singletonList(cswpMock);
//             SmallRyeConfigSources sut = new SmallRyeConfigSources(list, false);
//             // ----- WHEN ------------------------------------------------------
//             Iterator<String> resultIter = sut.iterateNames(contextMock);
//             Set<String> result = new HashSet<>();
//             resultIter.forEachRemaining(result::add);
//             // ----- THEN ------------------------------------------------------
//             assertEquals(new HashSet<>(Arrays.asList("a", "b", "c", "d")), result, "The iterator should contain the union of source and context names");
//         }
//     }

    /**
     * Verifies that a {@code null} property name set from a wrapped config source
     * is ignored and does not cause a {@link NullPointerException}.
     */
//     @Test
//     void testIterateNamesHandlesNullPropertyNames() {
//         // ----- GIVEN ---------------------------------------------------------
//         ConfigSourceWithPriority cswpMock = mock(ConfigSourceWithPriority.class);
//         when(cswpMock.priority()).thenReturn(5);
//         when(cswpMock.getSource()).thenReturn(mock(ConfigSource.class));
//         ConfigValueConfigSource cvsMock = mock(ConfigValueConfigSource.class);
//         // Simulate a source that returns null for property names
//         when(cvsMock.getPropertyNames()).thenReturn(null);
//         try (MockedStatic<ConfigValueConfigSourceWrapper> wrapperMock = mockStatic(ConfigValueConfigSourceWrapper.class)) {
//             wrapperMock.when(() -> ConfigValueConfigSourceWrapper.wrap(any())).thenReturn(cvsMock);
//             // Context supplies a single name
//             Iterator<String> downstreamIter = Collections.singletonList("onlyFromContext").iterator();
//             when(contextMock.iterateNames()).thenReturn(downstreamIter);
//             List<ConfigSourceWithPriority> list = Collections.singletonList(cswpMock);
//             SmallRyeConfigSources sut = new SmallRyeConfigSources(list, false);
//             // ----- WHEN ------------------------------------------------------
//             Iterator<String> resultIter = sut.iterateNames(contextMock);
//             Set<String> result = new HashSet<>();
//             resultIter.forEachRemaining(result::add);
//             // ----- THEN ------------------------------------------------------
//             assertEquals(Collections.singleton("onlyFromContext"), result, "When a source returns null, only the context names should be present");
//         }
//     }

    /**
     * Verifies that the {@code negative} flag correctly filters config sources
     * based on their priority (only priorities < 0 are kept when negative is true).
     */
//     @Test
//     void testNegativeFlagFiltersByPriority() {
//         // ----- GIVEN ---------------------------------------------------------
//         // Source with negative priority (should be kept when negative = true)
//         ConfigSourceWithPriority negativeCswp = mock(ConfigSourceWithPriority.class);
//         when(negativeCswp.priority()).thenReturn(-3);
//         when(negativeCswp.getSource()).thenReturn(mock(ConfigSource.class));
//         ConfigValueConfigSource negativeCvs = mock(ConfigValueConfigSource.class);
//         when(negativeCvs.getPropertyNames()).thenReturn(Collections.singleton("neg"));
//         // Source with positive priority (should be discarded when negative = true)
//         ConfigSourceWithPriority positiveCswp = mock(ConfigSourceWithPriority.class);
//         when(positiveCswp.priority()).thenReturn(7);
//         when(positiveCswp.getSource()).thenReturn(mock(ConfigSource.class));
//         ConfigValueConfigSource positiveCvs = mock(ConfigValueConfigSource.class);
//         when(positiveCvs.getPropertyNames()).thenReturn(Collections.singleton("pos"));
//         try (MockedStatic<ConfigValueConfigSourceWrapper> wrapperMock = mockStatic(ConfigValueConfigSourceWrapper.class)) {
//             // First call wraps the negative source, second call wraps the positive source
//             wrapperMock.when(() -> ConfigValueConfigSourceWrapper.wrap(negativeCswp.getSource())).thenReturn(negativeCvs);
//             wrapperMock.when(() -> ConfigValueConfigSourceWrapper.wrap(positiveCswp.getSource())).thenReturn(positiveCvs);
//             // Context returns no extra names
//             when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
//             List<ConfigSourceWithPriority> list = Arrays.asList(negativeCswp, positiveCswp);
//             // negative = true
//             SmallRyeConfigSources sut = new SmallRyeConfigSources(list, true);
//             // ----- WHEN ------------------------------------------------------
//             Iterator<String> resultIter = sut.iterateNames(contextMock);
//             Set<String> result = new HashSet<>();
//             resultIter.forEachRemaining(result::add);
//             // ----- THEN ------------------------------------------------------
//             assertEquals(Collections.singleton("neg"), result, "Only the config source with negative priority should be present when negative flag is true");
//         }
//     }

    /**
     * 1. Empty config sources and empty context iterator **
     */
    @Test
    void testEmptyConfigSourcesAndEmptyContext() {
        // GIVEN
        // configSources = empty list
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
        // WHEN
        Iterator<String> resultIter = sut.iterateNames(contextMock);
        List<String> result = new ArrayList<>();
        resultIter.forEachRemaining(result::add);
        // THEN
        assertTrue(result.isEmpty(), "Result should be empty when both sources and context provide no names");
    }

    /**
     * 2. Single config source with non‑null property names, empty context iterator **
     */
    @Test
    void testSingleSourceNonNullNamesEmptyContext() {
        // GIVEN
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        when(cvs.getPropertyNames()).thenReturn(new HashSet<>(Arrays.asList("alpha", "beta")));
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        setConfigSources(sut, Collections.singletonList(cvs));
        when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
        // WHEN
        Iterator<String> resultIter = sut.iterateNames(contextMock);
        Set<String> result = new HashSet<>();
        resultIter.forEachRemaining(result::add);
        // THEN
        assertEquals(new HashSet<>(Arrays.asList("alpha", "beta")), result, "Result should contain the names from the single config source");
    }

    /**
     * 3. Single config source with null property names, non‑empty context iterator **
     */
    @Test
    void testSingleSourceNullNamesNonEmptyContext() {
        // GIVEN
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        when(cvs.getPropertyNames()).thenReturn(null);
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        setConfigSources(sut, Collections.singletonList(cvs));
        when(contextMock.iterateNames()).thenReturn(Arrays.asList("gamma").iterator());
        // WHEN
        Iterator<String> resultIter = sut.iterateNames(contextMock);
        Set<String> result = new HashSet<>();
        resultIter.forEachRemaining(result::add);
        // THEN
        assertEquals(Collections.singleton("gamma"), result, "Only the context name should be present when the source returns null");
    }

    /**
     * 4. Multiple config sources with overlapping names and non‑empty context iterator **
     */
    @Test
    void testMultipleSourcesWithOverlapAndContext() {
        // GIVEN
        ConfigValueConfigSource src1 = mock(ConfigValueConfigSource.class);
        when(src1.getPropertyNames()).thenReturn(new HashSet<>(Collections.singleton("a")));
        ConfigValueConfigSource src2 = mock(ConfigValueConfigSource.class);
        when(src2.getPropertyNames()).thenReturn(new HashSet<>(Arrays.asList("b", "c")));
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        setConfigSources(sut, Arrays.asList(src1, src2));
        when(contextMock.iterateNames()).thenReturn(Arrays.asList("c", "d").iterator());
        // WHEN
        Iterator<String> resultIter = sut.iterateNames(contextMock);
        Set<String> result = new HashSet<>();
        resultIter.forEachRemaining(result::add);
        // THEN
        assertEquals(new HashSet<>(Arrays.asList("a", "b", "c", "d")), result, "Duplicates must be eliminated and all distinct names returned");
    }

    /**
     * 5. Config source returns empty set, context iterator provides names **
     */
    @Test
    void testSourceEmptySetContextProvidesNames() {
        // GIVEN
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        when(cvs.getPropertyNames()).thenReturn(Collections.emptySet());
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        setConfigSources(sut, Collections.singletonList(cvs));
        when(contextMock.iterateNames()).thenReturn(Arrays.asList("e", "f").iterator());
        // WHEN
        Iterator<String> resultIter = sut.iterateNames(contextMock);
        Set<String> result = new HashSet<>();
        resultIter.forEachRemaining(result::add);
        // THEN
        assertEquals(new HashSet<>(Arrays.asList("e", "f")), result, "Only context names should be present when source set is empty");
    }

    /**
     * 6. All branches exercised together **
     */
    @Test
    void testAllBranchesTogether() {
        // GIVEN
        ConfigValueConfigSource srcNull = mock(ConfigValueConfigSource.class);
        when(srcNull.getPropertyNames()).thenReturn(null);
        ConfigValueConfigSource srcEmpty = mock(ConfigValueConfigSource.class);
        when(srcEmpty.getPropertyNames()).thenReturn(Collections.emptySet());
        ConfigValueConfigSource srcNormal = mock(ConfigValueConfigSource.class);
        when(srcNormal.getPropertyNames()).thenReturn(new HashSet<>(Arrays.asList("p", "q")));
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        setConfigSources(sut, Arrays.asList(srcNull, srcEmpty, srcNormal));
        when(contextMock.iterateNames()).thenReturn(Arrays.asList("x", "y", "z").iterator());
        // WHEN
        Iterator<String> resultIter = sut.iterateNames(contextMock);
        Set<String> result = new HashSet<>();
        resultIter.forEachRemaining(result::add);
        // THEN
        assertEquals(new HashSet<>(Arrays.asList("p", "q", "x", "y", "z")), result, "Result must contain names from the non‑null source and the context");
    }

    /**
     * 7. Config source returns set containing a single null element **
     */
    @Test
    void testSourceSetContainsNullElement() {
        // GIVEN
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        when(cvs.getPropertyNames()).thenReturn(new HashSet<>(Collections.singletonList(null)));
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        setConfigSources(sut, Collections.singletonList(cvs));
        when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
        // WHEN
        Iterator<String> resultIter = sut.iterateNames(contextMock);
        List<String> result = new ArrayList<>();
        resultIter.forEachRemaining(result::add);
        // THEN
        assertEquals(1, result.size(), "Result should contain exactly one element");
        assertNull(result.get(0), "The element must be null");
    }

    /**
     * 8. Context iterator returns a single null element, empty config sources **
     */
    @Test
    void testContextProvidesNullElementOnly() {
        // GIVEN
        // empty internal list
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        when(contextMock.iterateNames()).thenReturn(Collections.<String>singletonList(null).iterator());
        // WHEN
        Iterator<String> resultIter = sut.iterateNames(contextMock);
        List<String> result = new ArrayList<>();
        resultIter.forEachRemaining(result::add);
        // THEN
        assertEquals(1, result.size());
        assertNull(result.get(0), "The iterator should yield a single null value");
    }

    /**
     * 9. Both config source and context provide null (deduped) **
     */
    @Test
    void testBothSourceAndContextProvideNullDeduped() {
        // GIVEN
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        when(cvs.getPropertyNames()).thenReturn(new HashSet<>(Collections.singletonList(null)));
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        setConfigSources(sut, Collections.singletonList(cvs));
        when(contextMock.iterateNames()).thenReturn(Collections.<String>singletonList(null).iterator());
        // WHEN
        Iterator<String> resultIter = sut.iterateNames(contextMock);
        List<String> result = new ArrayList<>();
        resultIter.forEachRemaining(result::add);
        // THEN
        assertEquals(1, result.size(), "HashSet should deduplicate the single null value");
        assertNull(result.get(0));
    }

    /**
     * 10. Context iterator returns null (expect NullPointerException) **
     */
    @Test
    void testContextIterateNamesReturnsNull() {
        // GIVEN
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        // violates contract
        when(contextMock.iterateNames()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> sut.iterateNames(contextMock), "Calling iterateNames when context.iterateNames() returns null should throw NPE");
    }

    /**
     * 11. Config source returns set with null and non‑null, context provides overlapping names incl. null **
     */
    @Test
    void testSourceAndContextMixedNullAndNonNull() {
        // GIVEN
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        Set<String> sourceSet = new HashSet<>(Arrays.asList("alpha", null));
        when(cvs.getPropertyNames()).thenReturn(sourceSet);
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        setConfigSources(sut, Collections.singletonList(cvs));
        when(contextMock.iterateNames()).thenReturn(Arrays.asList("beta", null).iterator());
        // WHEN
        Iterator<String> resultIter = sut.iterateNames(contextMock);
        Set<String> result = new HashSet<>();
        resultIter.forEachRemaining(result::add);
        // THEN
        assertEquals(new HashSet<>(Arrays.asList("alpha", "beta", null)), result, "Result must contain alpha, beta and a single null entry");
    }

    /**
     * 12. Passing a null ConfigSourceInterceptorContext (expect NullPointerException) **
     */
    @Test
    void testNullContextParameter() {
        // GIVEN
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> sut.iterateNames(null), "Calling iterateNames with a null context should throw NPE");
    }

    /**
     * 13. Internal configSources field is null (expect NullPointerException) **
     */
    @Test
    void testInternalConfigSourcesFieldIsNull() throws Exception {
        // GIVEN
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        // Force the private field to null via reflection
        setConfigSources(sut, null);
        when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> sut.iterateNames(contextMock), "Iterating when internal configSources is null should throw NPE");
    }

    /**
     * 14. One element in configSources list is null (expect NullPointerException) **
     */
    @Test
    void testConfigSourcesContainsNullElement() {
        // GIVEN
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        setConfigSources(sut, Collections.singletonList(null));
        when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> sut.iterateNames(contextMock), "Calling getPropertyNames on a null config source should throw NPE");
    }

    /**
     * 15. ConfigValueConfigSource#getPropertyNames throws IllegalStateException **
     */
    @Test
    void testConfigSourceGetPropertyNamesThrows() {
        // GIVEN
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        when(cvs.getPropertyNames()).thenThrow(new IllegalStateException("boom"));
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        setConfigSources(sut, Collections.singletonList(cvs));
        when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sut.iterateNames(contextMock));
        assertEquals("boom", ex.getMessage());
    }

    /**
     * 16. ConfigValueConfigSource#getPropertyNames returns a Set whose iterator throws ConcurrentModificationException **
     */
    @Test
    void testConfigSourcePropertyNamesIteratorThrows() {
        // GIVEN
        Set<String> badSet = new AbstractSet<String>() {

            @Override
            public Iterator<String> iterator() {
                return new Iterator<String>() {

                    @Override
                    public boolean hasNext() {
                        throw new ConcurrentModificationException();
                    }

                    @Override
                    public String next() {
                        return null;
                    }
                };
            }

            @Override
            public int size() {
                return 1;
            }
        };
        ConfigValueConfigSource cvs = mock(ConfigValueConfigSource.class);
        when(cvs.getPropertyNames()).thenReturn(badSet);
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        setConfigSources(sut, Collections.singletonList(cvs));
        when(contextMock.iterateNames()).thenReturn(Collections.emptyIterator());
        // WHEN / THEN
        assertThrows(ConcurrentModificationException.class, () -> sut.iterateNames(contextMock), "Iterating over a malformed Set should propagate the exception");
    }

    /**
     * 17. Context iterator throws IllegalArgumentException during iteration **
     */
    @Test
    void testContextIteratorThrowsDuringIteration() {
        // GIVEN
        Iterator<String> badIter = mock(Iterator.class);
        when(badIter.hasNext()).thenReturn(true);
        when(badIter.next()).thenThrow(new IllegalArgumentException("bad iterator"));
        when(contextMock.iterateNames()).thenReturn(badIter);
        SmallRyeConfigSources sut = createSutWithEmptyWrapper();
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sut.iterateNames(contextMock));
        assertEquals("bad iterator", ex.getMessage());
    }
}