package io.smallrye.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
// <-- added import
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class SecretKeysConfigSourceInterceptor_iterateNames_Test {

    private SecretKeysConfigSourceInterceptor interceptor;

    private Set<String> secretNames;

    @Mock
    ConfigSourceInterceptorContext context;

    @BeforeEach
    void setupBeforeEach() {
        // Define a set of secret property names that the interceptor should hide when locked
        secretNames = new HashSet<>(Arrays.asList("secret.key1", "secret.key2"));
        interceptor = new SecretKeysConfigSourceInterceptor(secretNames);
    }

    /* -------------------------------------------------------------
     *  Helper methods
     * ------------------------------------------------------------- */
    private static Iterator<String> iteratorOf(String... values) {
        return Arrays.asList(values).iterator();
    }

    private static Iterator<String> iteratorFromList(List<String> list) {
        return list.iterator();
    }

    private static Stream<Arguments> lockedFilteringScenarios() {
        return Stream.of(Arguments.of("Empty iterator when locked", Collections.emptyList(), Set.of("db.password", "api.key"), Collections.emptyList()), Arguments.of("All names passed through when none are secret", Arrays.asList("app.name", "app.version"), Set.of("db.password", "api.key"), Arrays.asList("app.name", "app.version")), Arguments.of("Mixed secret / non‑secret filtering", Arrays.asList("db.password", "app.name", "api.key", "service.url"), Set.of("db.password", "api.key"), Arrays.asList("app.name", "service.url")), Arguments.of("All names filtered out (all secret)", Arrays.asList("db.password", "api.key"), Set.of("db.password", "api.key"), Collections.emptyList()));
    }

    @Test
    void iterateNames_whenLocked_filtersOutSecretKeys() {
        // GIVEN – SecretKeys.isLocked() returns true and the context supplies a mixture of secret and non‑secret names
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            List<String> suppliedNames = Arrays.asList("app.name", "secret.key1", "db.url", "secret.key2");
            when(context.iterateNames()).thenReturn(suppliedNames.iterator());
            // WHEN
            Iterator<String> resultIterator = interceptor.iterateNames(context);
            // THEN – only non‑secret names are present
            List<String> result = new ArrayList<>();
            resultIterator.forEachRemaining(result::add);
            assertEquals(Arrays.asList("app.name", "db.url"), result, "When locked, iterator should exclude secret keys");
        }
    }

    @Test
    void iterateNames_whenUnlocked_returnsOriginalIterator() {
        // GIVEN – SecretKeys.isLocked() returns false; the interceptor must delegate unchanged
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(false);
            List<String> suppliedNames = Arrays.asList("foo", "bar", "baz");
            when(context.iterateNames()).thenReturn(suppliedNames.iterator());
            // WHEN
            Iterator<String> resultIterator = interceptor.iterateNames(context);
            // THEN – iterator is exactly the one supplied by the context
            List<String> result = new ArrayList<>();
            resultIterator.forEachRemaining(result::add);
            assertEquals(suppliedNames, result, "When unlocked, iterator should be identical to the context's iterator");
        }
    }

    /* -------------------------------------------------------------
     *  Locked – basic filtering scenarios (parameterised)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("lockedFilteringScenarios")
    void iterateNames_locked_filtering(String description, List<String> supplied, Set<String> secrets, List<String> expected) {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            interceptor = new SecretKeysConfigSourceInterceptor(secrets);
            when(context.iterateNames()).thenReturn(iteratorFromList(supplied));
            Iterator<String> resultIter = interceptor.iterateNames(context);
            List<String> result = new ArrayList<>();
            resultIter.forEachRemaining(result::add);
            assertEquals(expected, result, description);
        }
    }

    /* -------------------------------------------------------------
     *  Unlocked – pass‑through behaviour (including iterator identity)
     * ------------------------------------------------------------- */
    @Test
    void iterateNames_unlocked_returnsOriginalIterator_identityPreserved() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(false);
            Iterator<String> original = iteratorOf("db.password", "app.name");
            when(context.iterateNames()).thenReturn(original);
            Iterator<String> result = interceptor.iterateNames(context);
            assertSame(original, result, "When unlocked the same iterator instance must be returned");
        }
    }

    @Test
    void iterateNames_unlocked_emptyIterator_identityPreserved() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(false);
            Iterator<String> empty = Collections.emptyIterator();
            when(context.iterateNames()).thenReturn(empty);
            Iterator<String> result = interceptor.iterateNames(context);
            assertSame(empty, result, "Empty iterator should be the same instance when unlocked");
        }
    }

    /* -------------------------------------------------------------
     *  Locked – empty secret set (no filtering should happen)
     * ------------------------------------------------------------- */
    @Test
    void iterateNames_locked_emptySecretSet_noFiltering() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            interceptor = new SecretKeysConfigSourceInterceptor(Collections.emptySet());
            List<String> supplied = Arrays.asList("service.host", "service.port");
            when(context.iterateNames()).thenReturn(iteratorFromList(supplied));
            Iterator<String> resultIter = interceptor.iterateNames(context);
            List<String> result = new ArrayList<>();
            resultIter.forEachRemaining(result::add);
            assertEquals(supplied, result, "With empty secret set, all names must be returned unchanged");
        }
    }

    @Test
    void iterateNames_locked_emptySecretSet_emptyUnderlying() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            interceptor = new SecretKeysConfigSourceInterceptor(Collections.emptySet());
            when(context.iterateNames()).thenReturn(Collections.emptyIterator());
            Iterator<String> resultIter = interceptor.iterateNames(context);
            assertFalse(resultIter.hasNext(), "Result should be empty when underlying iterator is empty");
        }
    }

    /* -------------------------------------------------------------
     *  Locked – duplicate handling
     * ------------------------------------------------------------- */
    @Test
    void iterateNames_locked_duplicateSecretNamesAllFilteredOut() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            interceptor = new SecretKeysConfigSourceInterceptor(Set.of("db.password"));
            List<String> supplied = Arrays.asList("db.password", "db.password", "app.name", "db.password");
            when(context.iterateNames()).thenReturn(iteratorFromList(supplied));
            Iterator<String> resultIter = interceptor.iterateNames(context);
            List<String> result = new ArrayList<>();
            resultIter.forEachRemaining(result::add);
            assertEquals(List.of("app.name"), result, "All occurrences of secret names must be removed");
        }
    }

    @Test
    void iterateNames_locked_duplicateNonSecretNamesPreserved() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            interceptor = new SecretKeysConfigSourceInterceptor(Set.of("db.password"));
            List<String> supplied = Arrays.asList("app.name", "app.name", "service.url");
            when(context.iterateNames()).thenReturn(iteratorFromList(supplied));
            Iterator<String> resultIter = interceptor.iterateNames(context);
            List<String> result = new ArrayList<>();
            resultIter.forEachRemaining(result::add);
            assertEquals(supplied, result, "Non‑secret duplicates must be retained");
        }
    }

    /* -------------------------------------------------------------
     *  Locked – iterator instance identity
     * ------------------------------------------------------------- */
    @Test
    void iterateNames_locked_returnsNewIteratorEvenIfNoFiltering() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            // secret set does not match any supplied names
            interceptor = new SecretKeysConfigSourceInterceptor(Set.of("nonexistent.secret"));
            Iterator<String> original = iteratorOf("app.name", "db.password");
            when(context.iterateNames()).thenReturn(original);
            Iterator<String> result = interceptor.iterateNames(context);
            assertNotSame(original, result, "When locked a fresh iterator must be created");
        }
    }

    @Test
    void iterateNames_locked_returnsNewEmptyIteratorWhenUnderlyingEmpty() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            interceptor = new SecretKeysConfigSourceInterceptor(Set.of("any.secret"));
            Iterator<String> original = Collections.emptyIterator();
            when(context.iterateNames()).thenReturn(original);
            Iterator<String> result = interceptor.iterateNames(context);
            assertNotSame(original, result, "Even for empty underlying iterator a new iterator should be returned");
        }
    }

    /* -------------------------------------------------------------
     *  Null handling
     * ------------------------------------------------------------- */
    @Test
    void iterateNames_locked_nullUnderlyingIterator_throwsNPE() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            when(context.iterateNames()).thenReturn(null);
            assertThrows(NullPointerException.class, () -> interceptor.iterateNames(context), "Null iterator from context should cause NPE");
        }
    }

    @Test
    void iterateNames_nullContext_throwsNPE() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            assertThrows(NullPointerException.class, () -> interceptor.iterateNames(null), "Passing null context must result in NPE");
        }
    }

    @Test
    void iterateNames_locked_nullSecretsSet_throwsNPE() throws Exception {
        // Construct interceptor with a non‑null set then inject null via reflection
        interceptor = new SecretKeysConfigSourceInterceptor(Set.of("dummy"));
        java.lang.reflect.Field f = SecretKeysConfigSourceInterceptor.class.getDeclaredField("secrets");
        f.setAccessible(true);
        f.set(interceptor, null);
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            when(context.iterateNames()).thenReturn(iteratorOf("app.name"));
            assertThrows(NullPointerException.class, () -> interceptor.iterateNames(context), "Null secret set should cause NPE when locked");
        }
    }

    /* -------------------------------------------------------------
     *  Underlying iterator exception propagation
     * ------------------------------------------------------------- */
    @Test
    void iterateNames_locked_underlyingIteratorThrowsIllegalStateException() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            Iterator<String> badIter = mock(Iterator.class);
            when(badIter.hasNext()).thenThrow(new IllegalStateException("bad state"));
            when(context.iterateNames()).thenReturn(badIter);
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> interceptor.iterateNames(context));
            assertEquals("bad state", ex.getMessage());
        }
    }

    @Test
    void iterateNames_locked_underlyingIteratorThrowsConcurrentModificationException() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            Iterator<String> badIter = mock(Iterator.class);
            when(badIter.hasNext()).thenReturn(true);
            when(badIter.next()).thenThrow(new ConcurrentModificationException("CM"));
            when(context.iterateNames()).thenReturn(badIter);
            ConcurrentModificationException ex = assertThrows(ConcurrentModificationException.class, () -> interceptor.iterateNames(context));
            assertEquals("CM", ex.getMessage());
        }
    }

    /* -------------------------------------------------------------
     *  SecretKeys.isLocked() throws RuntimeException
     * ------------------------------------------------------------- */
    @Test
    void iterateNames_locked_isLockedThrowsRuntimeException_propagates() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenThrow(new SecurityException("locked check failed"));
            when(context.iterateNames()).thenReturn(iteratorOf("app.name"));
            SecurityException ex = assertThrows(SecurityException.class, () -> interceptor.iterateNames(context));
            assertEquals("locked check failed", ex.getMessage());
        }
    }

    /* -------------------------------------------------------------
     *  Large secret set performance hint (functional correctness)
     * ------------------------------------------------------------- */
    @Test
    void iterateNames_locked_largeSecretSet_filtersCorrectly() {
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            // generate 1000 keys: key0 … key999
            List<String> allKeys = new ArrayList<>();
            for (int i = 0; i < 1000; i++) {
                allKeys.add("key" + i);
            }
            // secret set contains first 500 keys
            Set<String> secretSet = new HashSet<>();
            for (int i = 0; i < 500; i++) {
                secretSet.add("key" + i);
            }
            interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
            when(context.iterateNames()).thenReturn(iteratorFromList(allKeys));
            Iterator<String> resultIter = interceptor.iterateNames(context);
            List<String> result = new ArrayList<>();
            resultIter.forEachRemaining(result::add);
            // expected: keys 500‑999
            List<String> expected = new ArrayList<>();
            for (int i = 500; i < 1000; i++) {
                expected.add("key" + i);
            }
            assertEquals(expected, result, "Large secret set must filter out matching keys correctly");
        }
    }
}
