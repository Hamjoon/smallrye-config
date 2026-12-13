package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

/**
 * Tests for {@link LoggingConfigSourceInterceptor#getValue(ConfigSourceInterceptorContext, String)}.
 */
public class LoggingConfigSourceInterceptor_getValue_1_SUTest {

    @Test
    public void testGetValue() {
        // -----------------------------------------------------------------
        // Arrange – a mock ConfigSourceInterceptorContext that returns a known ConfigValue
        // -----------------------------------------------------------------
        ConfigValue expected = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)   // corrected method name
                .build();

        ConfigSourceInterceptorContext ctx = Mockito.mock(ConfigSourceInterceptorContext.class);
        Mockito.when(ctx.proceed("my.prop")).thenReturn(expected);

        // -----------------------------------------------------------------
        // Arrange – mock the static ConfigLogging class (no verification needed)
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigLogging> loggingMock = Mockito.mockStatic(ConfigLogging.class)) {
            // -----------------------------------------------------------------
            // Act – invoke the interceptor (the constructor now expects a boolean flag)
            // -----------------------------------------------------------------
            LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);
            ConfigValue actual = interceptor.getValue(ctx, "my.prop");

            // -----------------------------------------------------------------
            // Assert – the returned ConfigValue is the one supplied by the context
            // -----------------------------------------------------------------
            assertSame("Interceptor should return the ConfigValue from the context", expected, actual);
        }
    }
}
