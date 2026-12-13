package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import io.smallrye.config._private.ConfigLogging;

@ExtendWith(MockitoExtension.class)
class LoggingConfigSourceInterceptor_getValue_Test {

    @Mock
    ConfigSourceInterceptorContext context;

    @Mock
    ConfigValue configValue;

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mock interactions before each test.
        reset(context, configValue);
    }

    private MockedStatic<SecretKeys> mockDoLocked(boolean throwsException, ConfigValue firstResult) {
        MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class);
        if (throwsException) {
            secretMock.when(() -> SecretKeys.doLocked(any())).thenThrow(new SecurityException("locked"));
        } else {
            secretMock.when(() -> SecretKeys.doLocked(any())).thenAnswer(invocation -> {
                Supplier<ConfigValue> sup = invocation.getArgument(0);
                // just execute the supplier
                return sup.get();
            });
        }
        return secretMock;
    }

//     private MockedStatic<ConfigLogging> mockLogger(boolean debugEnabled, ConfigLogging.Logger loggerMock) {
//         MockedStatic<ConfigLogging> logMock = mockStatic(ConfigLogging.class);
//         logMock.when(() -> ConfigLogging.log).thenReturn(loggerMock);
//         when(loggerMock.isDebugEnabled()).thenReturn(debugEnabled);
//         return logMock;
//     }

    @Test
    void disabledInterceptorShouldJustProceed() {
        // interceptor disabled → should delegate directly without any logging
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);
        when(context.proceed("my.prop")).thenReturn(configValue);
        when(configValue.getName()).thenReturn("my.prop");
        when(configValue.getLocation()).thenReturn("source");
        when(configValue.getValue()).thenReturn("value");
        ConfigValue result = interceptor.getValue(context, "my.prop");
        assertSame(configValue, result);
        verify(context, times(1)).proceed("my.prop");
        // No interaction with ConfigLogging (static) – we simply ensure that no exception is thrown.
    }

    @Test
    void enabledAndDebugEnabledLogsLookup() {
        // interceptor enabled and debug logging enabled → should log the lookup
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        // Mock the static logger
        try (MockedStatic<ConfigLogging> logMock = mockStatic(ConfigLogging.class);
            MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            // make doLocked just execute the supplier (no exception)
            secretMock.when(() -> SecretKeys.doLocked(any())).thenAnswer(invocation -> {
                Supplier<ConfigValue> sup = invocation.getArgument(0);
                return sup.get();
            });
            // stub logger behaviour
            ConfigLogging logger = mock(ConfigLogging.class);
            logMock.when(() -> ConfigLogging.log).thenReturn(logger);
            when(logger.isDebugEnabled()).thenReturn(true);
            // context returns a normal ConfigValue
            when(context.proceed("my.prop")).thenReturn(configValue);
            when(configValue.getName()).thenReturn("my.prop");
            when(configValue.getLocation()).thenReturn("MySource");
            when(configValue.getValue()).thenReturn("theValue");
            ConfigValue result = interceptor.getValue(context, "my.prop");
            assertSame(configValue, result);
            verify(context, times(1)).proceed("my.prop");
            // verify that the lookup method was called with the original values
            verify(logger, times(1)).lookup("my.prop", "MySource", "theValue");
            // ensure that the secret‑path is not taken
            verify(logger, never()).lookup(eq("my.prop"), eq("secret"), anyString());
        }
    }

    @Test
    void secretKeyIsHandledAndLoggedAsSecret() {
        // interceptor enabled, debug enabled, but the unlocked path throws a SecurityException.
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        try (MockedStatic<ConfigLogging> logMock = mockStatic(ConfigLogging.class);
            MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            // Simulate the unlocked path throwing SecurityException
            secretMock.when(() -> SecretKeys.doLocked(any())).thenThrow(new SecurityException("locked"));
            // Stub logger
            ConfigLogging logger = mock(ConfigLogging.class);
            logMock.when(() -> ConfigLogging.log).thenReturn(logger);
            when(logger.isDebugEnabled()).thenReturn(true);
            // The second call (locked path) returns a ConfigValue representing a secret
            when(context.proceed("secret.key")).thenReturn(configValue);
            when(configValue.getName()).thenReturn("secret.key");
            when(configValue.getLocation()).thenReturn("someSource");
            when(configValue.getValue()).thenReturn("verySecret");
            ConfigValue result = interceptor.getValue(context, "secret.key");
            assertSame(configValue, result);
            // The first call is inside the try‑block and throws, the second call is the locked path
            verify(context, times(2)).proceed("secret.key");
            // The logger must be called with the redacted values
            verify(logger, times(1)).lookup("secret.key", "secret", "secret");
            // No normal lookup should have happened
            verify(logger, never()).lookup(eq("secret.key"), anyString(), anyString());
        }
    }

    @Test
    void notFoundIsLoggedWhenEnabled() {
        // interceptor enabled, debug enabled, value not found → logs notFound
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        try (MockedStatic<ConfigLogging> logMock = mockStatic(ConfigLogging.class);
            MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            // doLocked just runs the supplier
            secretMock.when(() -> SecretKeys.doLocked(any())).thenAnswer(invocation -> {
                Supplier<ConfigValue> sup = invocation.getArgument(0);
                return sup.get();
            });
            ConfigLogging logger = mock(ConfigLogging.class);
            logMock.when(() -> ConfigLogging.log).thenReturn(logger);
            when(logger.isDebugEnabled()).thenReturn(true);
            // context returns null → not found
            when(context.proceed("missing.key")).thenReturn(null);
            ConfigValue result = interceptor.getValue(context, "missing.key");
            assertNull(result);
            verify(context, times(1)).proceed("missing.key");
            verify(logger, times(1)).notFound("missing.key");
        }
    }

    @Test
    void debugLoggingDisabledBehavesLikeDisabledInterceptor() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigLogging logger = mock(ConfigLogging.class);
        try (MockedStatic<ConfigLogging> logMock = mockLogger(false, logger);
            MockedStatic<SecretKeys> secretMock = mockDoLocked(false, null)) {
            when(context.proceed("debug.off")).thenReturn(configValue);
            when(configValue.getName()).thenReturn("debug.off");
            when(configValue.getLocation()).thenReturn("loc");
            when(configValue.getValue()).thenReturn("val");
            ConfigValue result = interceptor.getValue(context, "debug.off");
            assertSame(configValue, result);
            verify(context, times(1)).proceed("debug.off");
            // No logging calls because debug is disabled
            verifyNoInteractions(logger);
        }
    }

    @Test
    void unlockedValueFoundLogsLookup() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigLogging logger = mock(ConfigLogging.class);
        try (MockedStatic<ConfigLogging> logMock = mockLogger(true, logger);
            MockedStatic<SecretKeys> secretMock = mockDoLocked(false, null)) {
            when(context.proceed("c")).thenReturn(configValue);
            when(configValue.getName()).thenReturn("c");
            when(configValue.getLocation()).thenReturn("loc");
            when(configValue.getValue()).thenReturn("val3");
            ConfigValue result = interceptor.getValue(context, "c");
            assertSame(configValue, result);
            verify(context, times(1)).proceed("c");
            verify(logger, times(1)).lookup("c", "loc", "val3");
            verify(logger, never()).notFound(anyString());
        }
    }

    @Test
    void unlockedValueNotFoundLogsNotFound() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigLogging logger = mock(ConfigLogging.class);
        try (MockedStatic<ConfigLogging> logMock = mockLogger(true, logger);
            MockedStatic<SecretKeys> secretMock = mockDoLocked(false, null)) {
            when(context.proceed("missing")).thenReturn(null);
            ConfigValue result = interceptor.getValue(context, "missing");
            assertNull(result);
            verify(context, times(1)).proceed("missing");
            verify(logger, times(1)).notFound("missing");
            verify(logger, never()).lookup(anyString(), anyString(), anyString());
        }
    }

    @Test
    void securityExceptionWithSecretLogsMaskedLookup() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigLogging logger = mock(ConfigLogging.class);
        try (MockedStatic<ConfigLogging> logMock = mockLogger(true, logger);
            MockedStatic<SecretKeys> secretMock = mockDoLocked(true, null)) {
            // first call throws SecurityException, second call returns secret ConfigValue
            when(context.proceed("secret.key")).thenReturn(null).thenReturn(configValue);
            when(configValue.getName()).thenReturn("secret.key");
            when(configValue.getLocation()).thenReturn("someSource");
            when(configValue.getValue()).thenReturn("verySecret");
            ConfigValue result = interceptor.getValue(context, "secret.key");
            assertSame(configValue, result);
            // Two calls: one inside doLocked (which throws) and one after catch
            verify(context, times(2)).proceed("secret.key");
            verify(logger, times(1)).lookup("secret.key", "secret", "secret");
            verify(logger, never()).lookup(eq("secret.key"), anyString(), anyString());
            verify(logger, never()).notFound(anyString());
        }
    }

    @Test
    void securityExceptionWithMissingSecretLogsNotFound() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigLogging logger = mock(ConfigLogging.class);
        try (MockedStatic<ConfigLogging> logMock = mockLogger(true, logger);
            MockedStatic<SecretKeys> secretMock = mockDoLocked(true, null)) {
            // first call throws, second call returns null
            when(context.proceed("missingSecret")).thenReturn(null).thenReturn(null);
            ConfigValue result = interceptor.getValue(context, "missingSecret");
            assertNull(result);
            verify(context, times(2)).proceed("missingSecret");
            verify(logger, times(1)).notFound("missingSecret");
            verify(logger, never()).lookup(anyString(), anyString(), anyString());
        }
    }

    @Test
    void unlockedValuePresentDoesNotConsultSecret() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigLogging logger = mock(ConfigLogging.class);
        try (MockedStatic<ConfigLogging> logMock = mockLogger(true, logger);
            MockedStatic<SecretKeys> secretMock = mockDoLocked(false, null)) {
            when(context.proceed("key1")).thenReturn(configValue);
            when(configValue.getName()).thenReturn("key1");
            when(configValue.getLocation()).thenReturn("loc1");
            when(configValue.getValue()).thenReturn("val1");
            ConfigValue result = interceptor.getValue(context, "key1");
            assertSame(configValue, result);
            verify(context, times(1)).proceed("key1");
            verify(logger, times(1)).lookup("key1", "loc1", "val1");
            verify(logger, never()).notFound(anyString());
            // Secret path would cause a second call – ensure it never happened
            verify(context, never()).proceed("secretKey");
        }
    }

    @Test
    void unlockedMissingWithoutExceptionDoesNotFallBackToSecret() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigLogging logger = mock(ConfigLogging.class);
        try (MockedStatic<ConfigLogging> logMock = mockLogger(true, logger);
            MockedStatic<SecretKeys> secretMock = mockDoLocked(false, null)) {
            when(context.proceed("missingKey")).thenReturn(null);
            ConfigValue result = interceptor.getValue(context, "missingKey");
            assertNull(result);
            verify(context, times(1)).proceed("missingKey");
            verify(logger, times(1)).notFound("missingKey");
            verify(logger, never()).lookup(anyString(), anyString(), anyString());
        }
    }

    @Test
    void unlockedConfigValueWithNullFieldsLogsNulls() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigLogging logger = mock(ConfigLogging.class);
        try (MockedStatic<ConfigLogging> logMock = mockLogger(true, logger);
            MockedStatic<SecretKeys> secretMock = mockDoLocked(false, null)) {
            when(context.proceed("nullFields")).thenReturn(configValue);
            when(configValue.getName()).thenReturn(null);
            when(configValue.getLocation()).thenReturn(null);
            when(configValue.getValue()).thenReturn(null);
            ConfigValue result = interceptor.getValue(context, "nullFields");
            assertSame(configValue, result);
            verify(logger, times(1)).lookup(null, null, null);
            verify(logger, never()).notFound(anyString());
        }
    }

    @Test
    void secretConfigValueWithNullFieldsAfterSecurityException() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigLogging logger = mock(ConfigLogging.class);
        try (MockedStatic<ConfigLogging> logMock = mockLogger(true, logger);
            MockedStatic<SecretKeys> secretMock = mockDoLocked(true, null)) {
            // first call throws, second call returns a ConfigValue with null fields
            when(context.proceed("secretNull")).thenReturn(null).thenReturn(configValue);
            when(configValue.getName()).thenReturn(null);
            when(configValue.getLocation()).thenReturn(null);
            when(configValue.getValue()).thenReturn(null);
            ConfigValue result = interceptor.getValue(context, "secretNull");
            assertSame(configValue, result);
            verify(context, times(2)).proceed("secretNull");
            // name is null, but location/value are masked as "secret"
            verify(logger, times(1)).lookup(null, "secret", "secret");
            verify(logger, never()).notFound(anyString());
        }
    }

    @Test
    void runtimeExceptionFromProceedPropagates() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigLogging logger = mock(ConfigLogging.class);
        try (MockedStatic<ConfigLogging> logMock = mockLogger(true, logger);
            MockedStatic<SecretKeys> secretMock = mockDoLocked(false, null)) {
            when(context.proceed("boom")).thenThrow(new IllegalStateException("boom"));
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> interceptor.getValue(context, "boom"));
            assertEquals("boom", thrown.getMessage());
            // No logging should have happened because the exception escapes the method
            verifyNoInteractions(logger);
        }
    }

    @Test
    void nullContextThrowsNullPointerException() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigLogging logger = mock(ConfigLogging.class);
        try (MockedStatic<ConfigLogging> logMock = mockLogger(true, logger);
            MockedStatic<SecretKeys> secretMock = mockDoLocked(false, null)) {
            assertThrows(NullPointerException.class, () -> interceptor.getValue(null, "someKey"));
        }
    }
}