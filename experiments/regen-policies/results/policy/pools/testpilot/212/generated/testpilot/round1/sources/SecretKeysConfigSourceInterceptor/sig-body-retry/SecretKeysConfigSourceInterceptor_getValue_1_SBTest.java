package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.Set;
import java.util.HashSet;
import java.util.Collections;

/**
 * Tests for {@link SecretKeysConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class SecretKeysConfigSourceInterceptor_getValue_1_SBTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Arrange – a mock ConfigSourceInterceptorContext that returns a
        //           stub ConfigValue when its proceed method is called.
        // -----------------------------------------------------------------
        ConfigSourceInterceptorContext context = Mockito.mock(ConfigSourceInterceptorContext.class);
        ConfigValue stubValue = Mockito.mock(ConfigValue.class);
        Mockito.when(context.proceed("regular.prop")).thenReturn(stubValue);

        // -----------------------------------------------------------------
        // 1) When SecretKeys is NOT locked the interceptor must delegate to
        //    the context and return the value produced by the context.
        // -----------------------------------------------------------------
        try (MockedStatic<SecretKeys> secretKeys = Mockito.mockStatic(SecretKeys.class)) {
            secretKeys.when(SecretKeys::isLocked).thenReturn(false);
            // the interceptor receives an (irrelevant) empty secret set when not locked
            SecretKeysConfigSourceInterceptor interceptor =
                    new SecretKeysConfigSourceInterceptor(Collections.emptySet());

            ConfigValue result = interceptor.getValue(context, "regular.prop");
            assertSame("When not locked the value should be delegated to the context",
                       stubValue, result);
        }

        // -----------------------------------------------------------------
        // 2) When SecretKeys is locked and the requested name is a secret,
        //    the interceptor must throw the ConfigException produced by
        //    ConfigMessages.msg.notAllowed(name).
        // -----------------------------------------------------------------
        try (MockedStatic<SecretKeys> secretKeys = Mockito.mockStatic(SecretKeys.class)) {
            secretKeys.when(SecretKeys::isLocked).thenReturn(true);

            // Simulate a secret‑key set that contains the name we will query.
            Set<String> secretSet = new HashSet<>();
            secretSet.add("my.secret");

            SecretKeysConfigSourceInterceptor interceptor =
                    new SecretKeysConfigSourceInterceptor(secretSet);

            try {
                interceptor.getValue(context, "my.secret");
                fail("Expected a ConfigException because the key is a locked secret");
            } catch (RuntimeException e) {
                // ConfigMessages.msg.notAllowed returns a ConfigException (subclass of RuntimeException)
                // Verify that the exception message mentions the offending key.
                assertThat(e.getMessage(), Matchers.containsString("my.secret"));
                // Optionally, verify that the exception originates from ConfigMessages
                assertTrue("Exception should be produced by ConfigMessages",
                           e.getClass().getName().contains("ConfigException"));
            }
        }
    }
}
