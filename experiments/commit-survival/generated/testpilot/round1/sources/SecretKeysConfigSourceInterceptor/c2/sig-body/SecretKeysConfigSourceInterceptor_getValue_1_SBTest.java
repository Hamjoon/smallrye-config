package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SecretKeysConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // ----- Arrange -------------------------------------------------------
        // secret name that will be protected
        final String protectedName = "my.secret";
        // a name that is not protected
        final String normalName = "my.normal";

        // the interceptor is created with a set containing the protected name
        Set<String> secretNames = new HashSet<>();
        secretNames.add(protectedName);
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);

        // mock the ConfigSourceInterceptorContext
        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(ctx.proceed(normalName)).thenReturn(expectedValue);

        // ----- Act & Assert ---------------------------------------------------
        // 1. When SecretKeys is locked and the name is a protected secret, an exception must be thrown
        try (MockedStatic<SecretKeys> mockedSecretKeys = Mockito.mockStatic(SecretKeys.class)) {
            mockedSecretKeys.when(SecretKeys::isLocked).thenReturn(true);

            try {
                interceptor.getValue(ctx, protectedName);
                fail("Expected an exception because the secret key is locked and protected");
            } catch (RuntimeException e) {
                // the message comes from ConfigMessages.msg.notAllowed(name)
                String expectedMsg = ConfigMessages.msg.notAllowed(protectedName).getMessage();
                assertThat(e.getMessage(), Matchers.containsString(expectedMsg));
            }
        }

        // 2. When SecretKeys is not locked, the interceptor must delegate to the context unchanged
        try (MockedStatic<SecretKeys> mockedSecretKeys = Mockito.mockStatic(SecretKeys.class)) {
            mockedSecretKeys.when(SecretKeys::isLocked).thenReturn(false);

            ConfigValue result = interceptor.getValue(ctx, normalName);
            assertSame("When not locked the interceptor should return the value from the context",
                    expectedValue, result);
        }
    }
}
