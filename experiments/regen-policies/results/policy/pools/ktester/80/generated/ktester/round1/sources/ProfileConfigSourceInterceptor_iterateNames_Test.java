package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;

@ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_iterateNames_Test {

    /**
     * Interceptor under test.
     */
    private ProfileConfigSourceInterceptor interceptor;

    /**
     * Mocked context supplied to {@code iterateNames}.
     */
    @Mock
    private ConfigSourceInterceptorContext mockContext;

    /**
     * Data holder for the parameterised test.
     */
    private static class IterateNamesCase {

        final String description;

        // names supplied by the mocked context
        final List<String> rawNames;

        // profiles passed to the interceptor (null allowed)
        final List<String> profiles;

        // expected result set (null if exception expected)
        final Set<String> expected;

        // expected exception type (null if none)
        final Class<? extends Throwable> exception;

        IterateNamesCase(String description, List<String> rawNames, List<String> profiles, Set<String> expected, Class<? extends Throwable> exception) {
            this.description = description;
            this.rawNames = rawNames;
            this.profiles = profiles;
            this.expected = expected;
            this.exception = exception;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the interceptor with a single profile ("prof").
        // The constructor will reverse the list internally – for a single element
        // the order is unchanged.
        interceptor = new ProfileConfigSourceInterceptor("prof");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        Mockito.reset(mockContext);
    }

    /**
     * Creates a new interceptor with the given profile list (may be null).
     */
    private ProfileConfigSourceInterceptor createInterceptor(List<String> profiles) {
        ProfileConfigSourceInterceptor ic = new ProfileConfigSourceInterceptor(profiles == null ? Collections.emptyList() : profiles);
        // If a {@code null} list is required, set it via reflection.
        if (profiles == null) {
            try {
                Field f = ProfileConfigSourceInterceptor.class.getDeclaredField("profiles");
                f.setAccessible(true);
                f.set(ic, null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        return ic;
    }

    /**
     * Wraps a raw {@code List<String>} into an {@code Iterator<String>}.
     */
    private static Iterator<String> iteratorOf(String... elements) {
        return Arrays.asList(elements).iterator();
    }

    /**
     * Returns an iterator that yields a mixture of types (String then Integer).
     */
    private static Iterator<?> mixedIterator() {
        List<Object> list = new ArrayList<>();
        // valid String element
        list.add("valid.name");
        // non‑String element
        list.add(123);
        // Cast to raw Iterator then to Iterator<String> – unsafe but intentional for the test.
        return (Iterator<String>) (Iterator<?>) list.iterator();
    }

    /**
     * Returns an iterator that contains a {@code null} element among valid names.
     */
    private static Iterator<String> iteratorWithNull() {
        List<String> list = new ArrayList<>();
        list.add("db.user");
        list.add(null);
        list.add("db.password");
        return list.iterator();
    }

    /**
     * Supplies all test cases from the JSON specification (except the special ones).
     */
    private static Stream<Arguments> iterateNamesProvider() {
        return Stream.of(// Empty source
        Arguments.of(new IterateNamesCase("IterateNames - Empty source", Collections.emptyList(), Collections.emptyList(), Collections.emptySet(), null)), // No profiles (identity mapping)
        Arguments.of(new IterateNamesCase("IterateNames - No profiles (identity mapping)", Arrays.asList("foo", "bar"), Collections.emptyList(), new HashSet<>(Arrays.asList("foo", "bar")), null)), // Single profile transformation
        Arguments.of(new IterateNamesCase("IterateNames - Single profile transformation", Arrays.asList("my.prop", "my.prop%dev"), Collections.singletonList("dev"), Collections.singleton("my.prop%dev"), null)), // Multiple profiles with precedence
        Arguments.of(new IterateNamesCase("IterateNames - Multiple profiles with precedence", Arrays.asList("service.timeout", "service.timeout%prod", "service.timeout%dev"), Arrays.asList("dev", "prod"), new HashSet<>(Arrays.asList("service.timeout%dev", "service.timeout%prod")), null)), // Duplicate resolution via Set
        Arguments.of(new IterateNamesCase("IterateNames - Duplicate resolution via Set", Arrays.asList("db.url", "db.url"), Collections.emptyList(), Collections.singleton("db.url"), null)), // Duplicate profiles list
        Arguments.of(new IterateNamesCase("IterateNames - Duplicate profiles list", Collections.singletonList("service.port"), Arrays.asList("dev", "dev"), Collections.singleton("service.port%dev"), null)), // Name already profile‑qualified but profile not active
        Arguments.of(new IterateNamesCase("IterateNames - Name already profile‑qualified but profile not active", Collections.singletonList("cache.size%prod"), Collections.singletonList("dev"), Collections.singleton("cache.size%prod"), null)), // Name with multiple '%' delimiters
        Arguments.of(new IterateNamesCase("IterateNames - Name with multiple '%' delimiters", Collections.singletonList("feature.toggle%dev%extra"), Collections.singletonList("dev"), Collections.singleton("feature.toggle%dev%extra"), null)), // Empty profiles with already profile‑qualified names
        Arguments.of(new IterateNamesCase("IterateNames - Empty profiles with already profile‑qualified names", Arrays.asList("logging.level%test", "logging.format"), Collections.emptyList(), new HashSet<>(Arrays.asList("logging.level%test", "logging.format")), null)));
    }

    /**
     * Verifies that {@code iterateNames} returns the transformed names for a
     * non‑empty iterator supplied by the context.
     */
    @Test
    void shouldTransformAllNamesFromContext() {
        // GIVEN
        List<String> rawNames = Arrays.asList("my.prop", "%other.my.prop", "another.prop");
        // The context iterator will return the raw names in the given order.
        when(mockContext.iterateNames()).thenReturn(rawNames.iterator());
        // WHEN
        Iterator<String> resultIterator = interceptor.iterateNames(mockContext);
        Set<String> actual = new HashSet<>();
        resultIterator.forEachRemaining(actual::add);
        // THEN
        // Expected set is built by applying the static activeName method to each raw name.
        List<String> profiles = interceptor.getProfiles();
        Set<String> expected = new HashSet<>();
        for (String name : rawNames) {
            expected.add(ProfileConfigSourceInterceptor.activeName(name, profiles));
        }
        assertEquals(expected, actual, "The transformed names returned by iterateNames are not as expected");
    }

    /**
     * Verifies that an empty iterator from the context yields an empty result.
     */
    @Test
    void shouldReturnEmptyWhenContextHasNoNames() {
        // GIVEN
        when(mockContext.iterateNames()).thenReturn(Arrays.<String>asList().iterator());
        // WHEN
        Iterator<String> resultIterator = interceptor.iterateNames(mockContext);
        assertNotNull(resultIterator, "Result iterator must never be null");
        // THEN
        assertFalse(resultIterator.hasNext(), "Result iterator should be empty when context provides no names");
    }

    /**
     * Checks that the order of profiles supplied to the interceptor is respected
     * (the constructor reverses the list). The static {@code activeName} method
     * uses the profile list order, therefore we validate that the reversed order
     * is indeed applied.
     */
    @Test
    void shouldRespectReversedProfileOrder() {
        // GIVEN a multi‑profile interceptor
        List<String> originalProfiles = Arrays.asList("first", "second");
        ProfileConfigSourceInterceptor multiProfileInterceptor = new ProfileConfigSourceInterceptor(originalProfiles);
        // The constructor reverses the list, so the effective order is ["second", "first"]
        List<String> effectiveProfiles = multiProfileInterceptor.getProfiles();
        assertEquals(Arrays.asList("second", "first"), effectiveProfiles, "Constructor must reverse the profile list");
        // Mock a single property name
        when(mockContext.iterateNames()).thenReturn(Arrays.asList("my.prop").iterator());
        // WHEN
        Iterator<String> iterator = multiProfileInterceptor.iterateNames(mockContext);
        Set<String> result = new HashSet<>();
        iterator.forEachRemaining(result::add);
        // THEN
        // Build expected result using the reversed profile order
        Set<String> expected = new HashSet<>();
        expected.add(ProfileConfigSourceInterceptor.activeName("my.prop", effectiveProfiles));
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("iterateNamesProvider")
    void parameterisedIterateNamesTests(IterateNamesCase tc) {
        // Arrange
        ProfileConfigSourceInterceptor ic = createInterceptor(tc.profiles);
        when(mockContext.iterateNames()).thenReturn(tc.rawNames.iterator());
        // Act & Assert
        if (tc.exception != null) {
            assertThrows(tc.exception, () -> ic.iterateNames(mockContext), "Expected exception for case: " + tc.description);
        } else {
            Iterator<String> it = ic.iterateNames(mockContext);
            Set<String> actual = new HashSet<>();
            it.forEachRemaining(actual::add);
            assertEquals(tc.expected, actual, "Result set does not match for case: " + tc.description);
        }
    }

    @Test
    void shouldThrowNPEWhenProfilesListIsNull() {
        // Interceptor with a null internal profiles list (set via reflection)
        ProfileConfigSourceInterceptor ic = createInterceptor(null);
        when(mockContext.iterateNames()).thenReturn(iteratorOf("any.name"));
        assertThrows(NullPointerException.class, () -> ic.iterateNames(mockContext), "Calling iterateNames with a null profiles list should throw NPE");
    }

    @Test
    void shouldThrowNPEWhenProfilesContainNullElement() {
        // Profiles list contains a null entry
        ProfileConfigSourceInterceptor ic = createInterceptor(Arrays.asList("prod", null));
        when(mockContext.iterateNames()).thenReturn(iteratorOf("app.name"));
        assertThrows(NullPointerException.class, () -> ic.iterateNames(mockContext), "Null element inside profiles list should cause NPE");
    }

    @Test
    void shouldThrowNPEWhenContextIsNull() {
        assertThrows(NullPointerException.class, () -> interceptor.iterateNames(null), "Passing a null context must raise NPE");
    }

    @Test
    void shouldThrowNPEWhenContextIteratorIsNull() {
        when(mockContext.iterateNames()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> interceptor.iterateNames(mockContext), "Null iterator returned by context should cause NPE");
    }

//     @Test
//     void shouldThrowClassCastExceptionWhenIteratorYieldsNonString() {
//         when(mockContext.iterateNames()).thenReturn(mixedIterator());
//         assertThrows(ClassCastException.class, () -> interceptor.iterateNames(mockContext), "Non‑String element in iterator must cause ClassCastException");
//     }

    @Test
    void shouldThrowNPEWhenIteratorContainsNullName() {
        when(mockContext.iterateNames()).thenReturn(iteratorWithNull());
        assertThrows(NullPointerException.class, () -> interceptor.iterateNames(mockContext), "Null property name from iterator must cause NPE");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForEmptyProfileSuffix() {
        ProfileConfigSourceInterceptor ic = createInterceptor(Collections.singletonList("dev"));
        when(mockContext.iterateNames()).thenReturn(iteratorOf("my.prop%"));
        assertThrows(IllegalArgumentException.class, () -> ic.iterateNames(mockContext), "Empty profile suffix should trigger IllegalArgumentException");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForWhitespaceProfileSuffix() {
        ProfileConfigSourceInterceptor ic = createInterceptor(Collections.singletonList("dev"));
        when(mockContext.iterateNames()).thenReturn(iteratorOf("my.prop% "));
        assertThrows(IllegalArgumentException.class, () -> ic.iterateNames(mockContext), "Whitespace‑only profile suffix should trigger IllegalArgumentException");
    }

    @Test
    void shouldThrowIllegalArgumentExceptionForIllegalCharactersInProfileSuffix() {
        ProfileConfigSourceInterceptor ic = createInterceptor(Collections.singletonList("prod"));
        when(mockContext.iterateNames()).thenReturn(iteratorOf("service.timeout%prod!"));
        assertThrows(IllegalArgumentException.class, () -> ic.iterateNames(mockContext), "Illegal characters in profile suffix should trigger IllegalArgumentException");
    }
}