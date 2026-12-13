package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;

public class SecretKeysConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() {
        // ----- Arrange -------------------------------------------------------
        // Mock the Config that provides the secret‑keys property
        Config mockConfig = Mockito.mock(Config.class);
        // The interceptor should treat "secret.key" as a secret
        Mockito.when(mockConfig.getOptionalValue("smallrye.config.secret-keys", String.class))
               .thenReturn(Optional.of("secret.key"));

        // Create the interceptor under test
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(mockConfig);

        // Mock the interceptor context
        ConfigSourceInterceptorContext mockContext = Mockito.mock(ConfigSourceInterceptorContext.class);

        // For a non‑secret key the context should be asked to proceed and return a ConfigValue
        ConfigValue regularConfigValue = Mockito.mock(ConfigValue.class);
        Mockito.when(regularConfigValue.getValue()).thenReturn("regularValue");
        Mockito.when(mockContext.proceed("regular.key")).thenReturn(regularConfigValue);

        // ----- Act -----------------------------------------------------------
        // 1. Secret key – should be masked and *not* delegate to the context
        ConfigValue secretResult = interceptor.getValue(mockContext, "secret.key");

        // 2. Regular key – should be delegated to the context unchanged
        ConfigValue regularResult = interceptor.getValue(mockContext, "regular.key");

        // ----- Assert --------------------------------------------------------
        // Secret key is masked
        assertNotNull(secretResult);
        assertEquals(ConfigMessages.msg.secretValueMasked(), secretResult.getValue());

        // Verify that the context was never asked to proceed for the secret key
        Mockito.verify(mockContext, Mockito.never()).proceed("secret.key");

        // Regular key returns the value supplied by the context
        assertNotNull(regularResult);
        assertEquals("regularValue", regularResult.getValue());

        // Verify that the context was asked exactly once for the regular key
        Mockito.verify(mockContext, Mockito.times(1)).proceed("regular.key");
    }
}
