package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigException;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SecretKeysConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Arrange – set up a locked secret key and a mocked interceptor context
        // -----------------------------------------------------------------
        // Ensure a clean state (if the SecretKeys class provides a clear method)
        try {
            SecretKeys.class.getMethod("clear").invoke(null);
        } catch (Exception ignored) {
            // No clear method – we rely on the test being isolated
        }

        SecretKeys.addSecret("my.secret");
        SecretKeys.lock(); // now SecretKeys.isLocked() returns true

        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor();

        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        // The interceptor must *not* call ctx.proceed when the key is locked
        Mockito.when(ctx.proceed(Mockito.anyString())).thenReturn(Mockito.mock(ConfigValue.class));

        // -----------------------------------------------------------------
        // Act & Assert – the call must throw the ConfigException produced by ConfigMessages
        // -----------------------------------------------------------------
        try {
            interceptor.getValue(ctx, "my.secret");
            fail("Expected a ConfigException to be thrown because the secret key is locked");
        } catch (RuntimeException e) {
            // The exception type produced by ConfigMessages.msg.notAllowed is ConfigException
            assertThat(e, instanceOf(ConfigException.class));
            // Verify that the message matches the one from ConfigMessages
            ConfigException expected = ConfigMessages.msg.notAllowed("my.secret");
            assertEquals(expected.getMessage(), e.getMessage());
        }

        // -----------------------------------------------------------------
        // Verify – ctx.proceed must never have been invoked for a locked secret
        // -----------------------------------------------------------------
        Mockito.verify(ctx, Mockito.never()).proceed(Mockito.anyString());
    }
}
