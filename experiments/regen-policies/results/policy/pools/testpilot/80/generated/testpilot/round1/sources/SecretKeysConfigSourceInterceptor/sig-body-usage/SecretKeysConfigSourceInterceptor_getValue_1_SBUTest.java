package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class SecretKeysConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // ----- arrange -------------------------------------------------------
        Set<String> secretNames = new HashSet<>(Collections.singleton("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);

        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(ctx.proceed("my.secret")).thenReturn(expectedValue);

        // ----- act & assert: not locked -> value is returned -----------------
        try (MockedStatic<SecretKeys> mk = Mockito.mockStatic(SecretKeys.class)) {
            mk.when(SecretKeys::isLocked).thenReturn(false);
            ConfigValue result = interceptor.getValue(ctx, "my.secret");
            assertSame("When SecretKeys is not locked the interceptor should delegate to the context",
                    expectedValue, result);
        }

        // ----- act & assert: locked and secret -> exception is thrown --------
        try (MockedStatic<SecretKeys> mk = Mockito.mockStatic(SecretKeys.class)) {
            mk.when(SecretKeys::isLocked).thenReturn(true);
            try {
                interceptor.getValue(ctx, "my.secret");
                fail("Expected a ConfigException because the secret key is locked");
            } catch (Exception e) {
                // The interceptor uses ConfigMessages.msg.notAllowed(name) to build the exception.
                // We only need to verify that an exception is thrown and that its message mentions the key.
                assertThat(e.getMessage(), containsString("my.secret"));
                // Optionally verify the exception type matches the one produced by ConfigMessages
                assertTrue("Exception should be a RuntimeException (or subclass) from ConfigMessages",
                        e instanceof RuntimeException);
            }
        }
    }
}
