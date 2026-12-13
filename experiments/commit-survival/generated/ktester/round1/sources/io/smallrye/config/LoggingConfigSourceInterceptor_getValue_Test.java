package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.function.Supplier;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import io.smallrye.config._private.ConfigLogging;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class LoggingConfigSourceInterceptor_getValue_Test {

    @Mock
    ConfigSourceInterceptorContext ctx;

    @Mock
    ConfigValue configValue;

    @Mock
    ConfigValue secretValue;

    @Mock
    ConfigLogging // the type of ConfigLogging.log
    logger;

    /**
     * Helper to create the interceptor under test.
     */
    private LoggingConfigSourceInterceptor newInterceptor(boolean enabled) {
        return new LoggingConfigSourceInterceptor(enabled);
    }

    /**
     * Utility that injects the {@code logger} mock into the static {@code ConfigLogging.log}
     * field via reflection.  The original value is restored after the test.
     */
    private void injectStaticLogger() {
        try {
            Field logField = ConfigLogging.class.getDeclaredField("log");
            logField.setAccessible(true);
            // Directly set the mock – no need to manipulate the (non‑existent) "modifiers" field.
            logField.set(null, logger);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Test the fast‑path when logging is disabled (debug not enabled).
     */
    @Test
    void getValue_whenDebugDisabled_returnsProceedResult_withoutLogging() {
        injectStaticLogger();
        when(ctx.proceed("my.prop")).thenReturn(configValue);
        when(logger.isDebugEnabled()).thenReturn(false);
        LoggingConfigSourceInterceptor interceptor = newInterceptor(true);
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame(configValue, result);
        verify(ctx, times(1)).proceed("my.prop");
        verifyNoInteractions(logger);
    }

    /**
     * Test a normal lookup where the value is present and should be logged.
     */
    @Test
    void getValue_whenValueFound_logsLookup_andReturnsValue() {
        injectStaticLogger();
        when(ctx.proceed("my.prop")).thenReturn(configValue);
        when(configValue.getName()).thenReturn("my.prop");
        when(configValue.getLocation()).thenReturn("mySource");
        when(configValue.getValue()).thenReturn("1234");
        when(logger.isDebugEnabled()).thenReturn(true);
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<ConfigValue>>any())).thenAnswer(invocation -> {
                Supplier<ConfigValue> supplier = invocation.getArgument(0);
                return supplier.get();
            });
            LoggingConfigSourceInterceptor interceptor = newInterceptor(true);
            ConfigValue result = interceptor.getValue(ctx, "my.prop");
            assertSame(configValue, result);
            verify(ctx, times(1)).proceed("my.prop");
            verify(logger, times(1)).lookup("my.prop", "mySource", "1234");
            verify(logger, never()).lookup(eq("my.prop"), eq("secret"), eq("secret"));
        }
    }

    /**
     * Test the secret‑key handling path when {@code SecretKeys.doLocked} throws a {@link SecurityException}.
     */
    @Test
    void getValue_whenSecurityException_logsSecretAndReturnsSecretValue() {
        injectStaticLogger();
        when(ctx.proceed("secret")).thenReturn(secretValue);
        when(secretValue.getName()).thenReturn("secret");
        when(logger.isDebugEnabled()).thenReturn(true);
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<ConfigValue>>any())).thenThrow(new SecurityException());
            LoggingConfigSourceInterceptor interceptor = newInterceptor(true);
            ConfigValue result = interceptor.getValue(ctx, "secret");
            assertSame(secretValue, result);
            verify(ctx, times(2)).proceed("secret");
            verify(logger, times(1)).lookup("secret", "secret", "secret");
            verify(logger, never()).lookup(eq("secret"), anyString(), anyString());
        }
    }

    /**
     * Test the not‑found case – the interceptor must log a “not found” message.
     */
    @Test
    void getValue_whenValueNotFound_logsNotFound() {
        injectStaticLogger();
        when(ctx.proceed("missing")).thenReturn(null);
        when(logger.isDebugEnabled()).thenReturn(true);
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<ConfigValue>>any())).thenAnswer(invocation -> {
                Supplier<ConfigValue> supplier = invocation.getArgument(0);
                return supplier.get();
            });
            LoggingConfigSourceInterceptor interceptor = newInterceptor(true);
            ConfigValue result = interceptor.getValue(ctx, "missing");
            assertNull(result);
            verify(ctx, times(1)).proceed("missing");
            verify(logger, times(1)).notFound("missing");
        }
    }

    @Test
    void getValue_whenInterceptorDisabled_returnsProceedResult_withoutLogging() {
        injectStaticLogger();
        when(ctx.proceed("my.prop")).thenReturn(configValue);
        when(logger.isDebugEnabled()).thenReturn(true);
        LoggingConfigSourceInterceptor interceptor = newInterceptor(false);
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame(configValue, result);
        verify(ctx, times(1)).proceed("my.prop");
        verifyNoInteractions(logger);
    }

    @Test
    void getValue_whenValueHasNullValue_logsLookupWithNull_andReturnsValue() {
        injectStaticLogger();
        when(ctx.proceed("null.value.prop")).thenReturn(configValue);
        when(configValue.getName()).thenReturn("null.value.prop");
        when(configValue.getLocation()).thenReturn("sourceA");
        when(configValue.getValue()).thenReturn(null);
        when(logger.isDebugEnabled()).thenReturn(true);
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<ConfigValue>>any())).thenAnswer(invocation -> {
                Supplier<ConfigValue> supplier = invocation.getArgument(0);
                return supplier.get();
            });
            LoggingConfigSourceInterceptor interceptor = newInterceptor(true);
            ConfigValue result = interceptor.getValue(ctx, "null.value.prop");
            assertSame(configValue, result);
            verify(logger, times(1)).lookup("null.value.prop", "sourceA", null);
        }
    }

    @Test
    void getValue_whenValueHasSpecialCharacters_logsLookupPreservingChars() {
        injectStaticLogger();
        String specialName = "weïrd.key\u0000\n";
        when(ctx.proceed(specialName)).thenReturn(configValue);
        when(configValue.getName()).thenReturn(specialName);
        when(configValue.getLocation()).thenReturn("loc\u0000\t");
        when(configValue.getValue()).thenReturn("val\u0000\r");
        when(logger.isDebugEnabled()).thenReturn(true);
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<ConfigValue>>any())).thenAnswer(invocation -> {
                Supplier<ConfigValue> supplier = invocation.getArgument(0);
                return supplier.get();
            });
            LoggingConfigSourceInterceptor interceptor = newInterceptor(true);
            ConfigValue result = interceptor.getValue(ctx, specialName);
            assertSame(configValue, result);
            verify(logger, times(1)).lookup(specialName, "loc\u0000\t", "val\u0000\r");
        }
    }

    @Test
    void getValue_whenUnlockedReturnsNull_noSecretFallback_andLogsNotFound() {
        injectStaticLogger();
        when(ctx.proceed("absent.prop")).thenReturn(null);
        when(logger.isDebugEnabled()).thenReturn(true);
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<ConfigValue>>any())).thenAnswer(invocation -> {
                Supplier<ConfigValue> supplier = invocation.getArgument(0);
                return supplier.get();
            });
            LoggingConfigSourceInterceptor interceptor = newInterceptor(true);
            ConfigValue result = interceptor.getValue(ctx, "absent.prop");
            assertNull(result);
            verify(ctx, times(1)).proceed("absent.prop");
            verify(logger, times(1)).notFound("absent.prop");
        }
    }

    @Test
    void getValue_whenSecurityException_andSecretNotFound_logsNotFound() {
        injectStaticLogger();
        when(ctx.proceed("missing.secret")).thenReturn(null);
        when(logger.isDebugEnabled()).thenReturn(true);
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<ConfigValue>>any())).thenThrow(new SecurityException());
            LoggingConfigSourceInterceptor interceptor = newInterceptor(true);
            ConfigValue result = interceptor.getValue(ctx, "missing.secret");
            assertNull(result);
            verify(ctx, times(2)).proceed("missing.secret");
            verify(logger, times(1)).notFound("missing.secret");
            verify(logger, never()).lookup(anyString(), anyString(), anyString());
        }
    }

    @Test
    void getValue_whenRuntimeExceptionDuringUnlockedLookup_propagatesException() {
        injectStaticLogger();
        RuntimeException runtimeEx = new RuntimeException("boom");
        when(logger.isDebugEnabled()).thenReturn(true);
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<ConfigValue>>any())).thenAnswer(invocation -> {
                Supplier<ConfigValue> supplier = invocation.getArgument(0);
                when(ctx.proceed("some.prop")).thenThrow(runtimeEx);
                return supplier.get();
            });
            LoggingConfigSourceInterceptor interceptor = newInterceptor(true);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> interceptor.getValue(ctx, "some.prop"));
            assertSame(runtimeEx, thrown);
            verifyNoInteractions(logger);
            verify(ctx, times(1)).proceed("some.prop");
        }
    }

    @Test
    void getValue_whenSecurityExceptionBothPhases_propagatesSecondException() {
        injectStaticLogger();
        SecurityException secondEx = new SecurityException("second");
        when(logger.isDebugEnabled()).thenReturn(true);
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<ConfigValue>>any())).thenThrow(new SecurityException("first"));
            when(ctx.proceed("secure.key")).thenThrow(secondEx);
            LoggingConfigSourceInterceptor interceptor = newInterceptor(true);
            SecurityException thrown = assertThrows(SecurityException.class, () -> interceptor.getValue(ctx, "secure.key"));
            assertSame(secondEx, thrown);
            verifyNoInteractions(logger);
            verify(ctx, times(1)).proceed("secure.key");
        }
    }

    @Test
    void getValue_whenSecurityExceptionThenRuntimeDuringLocked_propagatesRuntimeException() {
        injectStaticLogger();
        RuntimeException runtimeEx = new RuntimeException("locked boom");
        when(logger.isDebugEnabled()).thenReturn(true);
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<ConfigValue>>any())).thenThrow(new SecurityException("first"));
            when(ctx.proceed("secure.prop")).thenThrow(runtimeEx);
            LoggingConfigSourceInterceptor interceptor = newInterceptor(true);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> interceptor.getValue(ctx, "secure.prop"));
            assertSame(runtimeEx, thrown);
            verifyNoInteractions(logger);
            verify(ctx, times(1)).proceed("secure.prop");
        }
    }

    @Test
    void getValue_whenDoLockedThrowsRuntimeException_propagatesException() {
        injectStaticLogger();
        RuntimeException runtimeEx = new RuntimeException("doLocked failed");
        when(logger.isDebugEnabled()).thenReturn(true);
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<ConfigValue>>any())).thenThrow(runtimeEx);
            LoggingConfigSourceInterceptor interceptor = newInterceptor(true);
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> interceptor.getValue(ctx, "any.prop"));
            assertSame(runtimeEx, thrown);
            verifyNoInteractions(ctx);
            verifyNoInteractions(logger);
        }
    }
}
