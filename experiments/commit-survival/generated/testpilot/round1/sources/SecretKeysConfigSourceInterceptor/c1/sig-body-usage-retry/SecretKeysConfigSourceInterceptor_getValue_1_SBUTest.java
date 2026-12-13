package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;

import static org.junit.Assert.*;

public class SecretKeysConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() throws Exception {
        // -----------------------------------------------------------------
        // Prepare the SecretKeys state: lock it and register a secret key.
        // -----------------------------------------------------------------
        SecretKeys.unlock();               // make sure we start from a clean state
        SecretKeys.clear();                 // remove any previously registered secrets
        SecretKeys.lock();                  // lock the secret‑key handling
        SecretKeys.addSecret("my.secret"); // register a secret key

        // -----------------------------------------------------------------
        // Dynamically load the required MicroProfile Config interfaces.
        // This avoids a compile‑time dependency on the MP Config API.
        // -----------------------------------------------------------------
        Class<?> ctxClass = Class.forName("org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext");
        Class<?> configValueClass = Class.forName("org.eclipse.microprofile.config.spi.ConfigValue");

        // -----------------------------------------------------------------
        // Create a dummy ConfigValue instance (mock) that will be returned
        // for the non‑secret key.
        // -----------------------------------------------------------------
        Object dummyValue = Mockito.mock(configValueClass);

        // -----------------------------------------------------------------
        // Build a proxy for ConfigSourceInterceptorContext that returns the
        // dummy ConfigValue when `proceed("regular.key")` is called.
        // -----------------------------------------------------------------
        InvocationHandler handler = (proxy, method, args) -> {
            if ("proceed".equals(method.getName())
                    && args != null
                    && args.length == 1
                    && "regular.key".equals(args[0])) {
                return dummyValue;
            }
            // For any other method we simply return null (not used in this test)
            return null;
        };
        Object ctx = Proxy.newProxyInstance(
                SecretKeysConfigSourceInterceptor_getValue_1_SBUTest.class.getClassLoader(),
                new Class<?>[]{ctxClass},
                handler);

        // -----------------------------------------------------------------
        // Create the interceptor under test.
        // -----------------------------------------------------------------
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        // -----------------------------------------------------------------
        // 1) Non‑secret key: the interceptor must delegate to the context and
        //    return the value produced by `proceed`.
        // -----------------------------------------------------------------
        Method getValueMethod = SecretKeysConfigSourceInterceptor.class.getMethod("getValue", ctxClass, String.class);
        Object result = getValueMethod.invoke(interceptor, ctx, "regular.key");
        assertSame("The interceptor should return the value from context.proceed()", dummyValue, result);

        // -----------------------------------------------------------------
        // 2) Secret key while locked: the interceptor must throw the
        //    ConfigException produced by ConfigMessages.msg.notAllowed(name).
        // -----------------------------------------------------------------
        try {
            getValueMethod.invoke(interceptor, ctx, "my.secret");
            fail("Expected a ConfigException because the secret key is locked");
        } catch (Exception e) {
            // The reflection invocation wraps the original exception in an InvocationTargetException.
            Throwable cause = e.getCause();
            assertNotNull("Cause of the exception must not be null", cause);
            String expectedMessage = ConfigMessages.msg.notAllowed("my.secret").getMessage();
            assertEquals("Exception message must match the one from ConfigMessages",
                    expectedMessage, cause.getMessage());
        }

        // -----------------------------------------------------------------
        // Clean‑up: unlock the SecretKeys so other tests are not affected.
        // -----------------------------------------------------------------
        SecretKeys.unlock();
        SecretKeys.clear();
    }
}
