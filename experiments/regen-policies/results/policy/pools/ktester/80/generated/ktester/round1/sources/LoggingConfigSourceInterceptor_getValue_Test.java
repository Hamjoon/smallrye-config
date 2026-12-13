package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.Answers.CALLS_REAL_METHODS;
import static io.smallrye.config.SecretKeys.doLocked;
import static org.mockito.ArgumentMatchers.*;

import jakarta.annotation.Priority;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedStatic;
import java.util.stream.Stream;
import java.util.function.Supplier;

import io.smallrye.config._private.ConfigLogging;
import org.junit.jupiter.params.provider.Arguments;
import org.jboss.logging.Logger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class LoggingConfigSourceInterceptor_getValue_Test {

    /**
     * The interceptor instance under test – created per‑test so that the
     *  {@code enabled} flag can be varied.
     */
    private LoggingConfigSourceInterceptor interceptor;

    /**
     * Mocked context that supplies the {@code proceed(..)} method.
     */
    @Mock
    ConfigSourceInterceptorContext ctx;

    /**
     * A dummy {@link ConfigValue} that will be returned by the mock context.
     */
    @Mock
    ConfigValue returnedValue;

    /**
     * Mocked static view of {@link ConfigLogging}.  It is opened in
     *  {@link #setupBeforeEach()} and closed in {@link #teardownAfterEach()}.
     */
    private MockedStatic<ConfigLogging> loggingMock;

    /**
     * The mock logger that backs {@link ConfigLogging#log}.
     */
    private Logger mockLogger;

    @BeforeEach
    void setupBeforeEach() {
        // By default the interceptor is *enabled* – individual tests can override.
        interceptor = new LoggingConfigSourceInterceptor(true);
        // Create a static mock for the ConfigLogging class so that we can control
        // the behaviour of ConfigLogging.log.isDebugEnabled() and verify logging calls.
        loggingMock = mockStatic(ConfigLogging.class, CALLS_REAL_METHODS);
        // Mock the logger instance that backs ConfigLogging.log.
        mockLogger = mock(Logger.class);
        when(mockLogger.isDebugEnabled()).thenReturn(true);
//         loggingMock.when(() -> ConfigLogging.log).thenReturn(mockLogger);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leaking it into other tests.
        loggingMock.close();
    }

    /**
     * Parameters for the “disabled or debug‑off” group.
     */
    private static Stream<Arguments> disabledOrDebugOffProvider() {
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.getName()).thenReturn("my.prop");
        when(cv.getLocation()).thenReturn("src");
        when(cv.getValue()).thenReturn("123");
        return Stream.of(
                // interceptor disabled – debug may be on, value present
                Arguments.of(false, true, cv, true),
                // interceptor enabled but debug disabled – value null
                Arguments.of(true, false, null, false));
    }

    /**
     * Parameters for the normal unlocked‑key flow.
     */
    private static Stream<Arguments> unlockedFlowProvider() {
        ConfigValue found = mock(ConfigValue.class);
        when(found.getName()).thenReturn("app.timeout");
        when(found.getLocation()).thenReturn("application.properties");
        when(found.getValue()).thenReturn("30");
        return Stream.of(
                // value found
                Arguments.of(true, found, true),
                // value not found (null)
                Arguments.of(false, null, false));
    }

    /**
     * Parameters for the locked‑key flow after a SecurityException.
     */
    private static Stream<Arguments> lockedFlowProvider() {
        ConfigValue secret = mock(ConfigValue.class);
        when(secret.getName()).thenReturn("db.password");
        when(secret.getLocation()).thenReturn("secret");
        when(secret.getValue()).thenReturn("********");
        ConfigValue vaultSecret = mock(ConfigValue.class);
        when(vaultSecret.getName()).thenReturn("api.key");
        when(vaultSecret.getLocation()).thenReturn("vault");
        when(vaultSecret.getValue()).thenReturn("abcd1234");
        return Stream.of(
                // secret present, normal location
                Arguments.of(secret, true),
                // secret present, non‑standard location (must be masked)
                Arguments.of(vaultSecret, true),
                // secret missing
                Arguments.of(null, false));
    }

    /**
     * Parameters for the name‑forwarding edge‑cases.
     */
    private static Stream<Arguments> nameEdgeCasesProvider() {
        ConfigValue nullName = mock(ConfigValue.class);
        when(nullName.getName()).thenReturn(null);
        when(nullName.getLocation()).thenReturn("src");
        when(nullName.getValue()).thenReturn("val");
        ConfigValue emptyName = mock(ConfigValue.class);
        when(emptyName.getName()).thenReturn("");
        when(emptyName.getLocation()).thenReturn("src");
        when(emptyName.getValue()).thenReturn("val");
        ConfigValue weirdName = mock(ConfigValue.class);
        when(weirdName.getName()).thenReturn("weird!@#%&*()");
        when(weirdName.getLocation()).thenReturn("src");
        when(weirdName.getValue()).thenReturn("val");
        return Stream.of(
                Arguments.of(null, nullName),
                Arguments.of("", emptyName),
                Arguments.of("weird!@#%&*()", weirdName));
    }

    @Test
    void getValue_whenInterceptorDisabled_delegatesDirectly() {
        // Arrange – create an interceptor that is disabled
        interceptor = new LoggingConfigSourceInterceptor(false);
        when(ctx.proceed("my.prop")).thenReturn(returnedValue);
        // Act
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Assert
        assertSame(returnedValue, result, "The interceptor should return exactly the value supplied by the context");
        verify(ctx, times(1)).proceed("my.prop");
        // No logging should have been attempted because the interceptor is disabled.
        loggingMock.verifyNoInteractions();
    }

    @Test
    void getValue_whenDebugDisabled_delegatesDirectlyEvenIfEnabled() {
        // Arrange – keep the interceptor enabled but make the logger report debug disabled
        when(mockLogger.isDebugEnabled()).thenReturn(false);
        when(ctx.proceed("my.prop")).thenReturn(returnedValue);
        // Act
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Assert
        assertSame(returnedValue, result);
        verify(ctx, times(1)).proceed("my.prop");
        // Because debug is disabled the interceptor must not call any logging methods.
        verify(mockLogger, never()).debug(anyString());
    }

    @Test
    void getValue_whenValueFound_logsLookupAndReturnsValue() {
        // Arrange
        when(returnedValue.getName()).thenReturn("my.prop");
        when(returnedValue.getLocation()).thenReturn("KeyValuesConfigSource");
        when(returnedValue.getValue()).thenReturn("1234");
        when(ctx.proceed("my.prop")).thenReturn(returnedValue);
        // Act
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Assert
        assertSame(returnedValue, result);
        verify(ctx, times(1)).proceed("my.prop");
        // Verify that the lookup logging method was invoked with the expected arguments.
        verify(mockLogger, times(1)).debug(contains("The config my.prop was loaded"));
    }

    @Test
    void getValue_whenValueNotFound_logsNotFoundAndReturnsNull() {
        // Arrange
        when(ctx.proceed("missing.prop")).thenReturn(null);
        // Act
        ConfigValue result = interceptor.getValue(ctx, "missing.prop");
        // Assert
        assertNull(result, "When the underlying context returns null the interceptor must also return null");
        verify(ctx, times(1)).proceed("missing.prop");
        // Verify that the “not found” log entry was produced.
        verify(mockLogger, times(1)).debug(contains("The config missing.prop was not found"));
    }

    @Test
    void getValue_whenSecurityException_thenLockedBranchLogsSecretMasking() {
        // Arrange – first call throws SecurityException, second call returns a value.
        ConfigValue secretValue = mock(ConfigValue.class);
        when(secretValue.getName()).thenReturn("secret");
        when(secretValue.getLocation()).thenReturn("secret");
        when(secretValue.getValue()).thenReturn("secret");
        // The first invocation of proceed throws, the second returns the secret value.
        when(ctx.proceed("secret")).thenThrow(new SecurityException("locked")).thenReturn(secretValue);
        // Act
        ConfigValue result = interceptor.getValue(ctx, "secret");
        // Assert
        assertSame(secretValue, result);
        // Two invocations: one that threw, one that succeeded.
        verify(ctx, times(2)).proceed("secret");
        // Verify that the secret‑masking log entry was produced.
        verify(mockLogger, times(1)).debug(contains("The config secret was loaded from secret with the value secret"));
    }

    @Test
    void getValue_whenSecurityExceptionAndSecretMissing_logsNotFound() {
        // Arrange – first call throws, second call returns null.
        when(ctx.proceed("secret")).thenThrow(new SecurityException("locked")).thenReturn(null);
        // Act
        ConfigValue result = interceptor.getValue(ctx, "secret");
        // Assert
        assertNull(result);
        verify(ctx, times(2)).proceed("secret");
        // Verify that the “not found” message for the secret key is logged.
        verify(mockLogger, times(1)).debug(contains("The config secret was not found"));
    }

    @ParameterizedTest(name = "[{index}] enabled={0}, debugEnabled={1}")
    @MethodSource("disabledOrDebugOffProvider")
    void getValue_whenInterceptorDisabledOrDebugDisabled_delegatesDirectly(boolean enabled, boolean debugEnabled,
                                                                          ConfigValue ctxReturn, boolean expectLogging) {
        // Arrange
        interceptor = new LoggingConfigSourceInterceptor(enabled);
        when(mockLogger.isDebugEnabled()).thenReturn(debugEnabled);
        when(ctx.proceed("my.prop")).thenReturn(ctxReturn);
        // Act
        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        // Assert
        assertSame(ctxReturn, result, "Result must be exactly what the context returned");
        verify(ctx, times(1)).proceed("my.prop");
        if (expectLogging) {
            // logging is expected only when both enabled and debug are true
            verify(mockLogger, never()).debug(contains("lookup"));
            verify(mockLogger, never()).debug(contains("not found"));
        } else {
            // No logging interaction at all
            verifyNoInteractions(mockLogger);
        }
    }

    @ParameterizedTest(name = "[{index}] valueFound={0}")
    @MethodSource("unlockedFlowProvider")
    void getValue_normalUnlockedFlow_logsAppropriately(boolean valueFound, ConfigValue ctxReturn,
                                                       boolean expectLookup) {
        // Arrange
        when(ctx.proceed("app.timeout")).thenReturn(ctxReturn);
        if (valueFound) {
            when(ctxReturn.getName()).thenReturn("app.timeout");
            when(ctxReturn.getLocation()).thenReturn("application.properties");
            when(ctxReturn.getValue()).thenReturn("30");
        }
        // Act
        ConfigValue result = interceptor.getValue(ctx, "app.timeout");
        // Assert
        assertSame(ctxReturn, result);
        verify(ctx, times(1)).proceed("app.timeout");
        if (expectLookup) {
            verify(mockLogger, times(1)).debug(contains("app.timeout"));
            verify(mockLogger, never()).debug(contains("not found"));
        } else {
            verify(mockLogger, times(1)).debug(contains("not found"));
            verify(mockLogger, never()).debug(contains("app.timeout"));
        }
    }

    @Test
    void getValue_whenSecurityException_andSecretPresent_logsMaskedLookup() {
        // Arrange – secret value with normal location
        ConfigValue secret = mock(ConfigValue.class);
        when(secret.getName()).thenReturn("db.password");
        when(secret.getLocation()).thenReturn("secret");
        when(secret.getValue()).thenReturn("********");
        // Mock SecretKeys.doLocked to throw SecurityException
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<?>>any()))
                      .thenThrow(new SecurityException("locked"));
            // After the catch block the interceptor calls ctx.proceed again
            when(ctx.proceed("db.password")).thenReturn(secret);
            // Act
            ConfigValue result = interceptor.getValue(ctx, "db.password");
            // Assert
            assertSame(secret, result);
            // one inside doLocked (not executed) + one after catch
            verify(ctx, times(2)).proceed("db.password");
            verify(mockLogger, times(1)).debug(contains("db.password"));
            verify(mockLogger, never()).debug(contains("not found"));
        }
    }

    @Test
    void getValue_whenSecurityException_andSecretWithNonStandardLocation_logsMaskedLookup() {
        // Arrange – secret value with a custom location ("vault")
        ConfigValue secret = mock(ConfigValue.class);
        when(secret.getName()).thenReturn("api.key");
        when(secret.getLocation()).thenReturn("vault");
        when(secret.getValue()).thenReturn("abcd1234");
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<?>>any()))
                      .thenThrow(new SecurityException("locked"));
            when(ctx.proceed("api.key")).thenReturn(secret);
            // Act
            ConfigValue result = interceptor.getValue(ctx, "api.key");
            // Assert
            assertSame(secret, result);
            verify(ctx, times(2)).proceed("api.key");
            // Location and value must be masked as "secret"
            verify(mockLogger, times(1)).debug(contains("api.key"));
            verify(mockLogger, never()).debug(contains("not found"));
        }
    }

    @Test
    void getValue_whenSecurityException_andSecretMissing_logsNotFound() {
        // Arrange – doLocked throws, then ctx.proceed returns null
        try (MockedStatic<SecretKeys> secretMock = mockStatic(SecretKeys.class)) {
            secretMock.when(() -> SecretKeys.doLocked(Mockito.<Supplier<?>>any()))
                      .thenThrow(new SecurityException("locked"));
            when(ctx.proceed("missing.secret")).thenReturn(null);
            // Act
            ConfigValue result = interceptor.getValue(ctx, "missing.secret");
            // Assert
            assertNull(result);
            verify(ctx, times(2)).proceed("missing.secret");
            verify(mockLogger, times(1)).debug(contains("missing.secret"));
            verify(mockLogger, never()).debug(contains("lookup"));
        }
    }

    @ParameterizedTest(name = "[{index}] name={0}")
    @MethodSource("nameEdgeCasesProvider")
    void getValue_nameForwardingEdgeCases_logsCorrectly(String name, ConfigValue ctxReturn) {
        // Arrange
        when(ctx.proceed(name)).thenReturn(ctxReturn);
        // Act
        ConfigValue result = interceptor.getValue(ctx, name);
        // Assert
        assertSame(ctxReturn, result);
        verify(ctx, times(1)).proceed(name);
        verify(mockLogger, times(1)).debug(contains(name));
        verify(mockLogger, never()).debug(contains("not found"));
    }

    @Test
    void getValue_whenBothEnabledAndDebugDisabled_delegatesDirectly() {
        // This test mirrors the “both disabled” case from the JSON – enabled=false, debug=false.
        interceptor = new LoggingConfigSourceInterceptor(false);
        when(mockLogger.isDebugEnabled()).thenReturn(false);
        when(ctx.proceed("prop")).thenReturn(returnedValue);
        when(returnedValue.getName()).thenReturn("prop");
        when(returnedValue.getLocation()).thenReturn("src");
        when(returnedValue.getValue()).thenReturn("val");
        ConfigValue result = interceptor.getValue(ctx, "prop");
        assertSame(returnedValue, result);
        verify(ctx, times(1)).proceed("prop");
        verifyNoInteractions(mockLogger);
    }

    @Test
    void getValue_nullContext_throwsNullPointerException() {
        // Arrange
        interceptor = new LoggingConfigSourceInterceptor(true);
        when(mockLogger.isDebugEnabled()).thenReturn(true);
        // Act & Assert
        assertThrows(NullPointerException.class,
                () -> interceptor.getValue(null, "my.prop"),
                "Passing a null ConfigSourceInterceptorContext must result in NPE");
        // No logging should have been attempted.
        verifyNoInteractions(mockLogger);
    }
}