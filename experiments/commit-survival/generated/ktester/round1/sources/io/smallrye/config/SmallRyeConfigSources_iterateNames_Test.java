package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigSources_iterateNames_Test {

    // system under test
    private SmallRyeConfigSources sut;

    @Mock
    ConfigSourceInterceptorContext // not used by the method but required for signature
    mockContext;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create the SUT with an empty list (the constructor will initialise the private field)
        sut = new SmallRyeConfigSources(Collections.emptyList());
        // The private field "configSources" will be replaced in each test with the
        // specific mocks required for that scenario.
    }

    /**
     * Utility to replace the private {@code configSources} field via reflection.
     */
    private void injectConfigSources(List<ConfigValueConfigSource> sources) throws Exception {
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(sut, sources);
    }

    /**
     * Utility to collect all elements from an {@link Iterator} into a {@link Set}.
     */
    private static Set<String> iteratorToSet(Iterator<String> iterator) {
        Set<String> set = new HashSet<>();
        iterator.forEachRemaining(set::add);
        return set;
    }

    static Stream<Arguments> nullOrEmptyPropertyNamesProvider() {
        return Stream.of(Arguments.of("Property names are null", null), Arguments.of("Property names are empty set", Collections.emptySet()));
    }

    @Test
    void iterateNames_returnsUnionOfAllNonNullPropertyNames() throws Exception {
        // ----- given ---------------------------------------------------------
        // Mock three ConfigValueConfigSource instances
        ConfigValueConfigSource source1 = mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource source2 = mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource source3 = mock(ConfigValueConfigSource.class);
        // Define their behaviours
        when(source1.getPropertyNames()).thenReturn(Set.of("alpha", "beta"));
        when(source2.getPropertyNames()).thenReturn(Set.of("beta", "gamma"));
        // should be ignored
        when(source3.getPropertyNames()).thenReturn(null);
        // Inject the mocks into the private field of the SUT
        List<ConfigValueConfigSource> injectedList = List.of(source1, source2, source3);
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(sut, injectedList);
        // ----- when ----------------------------------------------------------
        Iterator<String> iterator = sut.iterateNames(mockContext);
        // ----- then ----------------------------------------------------------
        Set<String> actualNames = new HashSet<>();
        iterator.forEachRemaining(actualNames::add);
        Set<String> expectedNames = Set.of("alpha", "beta", "gamma");
        assertEquals(expectedNames, actualNames, "The iterator should contain the union of all non‑null property names");
    }

    @Test
    void iterateNames_withNoConfigSources_returnsEmptyIterator() throws Exception {
        // ----- given ---------------------------------------------------------
        // Ensure the private list is empty
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(sut, Collections.emptyList());
        // ----- when ----------------------------------------------------------
        Iterator<String> iterator = sut.iterateNames(mockContext);
        // ----- then ----------------------------------------------------------
        assertFalse(iterator.hasNext(), "Iterator should be empty when there are no config sources");
    }

    @ParameterizedTest
    @MethodSource("nullOrEmptyPropertyNamesProvider")
    void iterateNames_nullOrEmptyPropertyNames_returnsEmptyIterator(String description, Set<String> returnedSet) throws Exception {
        ConfigValueConfigSource source = mock(ConfigValueConfigSource.class);
        when(source.getPropertyNames()).thenReturn(returnedSet);
        injectConfigSources(List.of(source));
        Iterator<String> iterator = sut.iterateNames(mockContext);
        assertFalse(iterator.hasNext(), description);
    }

    @Test
    void iterateNames_singleSourceWithNonEmptyNames() throws Exception {
        ConfigValueConfigSource source = mock(ConfigValueConfigSource.class);
        when(source.getPropertyNames()).thenReturn(Set.of("app.name", "app.version"));
        injectConfigSources(List.of(source));
        Set<String> result = iteratorToSet(sut.iterateNames(mockContext));
        assertEquals(Set.of("app.name", "app.version"), result);
    }

    @Test
    void iterateNames_multipleSourcesWithOverlappingNames() throws Exception {
        ConfigValueConfigSource src1 = mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource src2 = mock(ConfigValueConfigSource.class);
        when(src1.getPropertyNames()).thenReturn(Set.of("db.url", "db.user"));
        when(src2.getPropertyNames()).thenReturn(Set.of("db.user", "service.timeout"));
        injectConfigSources(List.of(src1, src2));
        Set<String> result = iteratorToSet(sut.iterateNames(mockContext));
        assertEquals(Set.of("db.url", "db.user", "service.timeout"), result);
    }

    @Test
    void iterateNames_mixedNullEmptyAndValidSets() throws Exception {
        ConfigValueConfigSource src1 = mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource src2 = mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource src3 = mock(ConfigValueConfigSource.class);
        when(src1.getPropertyNames()).thenReturn(null);
        when(src2.getPropertyNames()).thenReturn(Collections.emptySet());
        when(src3.getPropertyNames()).thenReturn(Set.of("feature.enabled"));
        injectConfigSources(List.of(src1, src2, src3));
        Set<String> result = iteratorToSet(sut.iterateNames(mockContext));
        assertEquals(Set.of("feature.enabled"), result);
    }

    @Test
    void iterateNames_multipleSourcesWithDistinctNames() throws Exception {
        ConfigValueConfigSource s1 = mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource s2 = mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource s3 = mock(ConfigValueConfigSource.class);
        when(s1.getPropertyNames()).thenReturn(Set.of("alpha", "beta"));
        when(s2.getPropertyNames()).thenReturn(Set.of("gamma"));
        when(s3.getPropertyNames()).thenReturn(Set.of("delta"));
        injectConfigSources(List.of(s1, s2, s3));
        Set<String> result = iteratorToSet(sut.iterateNames(mockContext));
        assertEquals(Set.of("alpha", "beta", "gamma", "delta"), result);
    }

    @Test
    void iterateNames_allSourcesShareSameName() throws Exception {
        ConfigValueConfigSource a = mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource b = mock(ConfigValueConfigSource.class);
        ConfigValueConfigSource c = mock(ConfigValueConfigSource.class);
        when(a.getPropertyNames()).thenReturn(Set.of("shared"));
        when(b.getPropertyNames()).thenReturn(Set.of("shared"));
        when(c.getPropertyNames()).thenReturn(Set.of("shared"));
        injectConfigSources(List.of(a, b, c));
        Set<String> result = iteratorToSet(sut.iterateNames(mockContext));
        assertEquals(Set.of("shared"), result);
    }

    @Test
    void iterateNames_setContainsNullElement() throws Exception {
        ConfigValueConfigSource source = mock(ConfigValueConfigSource.class);
        // Using a mutable set to allow a null entry.
        Set<String> setWithNull = new HashSet<>(Arrays.asList(null, "valid.property"));
        when(source.getPropertyNames()).thenReturn(setWithNull);
        injectConfigSources(List.of(source));
        Set<String> result = iteratorToSet(sut.iterateNames(mockContext));
        assertTrue(result.contains(null), "Result should contain null element");
        assertTrue(result.contains("valid.property"));
        assertEquals(2, result.size());
    }

    @Test
    void iterateNames_largeNumberOfSourcesWithUniqueNames() throws Exception {
        List<ConfigValueConfigSource> sources = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            ConfigValueConfigSource src = mock(ConfigValueConfigSource.class);
            when(src.getPropertyNames()).thenReturn(Set.of("p" + i));
            sources.add(src);
        }
        injectConfigSources(sources);
        Set<String> result = iteratorToSet(sut.iterateNames(mockContext));
        Set<String> expected = new HashSet<>();
        for (int i = 0; i < 10; i++) expected.add("p" + i);
        assertEquals(expected, result);
    }

    @Test
    void iterateNames_configSourcesListIsNull_throwsNullPointerException() throws Exception {
        // Replace the list with null via reflection.
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(sut, null);
        assertThrows(NullPointerException.class, () -> sut.iterateNames(mockContext), "When configSources list is null a NullPointerException should be thrown");
    }

    @Test
    void iterateNames_configSourcesContainsNullElement_throwsNullPointerException() throws Exception {
        ConfigValueConfigSource valid = mock(ConfigValueConfigSource.class);
        when(valid.getPropertyNames()).thenReturn(Set.of("ok"));
        // List contains a null entry.
        injectConfigSources(Arrays.asList(valid, null));
        assertThrows(NullPointerException.class, () -> sut.iterateNames(mockContext), "Null element in configSources should cause NullPointerException");
    }

    @Test
    void iterateNames_propertyNamesThrowsRuntimeException_propagates() throws Exception {
        ConfigValueConfigSource bad = mock(ConfigValueConfigSource.class);
        when(bad.getPropertyNames()).thenThrow(new IllegalStateException("boom"));
        injectConfigSources(List.of(bad));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sut.iterateNames(mockContext));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void iterateNames_propertyNamesSetThrowsOnIteration_propagates() throws Exception {
        ConfigValueConfigSource source = mock(ConfigValueConfigSource.class);
        // Custom Set whose iterator() throws.
        Set<String> nastySet = new AbstractSet<>() {

            @Override
            public Iterator<String> iterator() {
                throw new RuntimeException("Iterator failure");
            }

            @Override
            public int size() {
                return 1;
            }
        };
        when(source.getPropertyNames()).thenReturn(nastySet);
        injectConfigSources(List.of(source));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sut.iterateNames(mockContext));
        assertEquals("Iterator failure", ex.getMessage());
    }
}