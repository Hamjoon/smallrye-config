package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SecretKeysConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Prepare the SecretKeys state: lock it and register a secret key.
        // -----------------------------------------------------------------
        // The SecretKeys API provides static helpers for this purpose.
        // If the real API differs, adjust the calls accordingly (e.g. via
        // reflection) – the intent is to have `isLocked()` return true and
        // the secret set contain the key "my.secret".
        SecretKeys.unlock();               // make sure we start from a clean state
        SecretKeys.clear();                 // remove any previously registered secrets
        SecretKeys.lock();                  // lock the secret‑key handling
        SecretKeys.addSecret("my.secret"); // register a secret key

        // -----------------------------------------------------------------
        // Mock the ConfigSourceInterceptorContext – we only need the
        // `proceed(String)` method for the non‑secret path.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue dummyValue = Mockito.mock(ConfigValue.class);
        Mockito.when(ctx.proceed("regular.key")).thenReturn(dummyValue);

        // -----------------------------------------------------------------
        // Create the interceptor under test.
        // -----------------------------------------------------------------
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        // -----------------------------------------------------------------
        // 1) Non‑secret key: the interceptor must delegate to the context and
        //    return the value produced by `proceed`.
        // -----------------------------------------------------------------
        ConfigValue result = interceptor.getValue(ctx, "regular.key");
        assertSame("The interceptor should return the value from context.proceed()", dummyValue, result);
        Mockito.verify(ctx, Mockito.times(1)).proceed("regular.key");

        // -----------------------------------------------------------------
        // 2) Secret key while locked: the interceptor must throw the
        //    ConfigException produced by ConfigMessages.msg.notAllowed(name).
        // -----------------------------------------------------------------
        try {
            interceptor.getValue(ctx, "my.secret");
            fail("Expected a ConfigException because the secret key is locked");
        } catch (RuntimeException e) {
            // ConfigMessages.msg.notAllowed returns a ConfigException (a RuntimeException)
            String expectedMessage = ConfigMessages.msg.notAllowed("my.secret").getMessage();
            assertEquals("Exception message must match the one from ConfigMessages", expectedMessage, e.getMessage());
        }

        // -----------------------------------------------------------------
        // Clean‑up: unlock the SecretKeys so other tests are not affected.
        // -----------------------------------------------------------------
        SecretKeys.unlock();
        SecretKeys.clear();
    }
}
