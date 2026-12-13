package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.eclipse.microprofile.config.ConfigException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SecretKeysConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // 1. Normal (unlocked) path – the interceptor should delegate to the
        //    underlying context and return the value unchanged.
        // -----------------------------------------------------------------
        Set<String> secretKeys = new HashSet<>();
        secretKeys.add("my.secret");               // a secret key we will use later
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expected = Mockito.mock(ConfigValue.class);
        Mockito.when(ctx.proceed("regular.key")).thenReturn(expected);

        ConfigValue actual = interceptor.getValue(ctx, "regular.key");
        assertSame("When not locked the interceptor must return the value from the context",
                expected, actual);

        // -----------------------------------------------------------------
        // 2. Locked path – when SecretKeys is locked and the requested name
        //    is a secret, the interceptor must throw the ConfigException
        //    produced by ConfigMessages.msg.notAllowed(name).
        // -----------------------------------------------------------------
        // Lock the SecretKeys mechanism (the real implementation provides
        // static lock()/unlock() helpers; if they are absent we fall back to
        // reflection – the test works with either approach).
        try {
            // try the public API first
            SecretKeys.lock();
        } catch (Throwable ignore) {
            // fallback: set the private static field via reflection
            try {
                java.lang.reflect.Field f = SecretKeys.class.getDeclaredField("locked");
                f.setAccessible(true);
                f.setBoolean(null, true);
            } catch (Exception e) {
                throw new RuntimeException("Unable to lock SecretKeys for the test", e);
            }
        }

        // The secret key is present in the interceptor's secret set, so an
        // exception must be thrown.
        try {
            interceptor.getValue(ctx, "my.secret");
            fail("Expected ConfigException because the secret key is accessed while locked");
        } catch (ConfigException e) {
            // Verify that the exception message comes from ConfigMessages.msg.notAllowed(...)
            String expectedMsg = ConfigMessages.msg.notAllowed("my.secret").getMessage();
            assertThat(e.getMessage(), containsString(expectedMsg));
        } finally {
            // Unlock for any subsequent tests (good practice)
            try {
                SecretKeys.unlock();
            } catch (Throwable ignore) {
                // fallback via reflection
                try {
                    java.lang.reflect.Field f = SecretKeys.class.getDeclaredField("locked");
                    f.setAccessible(true);
                    f.setBoolean(null, false);
                } catch (Exception ignored) {
                }
            }
        }
    }
}
