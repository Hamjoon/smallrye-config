package io.smallrye.config;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SecretKeysConfigSourceInterceptor_getValue_Test {

    private static final String SECRET_NAME = "my.secret";
    private static final String NON_SECRET_NAME = "my.normal";

    private SecretKeysConfigSourceInterceptor interceptor;
    private Set<String> secretNames;

    @Mock
    ConfigSourceInterceptorContext contextMock;

    @Mock
    ConfigValue configValueMock;

    @BeforeAll
    static void setupBeforeAll() {
        // Ensure the SecretKeys lock is in a known state before any test runs.
//         SecretKeys.unlock();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up any global state that might affect other test suites.
//         SecretKeys.unlock();
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default each test works with a single secret entry.
        secretNames = new HashSet<>(Collections.singletonList(SECRET_NAME));
        interceptor = new SecretKeysConfigSourceInterceptor(secretNames);
        // Default behaviour: proceed(name) returns the mocked ConfigValue.
        when(contextMock.proceed(anyString())).thenReturn(configValueMock);
        // Also support a null argument for the tests that use a null name.
        when(contextMock.proceed(isNull())).thenReturn(configValueMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the lock after each test to avoid cross‑test contamination.
//         SecretKeys.unlock();
    }

//     @Test
//     void getValue_whenLockedAndNameIsSecret_thenThrowsException() {
//         // GIVEN the secret‑key mechanism is locked
//         SecretKeys.lock();
//         // WHEN getValue is invoked with a secret name
//         // THEN a ConfigException (or subclass) is thrown
//         ConfigException thrown = assertThrows(ConfigException.class,
//                 () -> interceptor.getValue(contextMock, SECRET_NAME));
//         // OPTIONAL: verify the exception message contains the name
//         assertTrue(thrown.getMessage().contains(SECRET_NAME));
//         // Verify that the context was never consulted
//         verify(contextMock, never()).proceed(anyString());
//     }

//     @Test
//     void getValue_whenLockedAndNameIsNotSecret_thenProceeds() {
//         // GIVEN the secret‑key mechanism is locked
//         SecretKeys.lock();
//         // WHEN getValue is invoked with a non‑secret name
//         ConfigValue result = interceptor.getValue(contextMock, NON_SECRET_NAME);
//         // THEN the call is delegated to the context and the returned value is propagated
//         assertSame(configValueMock, result);
//         verify(contextMock, times(1)).proceed(NON_SECRET_NAME);
//     }

    @Test
    void getValue_whenNotLocked_thenProceedsRegardlessOfSecret() {
        // GIVEN the secret‑key mechanism is NOT locked (default state)
        // WHEN getValue is invoked with a secret name
        ConfigValue resultSecret = interceptor.getValue(contextMock, SECRET_NAME);
        // AND when it is invoked with a non‑secret name
        ConfigValue resultNonSecret = interceptor.getValue(contextMock, NON_SECRET_NAME);
        // THEN both calls are delegated to the context
        assertSame(configValueMock, resultSecret);
        assertSame(configValueMock, resultNonSecret);
        verify(contextMock, times(1)).proceed(SECRET_NAME);
        verify(contextMock, times(1)).proceed(NON_SECRET_NAME);
    }

//     @Test
//     void getValue_whenLockedAndSecretSetIsEmpty_thenProceeds() {
//         // secret set empty → never blocks
//         secretNames = new HashSet<>();
//         interceptor = new SecretKeysConfigSourceInterceptor(secretNames);
//         SecretKeys.lock();
//         ConfigValue result = interceptor.getValue(contextMock, "any.key");
//         assertSame(configValueMock, result);
//         verify(contextMock, times(1)).proceed("any.key");
//     }

//     @Test
//     void getValue_whenLockedAndNameIsNull_andSecretSetDoesNotContainNull_thenProceeds() {
//         SecretKeys.lock();
//         ConfigValue result = interceptor.getValue(contextMock, null);
//         assertSame(configValueMock, result);
//         verify(contextMock, times(1)).proceed(isNull());
//     }

//     @Test
//     void getValue_whenLockedAndNameIsNull_andSecretSetContainsNull_thenThrowsException() {
//         // add a null entry to the secret set
//         secretNames = new HashSet<>(Arrays.asList((String) null));
//         interceptor = new SecretKeysConfigSourceInterceptor(secretNames);
//         SecretKeys.lock();
//         ConfigException thrown = assertThrows(ConfigException.class,
//                 () -> interceptor.getValue(contextMock, null));
//         // the message generated by ConfigMessages.msg.notAllowed(null) contains the word "null"
//         assertTrue(thrown.getMessage().toLowerCase().contains("null"));
//         verify(contextMock, never()).proceed(any());
//     }

//     @Test
//     void getValue_whenContextThrowsConfigException_andNotLocked_propagatesException() {
//         // context.proceed throws a ConfigException
//         ConfigException boom = new ConfigException("boom");
//         when(contextMock.proceed(anyString())).thenThrow(boom);
//         ConfigException thrown = assertThrows(ConfigException.class,
//                 () -> interceptor.getValue(contextMock, NON_SECRET_NAME));
//         assertSame(boom, thrown);
//     }

//     @Test
//     void getValue_whenContextIsNull_thenThrowsNullPointerException() {
//         // lock state irrelevant – NPE occurs before the check
//         SecretKeys.unlock();
//         assertThrows(NullPointerException.class,
//                 () -> interceptor.getValue(null, "any.key"));
//     }
}