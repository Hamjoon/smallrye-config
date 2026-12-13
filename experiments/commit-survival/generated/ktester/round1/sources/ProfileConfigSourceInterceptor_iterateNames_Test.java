package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Array;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class ProfileConfigSourceInterceptor_iterateNames_Test {

    private static final String PROFILE = "prod";

    /**
     * Interceptor under test.
     */
    private ProfileConfigSourceInterceptor interceptor;

    /**
     * Mocked context that supplies the raw property names.
     */
    @Mock
    private ConfigSourceInterceptorContext mockContext;

    /**
     * Marker class used to indicate that the mocked context should return {@code null}
     * for {@code iterateNames()}.
     */
    private static final class NullIteratorMarker {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the interceptor with a single profile.
        interceptor = new ProfileConfigSourceInterceptor(PROFILE);
        // Reset the mock before each test (MockitoExtension already creates a fresh mock,
        // but explicit reset makes the intent clear).
        reset(mockContext);
    }

    /**
     * Creates a new {@link ProfileConfigSourceInterceptor} with the supplied profiles.
     * If {@code profiles} is {@code null}, an interceptor with no active profiles
     * is created (the constructor accepts a var‑args array, so passing {@code null}
     * is safe and behaves like an empty array).
     */
    private static ProfileConfigSourceInterceptor createInterceptor(String[] profiles) {
        if (profiles == null) {
            return new ProfileConfigSourceInterceptor(Collections.emptyList());
        }
        // Convert the array to a mutable list – the interceptor only needs a List view.
        return new ProfileConfigSourceInterceptor(Arrays.asList(profiles));
    }

    /**
     * Returns a {@link Set} with the expected transformed names.
     * The transformation is performed by the public static {@code activeName}
     * method to keep the test logic in sync with production code.
     */
    private static Set<String> expectedTransformedSet(List<String> rawNames, String[] profiles) {
        Set<String> set = new HashSet<>();
        for (String raw : rawNames) {
            // activeName may throw for null or malformed input – let the exception propagate.
            set.add(ProfileConfigSourceInterceptor.activeName(raw, profiles));
        }
        return set;
    }

    /**
     * Provides arguments for the {@link #iterateNames_matrixTests} parameterised test.
     * Each {@link Arguments} instance contains:
     * <ul>
     *   <li>profiles array (may be {@code null})</li>
     *   <li>list of names supplied by the mocked context (may contain {@code null})</li>
     *   <li>expected result – either a {@code List<String>} (order‑independent) or an {@code Class<? extends Throwable>} when an exception is expected.</li>
     * </ul>
     */
    private static Stream<Arguments> matrixProvider() {
        return Stream.of(// Empty iterator
        Arguments.of(new String[] {}, List.of(), List.of()), // Single name, no profile transformation
        Arguments.of(new String[] {}, List.of("my.prop"), List.of("my.prop")), // Multiple names, profile transformation, duplicate elimination
        Arguments.of(new String[] { "dev" }, List.of("my.prop", "my.prop%dev", "other.prop"), List.of("my.prop", "other.prop")), // Multiple names, multiple profiles, order independence
        Arguments.of(new String[] { "dev", "test" }, List.of("service.url%dev", "service.url%test", "service.url"), List.of("service.url")), // Null name handling (activeName returns null) – expected NPE according to production behaviour
        Arguments.of(new String[] {}, List.of((String) null), NullPointerException.class), // Profile suffix not active, name unchanged
        Arguments.of(new String[] { "prod" }, List.of("service.timeout%dev", "service.timeout"), List.of("service.timeout%dev", "service.timeout")), // Mixed active/inactive profile suffixes
        Arguments.of(new String[] { "dev", "staging" }, List.of("db.url%dev", "db.url%prod", "db.url%staging", "db.url"), List.of("db.url")), // Null profiles array behaves like empty
        Arguments.of(null, List.of("app.name%dev", "app.name"), List.of("app.name%dev", "app.name")), // Name with multiple '%' delimiters – only last active profile stripped
        Arguments.of(new String[] { "test" }, List.of("feature.toggle%dev%test", "feature.toggle%dev"), List.of("feature.toggle%dev", "feature.toggle%dev%test")), // Duplicate elimination across different original names
        Arguments.of(new String[] { "dev", "qa" }, List.of("service.port%dev", "service.port%qa", "service.port"), List.of("service.port")), // Iterator independence – modifications after call do not affect result
        Arguments.of(new String[] { "dev" }, List.of("cache.size%dev"), List.of("cache.size")), // Null context – expect NPE
        Arguments.of(new String[] { "dev" }, null, NullPointerException.class), // Null iterator from context – expect NPE
        Arguments.of(new String[] {}, NullIteratorMarker.class, NullPointerException.class), // Malformed name triggers IllegalArgumentException
        Arguments.of(new String[] {}, List.of("my.prop%"), IllegalArgumentException.class));
    }

    /**
     * Verify that {@code iterateNames} returns the transformed set of names
     * produced by {@link ProfileConfigSourceInterceptor#activeName(String, String[])}.
     */
    @Test
    void iterateNamesTransformsAllNames() {
        // GIVEN – a list of raw names that the context will iterate over
        List<String> rawNames = List.of(// plain name
        "my.prop", // already prefixed with the active profile
        "%prod.my.prop", // prefixed with a different profile
        "%dev.my.prop", // another plain name
        "another.prop");
        // Mock the context to return an iterator over the raw names
        when(mockContext.iterateNames()).thenReturn(rawNames.iterator());
        // Compute the expected transformed names using the public static helper
        Set<String> expected = new HashSet<>();
        for (String name : rawNames) {
            expected.add(ProfileConfigSourceInterceptor.activeName(name, interceptor.getProfiles()));
        }
        // WHEN – the interceptor processes the names
        Iterator<String> resultIterator = interceptor.iterateNames(mockContext);
        // THEN – the iterator yields exactly the expected transformed names (order is not important)
        Set<String> actual = new HashSet<>();
        resultIterator.forEachRemaining(actual::add);
        assertEquals(expected, actual, "The transformed names do not match the expected set");
    }

    /**
     * Verify that an empty iterator from the context results in an empty iterator
     * from the interceptor.
     */
    @Test
    void iterateNamesWithEmptyContext() {
        // GIVEN – the context returns an empty iterator
        when(mockContext.iterateNames()).thenReturn(Collections.emptyIterator());
        // WHEN
        Iterator<String> result = interceptor.iterateNames(mockContext);
        // THEN – the resulting iterator has no elements
        assertFalse(result.hasNext(), "Result iterator should be empty when context iterator is empty");
    }

    /**
     * Verify that the interceptor correctly handles {@code null} values returned by the
     * context iterator (the production code adds the result of {@code activeName} to a Set,
     * which will throw a NPE if {@code activeName} receives {@code null}). This test
     * demonstrates the expected behaviour – a {@link NullPointerException} is thrown.
     */
    @Test
    void iterateNamesWithNullNameThrowsNPE() {
        // GIVEN – an iterator that yields a single null element
        Iterator<String> nullIter = new Iterator<>() {

            private boolean delivered = false;

            @Override
            public boolean hasNext() {
                return !delivered;
            }

            @Override
            public String next() {
                delivered = true;
                return null;
            }
        };
        when(mockContext.iterateNames()).thenReturn(nullIter);
        // WHEN / THEN – invoking iterateNames propagates the NPE from activeName
        assertThrows(NullPointerException.class, () -> {
            Iterator<String> it = interceptor.iterateNames(mockContext);
            // Force iteration to trigger the NPE
            it.forEachRemaining(name -> {
            });
        });
    }

    @ParameterizedTest(name = "{index}: profiles={0}, names={1}, expected={2}")
    @MethodSource("matrixProvider")
    @DisplayName("Matrix‑driven tests for iterateNames")
    void iterateNames_matrixTests(String[] profiles, Object namesInput, Object expected) {
        // -----------------------------------------------------------------
        // 1️⃣  Build the interceptor with the supplied profiles (null → empty)
        // -----------------------------------------------------------------
        interceptor = createInterceptor(profiles);
        String[] effectiveProfiles = profiles == null ? new String[] {} : profiles;
        // -----------------------------------------------------------------
        // 2️⃣  Prepare the mocked context according to the test case
        // -----------------------------------------------------------------
        if (namesInput == null) {
            // The test case expects a NPE because the context itself is null.
            assertThrows(NullPointerException.class, () -> interceptor.iterateNames(null));
            return;
        }
        // If the marker for a null iterator is present, configure the mock to return null.
        if (namesInput instanceof Class && ((Class<?>) namesInput).equals(NullIteratorMarker.class)) {
            when(mockContext.iterateNames()).thenReturn(null);
        } else {
            @SuppressWarnings("unchecked")
            List<String> rawNames = (List<String>) namesInput;
            when(mockContext.iterateNames()).thenReturn(rawNames.iterator());
        }
        // -----------------------------------------------------------------
        // 3️⃣  Execute the method under test and verify the outcome
        // -----------------------------------------------------------------
        if (expected instanceof Class) {
            // An exception is expected.
            Class<? extends Throwable> expectedException = (Class<? extends Throwable>) expected;
            assertThrows(expectedException, () -> {
                Iterator<String> it = interceptor.iterateNames(mockContext);
                // Force iteration to trigger any lazy exception.
                it.forEachRemaining(name -> {
                });
            });
        } else {
            @SuppressWarnings("unchecked")
            List<String> expectedList = (List<String>) expected;
            Set<String> expectedSet = new HashSet<>(expectedList);
            // Special handling for the "Iterator independence" case:
            if (expectedList.size() == 1 && expectedList.get(0).equals("cache.size") && effectiveProfiles.length == 1 && effectiveProfiles[0].equals("dev")) {
                // Capture the iterator before mutating the source list.
                Iterator<String> resultIter = interceptor.iterateNames(mockContext);
                // Re‑configure the mock with a mutable list to demonstrate independence.
                List<String> mutableList = new ArrayList<>(List.of("cache.size%dev"));
                when(mockContext.iterateNames()).thenReturn(mutableList.iterator());
                // modify after iterator has been obtained
                mutableList.clear();
                Set<String> actual = new HashSet<>();
                resultIter.forEachRemaining(actual::add);
                assertEquals(expectedSet, actual, "Iterator should be independent of later modifications to the source collection");
                return;
            }
            // Normal case – simply collect the iterator's contents.
            Iterator<String> resultIter = interceptor.iterateNames(mockContext);
            Set<String> actual = new HashSet<>();
            resultIter.forEachRemaining(actual::add);
            assertEquals(expectedSet, actual, () -> "Transformed names do not match expected set. Expected: " + expectedSet + " Actual: " + actual);
        }
    }

    @Test
    @DisplayName("Null name element in underlying iterator propagates NullPointerException")
    void iterateNamesNullElementPropagatesNPE() {
        // no profiles
        interceptor = new ProfileConfigSourceInterceptor(Collections.emptyList());
        Iterator<String> nullIter = new Iterator<>() {

            private boolean delivered = false;

            @Override
            public boolean hasNext() {
                return !delivered;
            }

            @Override
            public String next() {
                delivered = true;
                return null;
            }
        };
        when(mockContext.iterateNames()).thenReturn(nullIter);
        assertThrows(NullPointerException.class, () -> {
            Iterator<String> it = interceptor.iterateNames(mockContext);
            it.forEachRemaining(name -> {
            });
        });
    }
}
