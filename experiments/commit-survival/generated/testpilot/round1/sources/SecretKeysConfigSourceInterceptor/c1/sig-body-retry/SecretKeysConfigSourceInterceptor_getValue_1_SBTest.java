package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#getValue(Object, String)}.
 * <p>
 * The test verifies that when {@code SecretKeys.isLocked()} is {@code false} (the default state),
 * the interceptor simply delegates to {@code ConfigSourceInterceptorContext#proceed(String)} and
 * returns the value produced by the context.
 * </p>
 *
 * <p>
 * The original test failed because the {@code ConfigSourceInterceptorContext} class was not
 * available on the compilation class‑path. To keep the test self‑contained we avoid a direct
 * reference to that type and instead use reflection together with a dynamic proxy that
 * implements the missing interface at runtime.
 * </p>
 */
public class SecretKeysConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        // Load the missing interface via reflection
        Class<?> ctxClass = Class.forName("org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext");

        // Create a dummy ConfigValue that the proxy will return
        ConfigValue expectedValue = org.mockito.Mockito.mock(ConfigValue.class);
        String propertyName = "my.test.property";

        // Build a proxy that implements ConfigSourceInterceptorContext
        InvocationHandler handler = (proxy, method, args) -> {
            // The interceptor only calls proceed(String)
            if ("proceed".equals(method.getName()) && args != null && args.length == 1) {
                return expectedValue;
            }
            // For any other method just return null (should not be called)
            return null;
        };
        Object contextProxy = Proxy.newProxyInstance(
                ctxClass.getClassLoader(),
                new Class<?>[]{ctxClass},
                handler);

        // Obtain the getValue method via reflection
        Method getValueMethod = interceptor.getClass()
                .getMethod("getValue", ctxClass, String.class);

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        Object result = getValueMethod.invoke(interceptor, contextProxy, propertyName);
        ConfigValue actualValue = (ConfigValue) result;

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // The interceptor must have delegated to the proxy and returned the same value
        assertSame("Interceptor should return the value from context.proceed()", expectedValue, actualValue);
    }
}
