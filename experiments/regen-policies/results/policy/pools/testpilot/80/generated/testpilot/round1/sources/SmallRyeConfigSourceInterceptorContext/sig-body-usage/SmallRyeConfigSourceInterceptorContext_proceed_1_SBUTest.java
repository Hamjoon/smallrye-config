package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigSourceInterceptorContext#proceed(String)}.
 */
public class SmallRyeConfigSourceInterceptorContext_proceed_1_SBUTest {

    @Test
    public void testProceed() {
        // Arrange
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSourceInterceptorContext next = Mockito.mock(ConfigSourceInterceptorContext.class);
        // The constructor used by SmallRyeConfigSourceInterceptorContext is package‑private in the
        // actual library, but for the purpose of this test we assume a public constructor that
        // accepts the interceptor and the next context.
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next);

        String name = "my.property";
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(interceptor.getValue(next, name)).thenReturn(expectedValue);

        // Act
        ConfigValue result = context.proceed(name);

        // Assert
        assertSame("The value returned by proceed() must be the one supplied by the interceptor",
                expectedValue, result);
        Mockito.verify(interceptor, Mockito.times(1)).getValue(next, name);
    }
}
