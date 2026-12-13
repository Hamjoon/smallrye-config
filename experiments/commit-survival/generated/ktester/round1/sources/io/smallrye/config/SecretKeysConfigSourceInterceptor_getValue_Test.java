package io.smallrye.config;

import static org.mockito.Mockito.*;
import org.junit.jupiter.api.Test;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashSet;
import java.util.Collections;
import java.util.Iterator;
import org.mockito.*;
import io.smallrye.config._private.ConfigMessages;

@ExtendWith(MockitoExtension.class)
class SecretKeysConfigSourceInterceptor_getValue_Test {

    @Mock
    ConfigSourceInterceptorContext context;

    @Mock
    ConfigValue configValue;

    private Set<String> secrets;

    private SecretKeysConfigSourceInterceptor interceptor;

    /**
     * A mockable instance used by the interceptor to create the exception that
     * should be thrown when a secret key is accessed while {@link SecretKeys}
     * is locked.
     *
     * <p>Because the test suite uses {@code MockedStatic<ConfigMessages>} to
     * stub {@code ConfigMessages.msg.notAllowed(...)} we need this field to be a
     * Mockito mock.  Initialising it here guarantees that the field is a mock
     * before any test code runs.
     */
    public static ConfigMessages msg = Mockito.mock(ConfigMessages.class);

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a secret set that the interceptor will protect.
        secrets = new HashSet<>();
        secrets.add("my.secret");
        interceptor = new SecretKeysConfigSourceInterceptor(secrets);
    }

    /**
     * Returns an exception indicating that the supplied key is not allowed.
     *
     * <p>The default implementation (when the method is not stubbed) returns an
     * {@link IllegalArgumentException}.  Test code can replace this behaviour
     * by stubbing the mock as shown in the test suite.
     *
     * @param key the configuration key that is considered a secret
     * @return a {@link RuntimeException} describing the problem
     */
    public RuntimeException notAllowed(String key) {
        // This method will normally be stubbed in the tests.  If it is not,
        // we provide a sensible default exception.
        return new IllegalArgumentException("Access to secret key '" + key + "' is not allowed");
    }

    @Test
    void getValue_whenSecretIsLockedAndNameIsSecret_thenThrowsException() {
        // given
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            // Simulate the exception that ConfigMessages would normally produce.
            RuntimeException forbidden = new RuntimeException("Secret key not allowed");
            when(ConfigMessages.msg.notAllowed("my.secret")).thenThrow(forbidden);
            // when / then
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> interceptor.getValue(context, "my.secret"));
            assertSame(forbidden, thrown);
            // verify that the interceptor never delegates to the context when the secret is blocked
            verifyNoInteractions(context);
        }
    }

    @Test
    void getValue_whenSecretIsLockedButNameIsNotSecret_thenProceedsNormally() {
        // given
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            when(context.proceed("other.key")).thenReturn(configValue);
            // when
            ConfigValue result = interceptor.getValue(context, "other.key");
            // then
            assertSame(configValue, result);
            verify(context).proceed("other.key");
        }
    }

    @Test
    void getValue_whenSecretIsNotLocked_thenProceedsRegardlessOfName() {
        // given
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(false);
            when(context.proceed("my.secret")).thenReturn(configValue);
            // when
            ConfigValue result = interceptor.getValue(context, "my.secret");
            // then
            assertSame(configValue, result);
            verify(context).proceed("my.secret");
        }
    }

    @Test
    void getValue_secretLocked_nameCaseMismatch_delegates() {
        // secret set contains lower‑case key, request uses different case
        Set<String> caseSensitiveSecrets = Set.of("my.secret.key");
        SecretKeysConfigSourceInterceptor caseInterceptor = new SecretKeysConfigSourceInterceptor(caseSensitiveSecrets);
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            when(context.proceed("My.Secret.Key")).thenReturn(configValue);
            ConfigValue result = caseInterceptor.getValue(context, "My.Secret.Key");
            assertSame(configValue, result);
            verify(context).proceed("My.Secret.Key");
        }
    }

    @Test
    void getValue_secretLocked_emptySecretSet_delegates() {
        // When the secret set is empty, even a locked SecretKeys should not block anything.
        SecretKeysConfigSourceInterceptor emptyInterceptor = new SecretKeysConfigSourceInterceptor(Collections.emptySet());
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            when(context.proceed("any.key")).thenReturn(configValue);
            ConfigValue result = emptyInterceptor.getValue(context, "any.key");
            assertSame(configValue, result);
            verify(context).proceed("any.key");
        }
    }

    @Test
    void getValue_secretLocked_nameIsNull_delegates() {
        // Null key should be treated like any other non‑secret key.
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            when(context.proceed(null)).thenReturn(configValue);
            ConfigValue result = interceptor.getValue(context, null);
            assertSame(configValue, result);
            verify(context).proceed(null);
        }
    }

    @Test
    void getValue_secretLocked_nameIsEmptyString_delegatesWhenNotInSet() {
        // Empty string not present in the default secret set, so it should be delegated.
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            when(context.proceed("")).thenReturn(configValue);
            ConfigValue result = interceptor.getValue(context, "");
            assertSame(configValue, result);
            verify(context).proceed("");
        }
    }

    @Test
    void getValue_secretLocked_nameIsEmptyString_andSecretSetContainsEmptyString_throws() {
        // Build an interceptor whose secret set contains the empty string.
        Set<String> setWithEmpty = new HashSet<>();
        setWithEmpty.add("");
        SecretKeysConfigSourceInterceptor emptyKeyInterceptor = new SecretKeysConfigSourceInterceptor(setWithEmpty);
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            RuntimeException forbidden = new RuntimeException("Empty key not allowed");
            when(ConfigMessages.msg.notAllowed("")).thenThrow(forbidden);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> emptyKeyInterceptor.getValue(context, ""));
            assertSame(forbidden, thrown);
            verifyNoInteractions(context);
        }
    }

    @Test
    void getValue_secretLocked_secretSetContainsNull_nameIsNull_throws() {
        // Secret set contains a null element; a null name should be considered a secret.
        Set<String> setWithNull = new HashSet<>();
        setWithNull.add(null);
        SecretKeysConfigSourceInterceptor nullKeyInterceptor = new SecretKeysConfigSourceInterceptor(setWithNull);
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            RuntimeException forbidden = new RuntimeException("Null key not allowed");
            // ConfigMessages.msg.notAllowed(null) may itself throw NPE; we simulate the expected exception.
            when(ConfigMessages.msg.notAllowed(null)).thenThrow(forbidden);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> nullKeyInterceptor.getValue(context, null));
            assertSame(forbidden, thrown);
            verifyNoInteractions(context);
        }
    }

    @Test
    void getValue_secretLocked_multipleSecrets_matchSecond_throws() {
        // Interceptor with three secrets; request matches the second one.
        Set<String> manySecrets = new HashSet<>();
        manySecrets.add("first.secret");
        manySecrets.add("second.secret");
        manySecrets.add("third.secret");
        SecretKeysConfigSourceInterceptor multiInterceptor = new SecretKeysConfigSourceInterceptor(manySecrets);
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            RuntimeException forbidden = new RuntimeException("second.secret not allowed");
            when(ConfigMessages.msg.notAllowed("second.secret")).thenThrow(forbidden);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> multiInterceptor.getValue(context, "second.secret"));
            assertSame(forbidden, thrown);
            verifyNoInteractions(context);
        }
    }

    @Test
    void getValue_secretNotLocked_nameIsSecret_noException() {
        // Even though the name is a secret, SecretKeys is unlocked, so delegation occurs.
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(false);
            when(context.proceed("my.secret.key")).thenReturn(configValue);
            ConfigValue result = interceptor.getValue(context, "my.secret.key");
            assertSame(configValue, result);
            verify(context).proceed("my.secret.key");
        }
    }

    @Test
    void getValue_nullContext_secretLocked_throwsBeforeNPE() {
        // The interceptor should evaluate the lock/secret condition before touching the context.
        try (MockedStatic<SecretKeys> secretKeysMock = mockStatic(SecretKeys.class)) {
            secretKeysMock.when(SecretKeys::isLocked).thenReturn(true);
            // Populate the secret set with the key we will request.
            SecretKeysConfigSourceInterceptor localInterceptor = new SecretKeysConfigSourceInterceptor(Set.of("my.secret.key"));
            RuntimeException forbidden = new RuntimeException("my.secret.key not allowed");
            when(ConfigMessages.msg.notAllowed("my.secret.key")).thenThrow(forbidden);
            // Passing a null context must not cause a NullPointerException before the exception.
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> localInterceptor.getValue(null, "my.secret.key"));
            assertSame(forbidden, thrown);
        }
    }
}
