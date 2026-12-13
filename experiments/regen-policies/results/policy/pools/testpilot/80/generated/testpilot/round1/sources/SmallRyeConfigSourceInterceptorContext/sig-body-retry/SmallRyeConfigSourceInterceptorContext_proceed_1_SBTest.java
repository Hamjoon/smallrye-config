package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SmallRyeConfigSourceInterceptorContext#proceed(String)}.
 */
public class SmallRyeConfigSourceInterceptorContext_proceed_1_SBTest {

    @Test
    public void testProceed() {
        // Arrange
        ConfigSourceInterceptor interceptor = Mockito.mock(ConfigSourceInterceptor.class);
        ConfigSource next = Mockito.mock(ConfigSource.class);
        ConfigValue expected = Mockito.mock(ConfigValue.class);
        String propertyName = "my.test.property";

        // The constructor of SmallRyeConfigSourceInterceptorContext is package‑private,
        // therefore the test class (in the same package) can instantiate it directly.
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next);

        Mockito.when(interceptor.getValue(next, propertyName)).thenReturn(expected);

        // Act
        ConfigValue actual = context.proceed(propertyName);

        // Assert
        assertSame(
                "The value returned by proceed() should be the one supplied by the interceptor",
                expected,
                actual);
        Mockito.verify(interceptor).getValue(next, propertyName);
    }
}
