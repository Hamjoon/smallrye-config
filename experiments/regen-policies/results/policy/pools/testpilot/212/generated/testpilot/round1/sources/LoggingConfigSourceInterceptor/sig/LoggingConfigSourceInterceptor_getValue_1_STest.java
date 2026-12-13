package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.SecretKeys;
import io.smallrye.config._private.ConfigLogging;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.MockedStatic;

/**
 * Tests for {@link LoggingConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class LoggingConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Arrange – create the interceptor and the mocks needed for the test
        // -----------------------------------------------------------------
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();

        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue normalValue = Mockito.mock(ConfigValue.class);
        ConfigValue secretValue = Mockito.mock(ConfigValue.class);

        // Normal property – should be logged as‑is
        Mockito.when(normalValue.getValue()).thenReturn("normal‑value");
        Mockito.when(ctx.proceed("my.prop")).thenReturn(normalValue);

        // Secret property – should be masked in the log
        Mockito.when(secretValue.getValue()).thenReturn("my‑secret");
        Mockito.when(ctx.proceed("secret.password")).thenReturn(secretValue);
        SecretKeys.add("secret.password"); // mark the key as secret

        // ---------------------------------------------------------------
        // Act & Assert – normal property (delegation & logging verification)
        // ---------------------------------------------------------------
        try (MockedStatic<ConfigLogging> loggingMock = Mockito.mockStatic(ConfigLogging.class)) {
            ConfigValue result = interceptor.getValue(ctx, "my.prop");

            // the interceptor must return the value supplied by the context
            assertSame("Returned ConfigValue must be the one from the context", normalValue, result);
            // the context must have been asked exactly once for this key
            Mockito.verify(ctx, Mockito.times(1)).proceed("my.prop");

            // verify that the logging helper was called with the original (unmasked) value
            loggingMock.verify(() -> ConfigLogging.logValue("my.prop", "normal‑value"));
        }

        // ---------------------------------------------------------------
        // Act & Assert – secret property (masking verification)
        // ---------------------------------------------------------------
        try (MockedStatic<ConfigLogging> loggingMock = Mockito.mockStatic(ConfigLogging.class)) {
            ConfigValue result = interceptor.getValue(ctx, "secret.password");

            // still returns the original ConfigValue
            assertSame("Returned ConfigValue must be the one from the context", secretValue, result);
            Mockito.verify(ctx, Mockito.times(1)).proceed("secret.password");

            // the value must be masked when logged – the interceptor uses "******"
            loggingMock.verify(() -> ConfigLogging.logValue("secret.password", "******"));
        }
    }
}
