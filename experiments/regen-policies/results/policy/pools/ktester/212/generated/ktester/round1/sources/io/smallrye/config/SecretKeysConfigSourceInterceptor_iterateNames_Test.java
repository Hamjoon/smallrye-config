package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SecretKeysConfigSourceInterceptor_iterateNames_Test {

    @Mock
    ConfigSourceInterceptorContext context;

    /**
     * Convert an {@link Iterator} to a {@link List} for easy assertions.
     */
    private static List<String> toList(Iterator<String> it) {
        List<String> list = new ArrayList<>();
        if (it != null) {
            it.forEachRemaining(list::add);
        }
        return list;
    }

    /**
     * Build a {@link SecretKeysConfigSourceInterceptor} with the given secret set.
     */
    private static SecretKeysConfigSourceInterceptor interceptorWith(Set<String> secrets) {
        return new SecretKeysConfigSourceInterceptor(secrets);
    }

    /**
     * Data for the “Condition True – Secrets filtered” group.
     */
    private static Stream<Arguments> conditionTrueSecretsFiltered() {
        return Stream.of(Arguments.of(Set.of("db.password", "api.key"), true, List.of("db.password", "db.url", "api.key", "service.timeout"), Set.of("db.url", "service.timeout")));
    }

    /**
     * Data for the “Condition True – No matching secrets” group.
     */
    private static Stream<Arguments> conditionTrueNoMatchingSecrets() {
        return Stream.of(Arguments.of(Set.of("secret.token"), true, List.of("app.name", "app.version"), Set.of("app.name", "app.version")));
    }

    /**
     * Data for the “Condition False – Empty secret set” group.
     */
    private static Stream<Arguments> conditionFalseEmptySecretSet() {
        return Stream.of(Arguments.of(Collections.emptySet(), true, List.of("host", "port"), Set.of("host", "port")));
    }

    /**
     * Data for the “Condition False – SecretKeys not locked” group.
     */
    private static Stream<Arguments> conditionFalseNotLocked() {
        return Stream.of(Arguments.of(Set.of("db.password"), false, List.of("db.password", "db.url"), Set.of("db.password", "db.url")));
    }

    /**
     * Data for the “Condition False – Empty secrets & unlocked” group.
     */
    private static Stream<Arguments> conditionFalseEmptySecretsAndUnlocked() {
        return Stream.of(Arguments.of(Collections.emptySet(), false, List.of("service.host", "service.port"), Set.of("service.host", "service.port")));
    }

    /**
     * Data for the “Condition True – All names secret” group.
     */
    private static Stream<Arguments> conditionTrueAllNamesSecret() {
        return Stream.of(Arguments.of(Set.of("db.password", "api.key"), true, List.of("db.password", "api.key"), Collections.emptySet()));
    }

    /**
     * Data for the “Condition True – Empty context iterator” group.
     */
    private static Stream<Arguments> conditionTrueEmptyContextIterator() {
        return Stream.of(Arguments.of(Set.of("token"), true, Collections.emptyList(), Collections.emptySet()));
    }

    /**
     * Data for the “Condition True – Duplicate names handling” group.
     */
    private static Stream<Arguments> conditionTrueDuplicateNames() {
        return Stream.of(Arguments.of(Set.of("api.key"), true, List.of("api.key", "api.key", "service.timeout", "service.timeout", "db.url"), Set.of("service.timeout", "db.url")));
    }

    /**
     * Data for the “Condition True – Empty string secret” group.
     */
    private static Stream<Arguments> conditionTrueEmptyStringSecret() {
        return Stream.of(Arguments.of(Set.of(""), true, List.of("", "app.name", "app.version"), Set.of("app.name", "app.version")));
    }

    @Test
    void iterateNames_filtersOutSecretKeysWhenLocked() {
        // given
        Set<String> secretKeys = new HashSet<>(Arrays.asList("secret1", "secret2"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);
        List<String> allNames = Arrays.asList("secret1", "public1", "secret2", "public2");
        when(context.iterateNames()).thenReturn(allNames.iterator());
        // mock static SecretKeys.isLocked() to return true
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true);
            // when
            Iterator<String> resultIterator = interceptor.iterateNames(context);
            List<String> result = new ArrayList<>();
            resultIterator.forEachRemaining(result::add);
            // then
            assertEquals(2, result.size(), "Only non‑secret names should be returned");
            assertTrue(result.containsAll(Arrays.asList("public1", "public2")), "Result should contain the public names");
            assertFalse(result.contains("secret1"));
            assertFalse(result.contains("secret2"));
        }
    }

    @Test
    void iterateNames_returnsOriginalWhenNotLocked() {
        // given
        Set<String> secretKeys = new HashSet<>(Collections.singletonList("secret1"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);
        List<String> allNames = Arrays.asList("secret1", "public");
        when(context.iterateNames()).thenReturn(allNames.iterator());
        // mock static SecretKeys.isLocked() to return false
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(false);
            // when
            Iterator<String> resultIterator = interceptor.iterateNames(context);
            List<String> result = new ArrayList<>();
            resultIterator.forEachRemaining(result::add);
            // then
            assertEquals(allNames, result, "When not locked, the original iterator should be returned unchanged");
        }
    }

    @ParameterizedTest(name = "{index} => secrets={0}, locked={1}, context={2}, expected={3}")
    @MethodSource("conditionTrueSecretsFiltered")
    void conditionTrue_SecretsFiltered(Set<String> secrets, boolean locked, List<String> contextNames, Set<String> expected) {
        SecretKeysConfigSourceInterceptor interceptor = interceptorWith(secrets);
        when(context.iterateNames()).thenReturn(contextNames.iterator());
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(locked);
            Iterator<String> resultIt = interceptor.iterateNames(context);
            Set<String> result = new HashSet<>(toList(resultIt));
            assertEquals(expected, result, "Filtered names should match expected set");
        }
    }

    @ParameterizedTest
    @MethodSource("conditionTrueNoMatchingSecrets")
    void conditionTrue_NoMatchingSecrets(Set<String> secrets, boolean locked, List<String> contextNames, Set<String> expected) {
        SecretKeysConfigSourceInterceptor interceptor = interceptorWith(secrets);
        when(context.iterateNames()).thenReturn(contextNames.iterator());
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(locked);
            Iterator<String> resultIt = interceptor.iterateNames(context);
            Set<String> result = new HashSet<>(toList(resultIt));
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest
    @MethodSource("conditionFalseEmptySecretSet")
    void conditionFalse_EmptySecretSet(Set<String> secrets, boolean locked, List<String> contextNames, Set<String> expected) {
        SecretKeysConfigSourceInterceptor interceptor = interceptorWith(secrets);
        when(context.iterateNames()).thenReturn(contextNames.iterator());
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(locked);
            Iterator<String> resultIt = interceptor.iterateNames(context);
            Set<String> result = new HashSet<>(toList(resultIt));
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest
    @MethodSource("conditionFalseNotLocked")
    void conditionFalse_NotLocked(Set<String> secrets, boolean locked, List<String> contextNames, Set<String> expected) {
        SecretKeysConfigSourceInterceptor interceptor = interceptorWith(secrets);
        when(context.iterateNames()).thenReturn(contextNames.iterator());
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(locked);
            Iterator<String> resultIt = interceptor.iterateNames(context);
            Set<String> result = new HashSet<>(toList(resultIt));
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest
    @MethodSource("conditionFalseEmptySecretsAndUnlocked")
    void conditionFalse_EmptySecretsAndUnlocked(Set<String> secrets, boolean locked, List<String> contextNames, Set<String> expected) {
        SecretKeysConfigSourceInterceptor interceptor = interceptorWith(secrets);
        when(context.iterateNames()).thenReturn(contextNames.iterator());
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(locked);
            Iterator<String> resultIt = interceptor.iterateNames(context);
            Set<String> result = new HashSet<>(toList(resultIt));
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest
    @MethodSource("conditionTrueAllNamesSecret")
    void conditionTrue_AllNamesSecret(Set<String> secrets, boolean locked, List<String> contextNames, Set<String> expected) {
        SecretKeysConfigSourceInterceptor interceptor = interceptorWith(secrets);
        when(context.iterateNames()).thenReturn(contextNames.iterator());
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(locked);
            Iterator<String> resultIt = interceptor.iterateNames(context);
            Set<String> result = new HashSet<>(toList(resultIt));
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest
    @MethodSource("conditionTrueEmptyContextIterator")
    void conditionTrue_EmptyContextIterator(Set<String> secrets, boolean locked, List<String> contextNames, Set<String> expected) {
        SecretKeysConfigSourceInterceptor interceptor = interceptorWith(secrets);
        when(context.iterateNames()).thenReturn(contextNames.iterator());
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(locked);
            Iterator<String> resultIt = interceptor.iterateNames(context);
            Set<String> result = new HashSet<>(toList(resultIt));
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest
    @MethodSource("conditionTrueDuplicateNames")
    void conditionTrue_DuplicateNamesHandling(Set<String> secrets, boolean locked, List<String> contextNames, Set<String> expected) {
        SecretKeysConfigSourceInterceptor interceptor = interceptorWith(secrets);
        when(context.iterateNames()).thenReturn(contextNames.iterator());
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(locked);
            Iterator<String> resultIt = interceptor.iterateNames(context);
            Set<String> result = new HashSet<>(toList(resultIt));
            assertEquals(expected, result);
        }
    }

    @ParameterizedTest
    @MethodSource("conditionTrueEmptyStringSecret")
    void conditionTrue_EmptyStringSecret(Set<String> secrets, boolean locked, List<String> contextNames, Set<String> expected) {
        SecretKeysConfigSourceInterceptor interceptor = interceptorWith(secrets);
        when(context.iterateNames()).thenReturn(contextNames.iterator());
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(locked);
            Iterator<String> resultIt = interceptor.iterateNames(context);
            Set<String> result = new HashSet<>(toList(resultIt));
            assertEquals(expected, result);
        }
    }

    @Test
    void exception_NullContext() {
        Set<String> secrets = Set.of("db.password");
        SecretKeysConfigSourceInterceptor interceptor = interceptorWith(secrets);
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true);
            assertThrows(NullPointerException.class, () -> interceptor.iterateNames(null), "Calling iterateNames with a null context should throw NPE");
        }
    }

    @Test
    void exception_NullSecretsSet() {
        // Pass a null Set to the constructor – this mimics the internal field being null.
        SecretKeysConfigSourceInterceptor interceptor = interceptorWith(null);
        when(context.iterateNames()).thenReturn(List.of("some.name").iterator());
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true);
            assertThrows(NullPointerException.class, () -> interceptor.iterateNames(context), "If the interceptor's secrets field is null, a NPE should be thrown");
        }
    }

    @Test
    void exception_NullIteratorFromContext() {
        Set<String> secrets = Set.of("api.key");
        SecretKeysConfigSourceInterceptor interceptor = interceptorWith(secrets);
        // simulate null iterator
        when(context.iterateNames()).thenReturn(null);
        try (MockedStatic<SecretKeys> mocked = mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true);
            assertThrows(NullPointerException.class, () -> interceptor.iterateNames(context), "A null iterator from the context should cause NPE when accessed");
        }
    }
}