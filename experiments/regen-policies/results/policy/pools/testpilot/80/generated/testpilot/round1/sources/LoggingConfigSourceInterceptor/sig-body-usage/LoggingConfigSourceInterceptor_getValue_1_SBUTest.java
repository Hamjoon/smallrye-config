package io.smallrye.config;

import io.smallrye.config._private.ConfigLogging;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.*;

public class LoggingConfigSourceInterceptor_getValue_1_SBUTest {

    @Test
    public void testGetValue() {
        // Arrange ------------------------------------------------------------
        // Mock the ConfigSourceInterceptorContext to return a dummy ConfigValue
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        ConfigValue dummyValue = mock(ConfigValue.class);
        String propertyName = "my.prop";

        when(ctx.proceed(propertyName)).thenReturn(dummyValue);

        // Create a LoggingConfigSourceInterceptor with logging disabled.
        // The constructor in SmallRye Config is (SecretKeys secretKeys, boolean enabled)
        SecretKeys secretKeys = mock(SecretKeys.class);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(secretKeys, false);

        // Act -----------------------------------------------------------------
        ConfigValue result = interceptor.getValue(ctx, propertyName);

        // Assert --------------------------------------------------------------
        // The interceptor should simply delegate to the context and return the same value
        assertSame("Returned ConfigValue should be the one supplied by the context", dummyValue, result);
        // Verify that proceed was called exactly once with the correct property name
        verify(ctx, times(1)).proceed(propertyName);
        // No interaction with ConfigLogging should happen because logging is disabled
        // (ConfigLogging.log is a static field; we just ensure we didn't trigger any logger calls)
        // This is implicitly verified by the lack of exceptions and the above assertions.
    }
}
