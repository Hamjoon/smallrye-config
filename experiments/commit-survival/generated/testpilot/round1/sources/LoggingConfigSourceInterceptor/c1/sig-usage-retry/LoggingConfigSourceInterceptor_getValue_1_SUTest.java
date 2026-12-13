package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.SecretKeys;
import io.smallrye.config._private.ConfigLogging;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class LoggingConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // ---------- non‑secret property ----------
        ConfigSourceInterceptorContext nonSecretCtx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue nonSecretValue = Mockito.mock(ConfigValue.class);
        Mockito.when(nonSecretValue.getName()).thenReturn("my.prop");
        Mockito.when(nonSecretValue.getValue()).thenReturn("plainValue");
        Mockito.when(nonSecretCtx.getValue("my.prop")).thenReturn(nonSecretValue);

        // ---------- secret property ----------
        ConfigSourceInterceptorContext secretCtx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue secretValue = Mockito.mock(ConfigValue.class);
        Mockito.when(secretValue.getName()).thenReturn("my.secret.password");
        Mockito.when(secretValue.getValue()).thenReturn("topSecret");
        Mockito.when(secretCtx.getValue("my.secret.password")).thenReturn(secretValue);

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();

        try (MockedStatic<ConfigLogging> mockedLogging = Mockito.mockStatic(ConfigLogging.class)) {
            // invoke for non‑secret
            ConfigValue resultNonSecret = interceptor.getValue(nonSecretCtx, "my.prop");
            assertSame(
                    "The interceptor must return the exact ConfigValue supplied by the context (non‑secret).",
                    nonSecretValue,
                    resultNonSecret);
            // verify logging called with secret flag = false
            mockedLogging.verify(() -> ConfigLogging.logValue("my.prop", "plainValue", false));

            // invoke for secret
            ConfigValue resultSecret = interceptor.getValue(secretCtx, "my.secret.password");
            assertSame(
                    "The interceptor must return the exact ConfigValue supplied by the context (secret).",
                    secretValue,
                    resultSecret);
            // Secret detection must be true for this key
            assertTrue(
                    "SecretKeys should recognise the key as secret.",
                    SecretKeys.isSecret("my.secret.password"));
            // verify logging called with secret flag = true
            mockedLogging.verify(() -> ConfigLogging.logValue("my.secret.password", "topSecret", true));
        }
    }
}
