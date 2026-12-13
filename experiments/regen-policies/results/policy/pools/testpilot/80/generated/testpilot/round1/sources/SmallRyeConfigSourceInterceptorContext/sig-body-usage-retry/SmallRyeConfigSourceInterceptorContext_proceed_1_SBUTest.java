package io.smallrye.config;

import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SmallRyeConfig;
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
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        // The constructor of SmallRyeConfigSourceInterceptorContext requires the config as the third argument.
        SmallRyeConfigSourceInterceptorContext context =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        String name = "my.property";
        ConfigValue expectedValue = Mockito.mock(ConfigValue.class);
        Mockito.when(interceptor.getValue(next, name)).thenReturn(expectedValue);

        // Act
        ConfigValue result = context.proceed(name);

        // Assert
        assertSame(
                "The value returned by proceed() must be the one supplied by the interceptor",
                expectedValue,
                result);
        Mockito.verify(interceptor, Mockito.times(1)).getValue(next, name);
    }
}
