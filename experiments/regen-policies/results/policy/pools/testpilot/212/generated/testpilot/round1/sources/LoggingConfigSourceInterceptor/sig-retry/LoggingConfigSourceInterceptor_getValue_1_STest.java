package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.SecretKeys;
import io.smallrye.config._private.ConfigLogging;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;
import org.mockito.MockedStatic;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link LoggingConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 * <p>
 * The original test failed because the {@code ConfigSourceInterceptorContext} type is not available on the
 * class‑path used for the kata.  To keep the test self‑contained we avoid a direct compile‑time reference to that
 * type and instead create a dynamic proxy that implements the missing interface via reflection.  This allows the
 * interceptor to be exercised without adding extra dependencies.
 * </p>
 */
public class LoggingConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create the interceptor and the mocks needed for the test
        // -----------------------------------------------------------------
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor();

        // Mocked ConfigValue instances
        ConfigValue normalValue = Mockito.mock(ConfigValue.class);
        ConfigValue secretValue = Mockito.mock(ConfigValue.class);

        Mockito.when(normalValue.getValue()).thenReturn("normal‑value");
        Mockito.when(secretValue.getValue()).thenReturn("my‑secret");

        // Register the secret key
        SecretKeys.add("secret.password");

        // -----------------------------------------------------------------
        // Build a dynamic proxy that mimics ConfigSourceInterceptorContext
        // -----------------------------------------------------------------
        // Load the missing interface via reflection
        Class<?> ctxInterface = Class.forName("org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext");

        // Map that holds the values the proxy should return
        Map<String, ConfigValue> values = new HashMap<>();
        values.put("my.prop", normalValue);
        values.put("secret.password", secretValue);

        // Map used to count how many times proceed(..) is invoked per key
        Map<String, Integer> callCount = new HashMap<>();

        Object ctxProxy = Proxy.newProxyInstance(
                ctxInterface.getClassLoader(),
                new Class<?>[]{ctxInterface},
                (proxy, method, args) -> {
                    if ("proceed".equals(method.getName()) && args != null && args.length == 1) {
                        String key = (String) args[0];
                        callCount.merge(key, 1, Integer::sum);
                        return values.get(key);
                    }
                    return null;
                });

        // -----------------------------------------------------------------
        // Act & Assert – normal property (delegation & logging verification)
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigLogging> loggingMock = Mockito.mockStatic(ConfigLogging.class)) {
            // invoke interceptor.getValue via reflection (to avoid compile‑time dependency)
            Method getValueMethod = LoggingConfigSourceInterceptor.class
                    .getMethod("getValue", ctxInterface, String.class);
            ConfigValue result = (ConfigValue) getValueMethod.invoke(interceptor, ctxProxy, "my.prop");

            // the interceptor must return the value supplied by the context
            assertSame("Returned ConfigValue must be the one from the context", normalValue, result);
            // the context must have been asked exactly once for this key
            assertEquals("proceed should be called once for my.prop", Integer.valueOf(1), callCount.get("my.prop"));

            // verify that the logging helper was called with the original (unmasked) value
            loggingMock.verify(() -> ConfigLogging.logValue("my.prop", "normal‑value"));
        }

        // -----------------------------------------------------------------
        // Act & Assert – secret property (masking verification)
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigLogging> loggingMock = Mockito.mockStatic(ConfigLogging.class)) {
            Method getValueMethod = LoggingConfigSourceInterceptor.class
                    .getMethod("getValue", ctxInterface, String.class);
            ConfigValue result = (ConfigValue) getValueMethod.invoke(interceptor, ctxProxy, "secret.password");

            // still returns the original ConfigValue
            assertSame("Returned ConfigValue must be the one from the context", secretValue, result);
            assertEquals("proceed should be called once for secret.password", Integer.valueOf(1), callCount.get("secret.password"));

            // the value must be masked when logged – the interceptor uses "******"
            loggingMock.verify(() -> ConfigLogging.logValue("secret.password", "******"));
        }
    }
}
