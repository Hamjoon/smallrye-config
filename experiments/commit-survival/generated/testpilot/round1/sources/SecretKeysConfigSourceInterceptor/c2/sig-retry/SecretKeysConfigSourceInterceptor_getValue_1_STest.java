package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

import static org.junit.Assert.*;

public class SecretKeysConfigSourceInterceptor_getValue_1_STest {

    @Test
    public void testGetValue() throws Exception {
        // Arrange: create a mock ConfigValue that the interceptor should return
        ConfigValue expectedValue = org.mockito.Mockito.mock(ConfigValue.class);
        String propertyName = "my.prop";

        // Dynamically load the ConfigSourceInterceptorContext interface (avoids a compile‑time dependency)
        Class<?> ctxClass = Class.forName("org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext");

        // Create a proxy that implements ConfigSourceInterceptorContext and returns the mock ConfigValue
        Object context = Proxy.newProxyInstance(
                ctxClass.getClassLoader(),
                new Class<?>[]{ctxClass},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        // The interceptor only calls getValue(String)
                        if ("getValue".equals(method.getName()) && args != null && args.length == 1) {
                            // Verify the requested property name matches what we expect
                            assertEquals("The property name passed to the context should match", propertyName, args[0]);
                            return expectedValue;
                        }
                        return null;
                    }
                });

        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        // Act: invoke the interceptor's getValue method via reflection (again avoiding compile‑time reference)
        Method getValueMethod = SecretKeysConfigSourceInterceptor.class.getMethod(
                "getValue", ctxClass, String.class);
        ConfigValue actualValue = (ConfigValue) getValueMethod.invoke(interceptor, context, propertyName);

        // Assert: the interceptor should return exactly the ConfigValue supplied by the context
        assertSame("The returned ConfigValue should be the one provided by the context", expectedValue, actualValue);
    }
}
